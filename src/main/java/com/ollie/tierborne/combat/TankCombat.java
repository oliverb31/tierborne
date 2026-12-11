package com.ollie.tierborne.combat;

import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.data.PlayerProgress;
import com.ollie.tierborne.data.PlayerProgressSavedData;
import com.ollie.tierborne.dungeon.DungeonPartyManager;
import com.ollie.tierborne.playerclass.ShieldbearerPlayerClass;
import com.ollie.tierborne.playerclass.MinorAbilityScaling;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Creeper;
import com.ollie.tierborne.entity.IceMob;
import com.ollie.tierborne.entity.OrcMob;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class TankCombat {
    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final Map<UUID, StunState> STUNNED = new HashMap<>();
    private static final Map<UUID, TauntState> TAUNTED = new HashMap<>();

    private TankCombat() {
    }

    public static boolean input(ServerPlayer player, String attackId) {
        PlayerProgress progress = progress(player);
        if (!ShieldbearerPlayerClass.ID.equals(progress.playerClassId())
                || !progress.hasSkill(ShieldbearerPlayerClass.TANK)) return false;
        if ("shatter".equals(attackId)) {
            shatter(player);
            return true;
        }
        if ("taunt".equals(attackId)) {
            taunt(player);
            return true;
        }
        return false;
    }

    public static void tick(ServerPlayer player) {
        long now = player.level.getGameTime();
        tickStuns(player.getLevel(), now);
        tickTaunts(player, now);
    }

    public static List<AbilityStatus> statuses(ServerPlayer player) {
        State state = state(player);
        long now = player.level.getGameTime();
        List<AbilityStatus> statuses = new ArrayList<>();
        addCooldown(statuses, "Shatter", state.shatterCooldownUntil, state.shatterCooldownDuration, now);
        addCooldown(statuses, "Taunt", state.tauntCooldownUntil, state.tauntCooldownDuration, now);
        if (state.tauntUntil > now) statuses.add(new AbilityStatus("Taunt", (int) (state.tauntUntil - now),
                Math.max(1, state.tauntDuration), true, "ACTIVE"));
        return statuses;
    }

    public static boolean isStunned(LivingEntity entity) {
        StunState state = STUNNED.get(entity.getUUID());
        return state != null && state.until > entity.level.getGameTime();
    }

    public static void clear(LivingEntity entity) {
        StunState stun = STUNNED.remove(entity.getUUID());
        restoreAi(stun);
        TAUNTED.remove(entity.getUUID());
    }

    public static void reset(ServerPlayer player) {
        STATES.remove(player.getUUID());
        Iterator<Map.Entry<UUID, StunState>> stuns = STUNNED.entrySet().iterator();
        while (stuns.hasNext()) {
            StunState stun = stuns.next().getValue();
            if (stun.source.equals(player.getUUID())) {
                restoreAi(stun);
                stuns.remove();
            }
        }
        TAUNTED.values().removeIf(taunt -> taunt.tank.equals(player.getUUID()));
    }

    private static void shatter(ServerPlayer player) {
        State state = state(player);
        long now = player.level.getGameTime();
        if (state.shatterCooldownUntil > now) {
            player.displayClientMessage(Component.literal("Shatter is still recovering."), true);
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof ShieldItem)
                && !(player.getOffhandItem().getItem() instanceof ShieldItem)) {
            player.displayClientMessage(Component.literal("Shatter requires a shield in either hand."), true);
            return;
        }
        PlayerProgress progress = progress(player);
        double range = progress.hasSkill(ShieldbearerPlayerClass.SHATTER_RANGE)
                ? RpgBalanceConfig.TANK_UPGRADED_SHATTER_RANGE.get() : RpgBalanceConfig.TANK_SHATTER_RANGE.get();
        range *= MinorAbilityScaling.percentMultiplier(progress, ShieldbearerPlayerClass.SHATTER_RANGE_II);
        float damage = (progress.hasSkill(ShieldbearerPlayerClass.SHATTER_DAMAGE)
                ? RpgBalanceConfig.TANK_UPGRADED_SHATTER_DAMAGE.get()
                : RpgBalanceConfig.TANK_SHATTER_DAMAGE.get()).floatValue();
        damage *= (float) MinorAbilityScaling.percentMultiplier(progress, ShieldbearerPlayerClass.SHATTER_DAMAGE_II);
        double stunSeconds = progress.hasSkill(ShieldbearerPlayerClass.STUN_TIME)
                ? RpgBalanceConfig.TANK_UPGRADED_SHATTER_STUN_SECONDS.get()
                : RpgBalanceConfig.TANK_SHATTER_STUN_SECONDS.get();
        int stunTicks = RpgBalanceConfig.ticksValue(MinorAbilityScaling.increasedSeconds(stunSeconds, progress,
                ShieldbearerPlayerClass.STUN_TIME_II));
        Set<UUID> party = DungeonPartyManager.members(player);
        List<LivingEntity> targets = player.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range), target -> target != player && target.isAlive()
                        && !party.contains(target.getUUID()));
        for (LivingEntity target : targets) {
            target.hurt(DamageSource.playerAttack(player), damage);
            stun(target, player.getUUID(), now + stunTicks);
        }
        ServerLevel level = player.getLevel();
        level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.2D, player.getZ(),
                12, range * 0.35D, 0.15D, range * 0.35D, 0.02D);
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.2F, 0.65F);
        state.shatterCooldownDuration = RpgBalanceConfig.ticksValue(MinorAbilityScaling.reducedSeconds(
                RpgBalanceConfig.TANK_SHATTER_COOLDOWN_SECONDS.get(), progress,
                ShieldbearerPlayerClass.SHATTER_RECOVERY_I, ShieldbearerPlayerClass.SHATTER_RECOVERY_II));
        state.shatterCooldownUntil = now + state.shatterCooldownDuration;
        player.displayClientMessage(Component.literal("Shatter struck and stunned " + targets.size() + " target(s)."), true);
    }

    private static void taunt(ServerPlayer player) {
        State state = state(player);
        long now = player.level.getGameTime();
        if (state.tauntCooldownUntil > now) {
            player.displayClientMessage(Component.literal("Taunt is still recovering."), true);
            return;
        }
        PlayerProgress progress = progress(player);
        double range = progress.hasSkill(ShieldbearerPlayerClass.TAUNT_RANGE)
                ? RpgBalanceConfig.TANK_UPGRADED_TAUNT_RANGE.get() : RpgBalanceConfig.TANK_TAUNT_RANGE.get();
        range *= MinorAbilityScaling.percentMultiplier(progress, ShieldbearerPlayerClass.TAUNT_RANGE_II);
        double durationSeconds = progress.hasSkill(ShieldbearerPlayerClass.TAUNT_DURATION)
                ? RpgBalanceConfig.TANK_UPGRADED_TAUNT_DURATION_SECONDS.get()
                : RpgBalanceConfig.TANK_TAUNT_DURATION_SECONDS.get();
        int duration = RpgBalanceConfig.ticksValue(MinorAbilityScaling.increasedSeconds(durationSeconds, progress,
                ShieldbearerPlayerClass.TAUNT_DURATION_II));
        List<Mob> targets = hostileMobs(player, range);
        for (Mob mob : targets) {
            mob.setTarget(player);
            TAUNTED.put(mob.getUUID(), new TauntState(mob, player.getUUID(), now + duration));
        }
        state.tauntRange = range;
        state.tauntUntil = now + duration;
        state.tauntDuration = duration;
        state.tauntCooldownDuration = RpgBalanceConfig.ticksValue(MinorAbilityScaling.reducedSeconds(
                RpgBalanceConfig.TANK_TAUNT_COOLDOWN_SECONDS.get(), progress,
                ShieldbearerPlayerClass.TAUNT_RECOVERY_I, ShieldbearerPlayerClass.TAUNT_RECOVERY_II));
        state.tauntCooldownUntil = now + state.tauntCooldownDuration;
        player.getLevel().playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR,
                SoundSource.PLAYERS, 1.0F, 0.8F);
        player.displayClientMessage(Component.literal("Taunt drew the attention of " + targets.size() + " enemy/enemies."), true);
    }

    private static void tickTaunts(ServerPlayer player, long now) {
        State state = state(player);
        if (state.tauntUntil > now && now % 10L == 0L) {
            for (Mob mob : hostileMobs(player, state.tauntRange)) {
                mob.setTarget(player);
                TAUNTED.put(mob.getUUID(), new TauntState(mob, player.getUUID(), state.tauntUntil));
            }
        }
        Iterator<TauntState> iterator = TAUNTED.values().iterator();
        while (iterator.hasNext()) {
            TauntState taunt = iterator.next();
            if (taunt.until <= now || !taunt.mob.isAlive()) {
                iterator.remove();
                continue;
            }
            ServerPlayer tank = player.getServer().getPlayerList().getPlayer(taunt.tank);
            if (tank != null && tank.isAlive() && tank.level == taunt.mob.level) taunt.mob.setTarget(tank);
        }
    }

    private static List<Mob> hostileMobs(ServerPlayer player, double range) {
        AABB area = player.getBoundingBox().inflate(range);
        return player.level.getEntitiesOfClass(Mob.class, area, mob -> mob.isAlive() && mob instanceof Enemy);
    }

    private static void stun(LivingEntity target, UUID source, long until) {
        StunState previous = STUNNED.get(target.getUUID());
        boolean restoreNoAi = previous != null ? previous.restoreNoAi : target instanceof Mob mob && !mob.isNoAi();
        if (target instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.stopUsingItem();
            mob.setAggressive(false);
            if (mob instanceof Creeper creeper) creeper.setSwellDir(-1);
            if (mob instanceof OrcMob orc) orc.interruptAttack();
            if (mob instanceof IceMob iceMob) iceMob.interruptAttack();
            mob.setNoAi(true);
        }
        STUNNED.put(target.getUUID(), new StunState(target, source, until, restoreNoAi));
    }

    public static void applyStun(LivingEntity target, UUID source, int durationTicks) {
        stun(target, source, target.level.getGameTime() + Math.max(1, durationTicks));
    }

    private static void tickStuns(ServerLevel level, long now) {
        Iterator<Map.Entry<UUID, StunState>> iterator = STUNNED.entrySet().iterator();
        while (iterator.hasNext()) {
            StunState stun = iterator.next().getValue();
            if (stun.until <= now || !stun.entity.isAlive()) {
                restoreAi(stun);
                iterator.remove();
            } else if (stun.entity.level == level) {
                stun.entity.setDeltaMovement(0.0D, Math.min(0.0D, stun.entity.getDeltaMovement().y), 0.0D);
                stun.entity.fallDistance = 0.0F;
                if (stun.entity instanceof Creeper creeper) creeper.setSwellDir(-1);
            }
        }
    }

    private static void restoreAi(StunState stun) {
        if (stun != null && stun.restoreNoAi && stun.entity instanceof Mob mob && mob.isAlive()) mob.setNoAi(false);
    }

    private static void addCooldown(List<AbilityStatus> statuses, String name, long until, int duration, long now) {
        if (until > now) statuses.add(new AbilityStatus(name, (int) (until - now), Math.max(1, duration), false, "COOLDOWN"));
    }

    private static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.getUUID(), ignored -> new State());
    }

    private static PlayerProgress progress(ServerPlayer player) {
        return PlayerProgressSavedData.get(player.getServer()).get(player.getUUID());
    }

    private static final class State {
        long shatterCooldownUntil;
        int shatterCooldownDuration;
        long tauntCooldownUntil;
        int tauntCooldownDuration;
        long tauntUntil;
        int tauntDuration;
        double tauntRange;
    }

    private record StunState(LivingEntity entity, UUID source, long until, boolean restoreNoAi) {
    }

    private record TauntState(Mob mob, UUID tank, long until) {
    }
}
