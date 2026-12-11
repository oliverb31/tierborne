package com.ollie.tierborne.kingdom;

import com.ollie.tierborne.Tierborne;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.AcquirePoi;
import net.minecraft.world.entity.ai.behavior.AssignProfessionFromJobSite;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.GoToPotentialJobSite;
import net.minecraft.world.entity.ai.behavior.InteractWithDoor;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.ReactToBell;
import net.minecraft.world.entity.ai.behavior.ResetProfession;
import net.minecraft.world.entity.ai.behavior.SetRaidStatus;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.behavior.VillagerPanicTrigger;
import net.minecraft.world.entity.ai.behavior.WakeUp;
import net.minecraft.world.entity.ai.behavior.YieldJobSite;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import java.util.stream.Stream;

@Mod.EventBusSubscriber(modid = Tierborne.MOD_ID)
public final class KingdomVillagerAi {
    private static final Map<Brain<Villager>, Mode> APPLIED = new WeakHashMap<>();

    private enum Mode { VANILLA, RESIDENT, ON_DUTY }

    @SubscribeEvent
    public static void onVillagerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Villager villager) || !(villager.level instanceof ServerLevel level)
                || level.getServer().overworld() == null) return;
        KingdomSavedData data = KingdomSavedData.get(level.getServer());
        boolean onDuty = data.isOnDuty(villager.getUUID());
        Mode mode = onDuty ? Mode.ON_DUTY : data.isResident(villager.getUUID()) ? Mode.RESIDENT : Mode.VANILLA;
        Brain<Villager> brain = villager.getBrain();
        Mode previous = APPLIED.get(brain);
        if (previous != mode) {
            if (previous == Mode.ON_DUTY || (previous == Mode.RESIDENT && mode == Mode.VANILLA)) {
                villager.getNavigation().stop();
                clearSocialTargets(brain);
                villager.refreshBrain(level);
                brain = villager.getBrain();
            }
            configure(level, villager, brain, data, mode);
            APPLIED.put(brain, mode);
        }
        // A non-kingdom villager's YieldJobSite can offer a workstation to a resident from outside its brain.
        if (mode != Mode.VANILLA) releaseProvisionalJob(villager, brain);
        if (onDuty || hasDutyPartner(brain, data)) clearSocialTargets(brain);
    }

    private static void configure(ServerLevel level, Villager villager, Brain<Villager> brain, KingdomSavedData data, Mode mode) {
        // Peers must also stop selecting workers as partners, or vanilla gossip and breeding can pull the worker away.
        if (brain.sensors.get(SensorType.NEAREST_LIVING_ENTITIES) instanceof NearestLivingEntitySensor<?>
                && !(brain.sensors.get(SensorType.NEAREST_LIVING_ENTITIES) instanceof DutyAwareVillagerSensor)) {
            brain.sensors.put(SensorType.NEAREST_LIVING_ENTITIES, new DutyAwareVillagerSensor(data));
            brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).ifPresent(nearby ->
                    brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                            new DutyAwareVisibleEntities(villager, nearby, data)));
        }
        if (mode == Mode.VANILLA) return;

        releaseProvisionalJob(villager, brain);
        if (mode == Mode.ON_DUTY) {
            brain.stopAll(level, villager);
            clearSocialTargets(brain);
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
            brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
            villager.getNavigation().stop();
            if (villager.isSleeping()) villager.stopSleeping();
            if (!respondingToDanger(villager)) brain.setActiveActivityIfPossible(Activity.IDLE);
        }

        brain.availableBehaviorsByPriority.values().forEach(byActivity -> byActivity.forEach((activity, behaviors) ->
                behaviors.removeIf(behavior -> {
                    boolean remove = automaticJobBehavior(behavior) || (mode == Mode.ON_DUTY
                            && !(isEmergency(activity) || (activity == Activity.CORE && keepOnDuty(behavior))));
                    if (remove && behavior.getStatus() == Behavior.Status.RUNNING) {
                        behavior.doStop(level, villager, level.getGameTime());
                    }
                    return remove;
                })));
    }

    private static void releaseProvisionalJob(Villager villager, Brain<Villager> brain) {
        if (!brain.hasMemoryValue(MemoryModuleType.POTENTIAL_JOB_SITE)) return;
        villager.releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
        brain.eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
        villager.getNavigation().stop();
    }

    private static boolean automaticJobBehavior(Behavior<?> behavior) {
        return behavior instanceof AcquirePoi acquire
                    && (acquire.memoryToAcquire == MemoryModuleType.POTENTIAL_JOB_SITE
                    || acquire.memoryToAcquire == MemoryModuleType.JOB_SITE)
                || behavior instanceof GoToPotentialJobSite || behavior instanceof YieldJobSite
                || behavior instanceof AssignProfessionFromJobSite || behavior instanceof ResetProfession;
    }

    private static boolean keepOnDuty(Behavior<?> behavior) {
        return behavior instanceof Swim || behavior instanceof InteractWithDoor || behavior instanceof LookAtTargetSink
                || behavior instanceof VillagerPanicTrigger || behavior instanceof WakeUp || behavior instanceof ReactToBell
                || behavior instanceof SetRaidStatus || behavior instanceof MoveToTargetSink;
    }

    static boolean respondingToDanger(Villager villager) {
        return villager.getBrain().getActiveNonCoreActivity().filter(KingdomVillagerAi::isEmergency).isPresent();
    }

    private static boolean isEmergency(Activity activity) {
        return activity == Activity.PANIC || activity == Activity.PRE_RAID || activity == Activity.RAID || activity == Activity.HIDE;
    }

    private static boolean hasDutyPartner(Brain<Villager> brain, KingdomSavedData data) {
        return brain.getMemory(MemoryModuleType.INTERACTION_TARGET)
                    .filter(entity -> entity instanceof Villager partner && data.isOnDuty(partner.getUUID())).isPresent()
                || brain.getMemory(MemoryModuleType.BREED_TARGET)
                    .filter(entity -> entity instanceof Villager partner && data.isOnDuty(partner.getUUID())).isPresent();
    }

    private static void clearSocialTargets(Brain<Villager> brain) {
        boolean interacting = brain.getMemory(MemoryModuleType.INTERACTION_TARGET)
                .filter(Villager.class::isInstance).isPresent() || brain.hasMemoryValue(MemoryModuleType.BREED_TARGET);
        if (!interacting) return;
        brain.eraseMemory(MemoryModuleType.INTERACTION_TARGET);
        brain.eraseMemory(MemoryModuleType.BREED_TARGET);
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
    }

    private static final class DutyAwareVillagerSensor extends NearestLivingEntitySensor<Villager> {
        private final KingdomSavedData data;

        private DutyAwareVillagerSensor(KingdomSavedData data) {
            this.data = data;
        }

        @Override
        protected void doTick(ServerLevel level, Villager villager) {
            super.doTick(level, villager);
            var brain = villager.getBrain();
            brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).ifPresent(nearby ->
                    brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                            new DutyAwareVisibleEntities(villager, nearby, data)));
        }
    }

    private static final class DutyAwareVisibleEntities extends NearestVisibleLivingEntities {
        private final KingdomSavedData data;

        private DutyAwareVisibleEntities(Villager observer, List<LivingEntity> nearby, KingdomSavedData data) {
            super(observer, nearby);
            this.data = data;
        }

        private boolean available(LivingEntity candidate) {
            return !(candidate instanceof Villager villager) || !data.isOnDuty(villager.getUUID());
        }

        @Override
        public Optional<LivingEntity> findClosest(Predicate<LivingEntity> predicate) {
            return super.findClosest(candidate -> available(candidate) && predicate.test(candidate));
        }

        @Override
        public Iterable<LivingEntity> findAll(Predicate<LivingEntity> predicate) {
            return super.findAll(candidate -> available(candidate) && predicate.test(candidate));
        }

        @Override
        public Stream<LivingEntity> find(Predicate<LivingEntity> predicate) {
            return super.find(candidate -> available(candidate) && predicate.test(candidate));
        }

        @Override
        public boolean contains(LivingEntity candidate) {
            return available(candidate) && super.contains(candidate);
        }

        @Override
        public boolean contains(Predicate<LivingEntity> predicate) {
            return super.contains(candidate -> available(candidate) && predicate.test(candidate));
        }
    }

    private KingdomVillagerAi() {
    }
}
