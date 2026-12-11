package com.ollie.tierborne.combat;

import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.data.PlayerProgress;
import com.ollie.tierborne.data.PlayerProgressSavedData;
import com.ollie.tierborne.dungeon.DungeonPartyManager;
import com.ollie.tierborne.entity.FireballProjectile;
import com.ollie.tierborne.entity.ChainLightningProjectile;
import com.ollie.tierborne.entity.IceProjectile;
import com.ollie.tierborne.entity.MageVfxEntity;
import com.ollie.tierborne.item.ModItems;
import com.ollie.tierborne.item.MageStaffItem;
import com.ollie.tierborne.network.ModNetwork;
import com.ollie.tierborne.playerclass.MagePlayerClass;
import com.ollie.tierborne.playerclass.MinorAbilityScaling;
import com.ollie.tierborne.registry.ModAttributes;
import com.ollie.tierborne.registry.ModSounds;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public final class MageCombat {
    private static final Map<UUID, State> STATES = new HashMap<>();

    private MageCombat() {
    }

    public static boolean input(ServerPlayer player, String attackId) {
        if (!isMageAttack(attackId)) return false;
        if (!holdingStaff(player)) {
            player.displayClientMessage(Component.literal("Mage spells require a Mage Staff in your main hand."), true);
            return true;
        }
        State state = state(player);
        long now = player.level.getGameTime();
        long readyAt = state.cooldowns.getOrDefault(attackId, 0L);
        if (readyAt > now) {
            player.displayClientMessage(Component.literal(displayName(attackId) + " is ready in "
                    + String.format(java.util.Locale.ROOT, "%.1f", (readyAt - now) / 20.0D) + "s."), true);
            return true;
        }
        switch (attackId) {
            case "fireball_volley" -> fireballVolley(player);
            case "flame_ring" -> flameRing(player);
            case "ice_lance" -> iceLance(player);
            case "frost_nova" -> frostNova(player);
            case "venom_bolt" -> venomBolt(player);
            case "toxic_cloud" -> toxicCloud(player, state, now);
            case "chain_lightning" -> chainLightning(player);
            case "thunderstep" -> thunderstep(player);
            case "healing_pulse" -> healingPulse(player);
            case "purge" -> purge(player);
            case "adrenaline" -> adrenaline(player);
            default -> {
                return false;
            }
        }
        int duration = cooldownTicks(player, attackId);
        state.cooldowns.put(attackId, now + duration);
        state.cooldownDurations.put(attackId, duration);
        player.displayClientMessage(Component.literal("Cast " + displayName(attackId) + "."), true);
        return true;
    }

    public static boolean castStaffBolt(ServerPlayer player, ItemStack staff) {
        PlayerProgress progress = progress(player);
        if (!MagePlayerClass.ID.equals(progress.playerClassId())) {
            player.displayClientMessage(Component.literal("Only a Mage can channel the Mage Staff."), true);
            return false;
        }
        if (player.getCooldowns().isOnCooldown(staff.getItem())) return false;
        MageStaffItem mageStaff = staff.getItem() instanceof MageStaffItem item ? item : null;
        double speedMultiplier = mageStaff == null ? 1.0D : mageStaff.speedMultiplier();
        double cooldownSeconds = Math.max(0.1D, (RpgBalanceConfig.MAGE_STAFF_COOLDOWN_SECONDS.get()
                - arcaneBoltNodeCount(progress, MagePlayerClass.QUICK_FOCUS,
                MagePlayerClass.QUICK_FOCUS_II, MagePlayerClass.QUICK_FOCUS_III,
                MagePlayerClass.QUICK_FOCUS_IV, MagePlayerClass.POISON_PATH,
                MagePlayerClass.LIGHTNING_PATH, MagePlayerClass.DOCTOR_PATH)
                * RpgBalanceConfig.MAGE_STAFF_COOLDOWN_REDUCTION_PER_NODE.get()) / speedMultiplier);
        int cooldown = RpgBalanceConfig.ticksValue(cooldownSeconds);
        player.getCooldowns().addCooldown(staff.getItem(), Math.max(1, cooldown));
        ModNetwork.syncMageCast(player, 9, 0);

        double range = RpgBalanceConfig.MAGE_STAFF_RANGE.get()
                + arcaneBoltNodeCount(progress, MagePlayerClass.ARCANE_REACH,
                MagePlayerClass.ARCANE_REACH_II, MagePlayerClass.ARCANE_REACH_III,
                MagePlayerClass.ARCANE_REACH_IV) * RpgBalanceConfig.MAGE_STAFF_RANGE_PER_NODE.get();
        double boltDamage = RpgBalanceConfig.MAGE_STAFF_DAMAGE.get()
                + arcaneBoltNodeCount(progress, MagePlayerClass.ARCANE_POWER,
                MagePlayerClass.ARCANE_POWER_II, MagePlayerClass.ARCANE_POWER_III,
                MagePlayerClass.ARCANE_POWER_IV, MagePlayerClass.FIRE_PATH,
                MagePlayerClass.ICE_PATH) * RpgBalanceConfig.MAGE_STAFF_DAMAGE_PER_NODE.get();
        if (mageStaff != null) boltDamage *= mageStaff.damageMultiplier();
        if (progress.hasSkill(MagePlayerClass.ICE_MAGE)) {
            Vec3 origin = player.getEyePosition().add(0.0D, -0.15D, 0.0D);
            Vec3 direction = clippedEnd(player, range).subtract(origin).normalize();
            serverLevel(player).addFreshEntity(IceProjectile.arcaneStrike(player, origin, direction,
                    (float) boltDamage, range));
            player.level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.75F, 1.45F);
            return true;
        }
        LivingEntity target = firstTarget(player, range);
        Vec3 end = target == null ? clippedEnd(player, range) : target.getEyePosition();
        ParticleOptions particle = staffParticle(progress);
        double beamSpacing = progress.hasSkill(MagePlayerClass.LIGHTNING_MAGE) ? 0.6D
                : progress.hasSkill(MagePlayerClass.FIRE_MAGE) ? 0.55D : 0.35D;
        beam(serverLevel(player), player.getEyePosition().add(0.0D, -0.15D, 0.0D), end,
                particle, beamSpacing);
        player.level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 0.75F, 1.45F);

        if (progress.hasSkill(MagePlayerClass.FIRE_MAGE)) {
            vfx(player, end, MageVfxEntity.FIRE_EXPLOSION, 10, player.getYRot(), 0.0F);
        }

        if (progress.hasSkill(MagePlayerClass.DOCTOR)) {
            LivingEntity patient = target instanceof Player ? target : player;
            patient.heal((float) healing(player, 3.0D));
            burst(serverLevel(player), patient.position().add(0.0D, 1.0D, 0.0D),
                    ParticleTypes.HAPPY_VILLAGER, 14, 0.45D);
            return true;
        }
        if (target == null || target instanceof Player) return true;
        if (progress.hasSkill(MagePlayerClass.FIRE_MAGE)) {
            damage(player, target, boltDamage, Element.FIRE);
            double burnSeconds = RpgBalanceConfig.FIRE_MAGE_BURN_SECONDS.get()
                    + arcaneBoltNodeCount(progress, MagePlayerClass.ARCANE_BURN_I,
                    MagePlayerClass.ARCANE_BURN_II) * RpgBalanceConfig.MINOR_ABILITY_SECONDS_PER_NODE.get();
            ElementalCombat.applyFire(player, target, burnSeconds);
        } else if (progress.hasSkill(MagePlayerClass.POISON_MAGE)) {
            damage(player, target, boltDamage, Element.POISON);
            ElementalCombat.applyPoison(target,
                    RpgBalanceConfig.ticks(RpgBalanceConfig.POISON_MAGE_POISON_SECONDS), 0);
        } else if (progress.hasSkill(MagePlayerClass.LIGHTNING_MAGE)) {
            damage(player, target, ElementalCombat.lightningDamage(
                    target, boltDamage), Element.LIGHTNING);
            LivingEntity jump = nearestEnemy(player, target.position(), 5.0D, Set.of(target.getUUID()));
            if (jump != null) {
                beam(serverLevel(player), target.getEyePosition(), jump.getEyePosition(),
                        ParticleTypes.ELECTRIC_SPARK, 0.5D);
                damage(player, jump, ElementalCombat.lightningDamage(
                        jump, boltDamage * 0.6D), Element.LIGHTNING);
            }
        } else {
            damage(player, target, boltDamage);
        }
        return true;
    }

    public static void tick(ServerPlayer player) {
        PlayerProgress progress = progress(player);
        if (progress.hasSkill(MagePlayerClass.ICE_MAGE) && player.getTicksFrozen() > 0) {
            player.setTicksFrozen(Math.max(0, player.getTicksFrozen() - 3));
        }
        State state = STATES.get(player.getUUID());
        long now = player.level.getGameTime();
        if (state != null && !state.scheduledActions.isEmpty()) {
            List<ScheduledAction> ready = state.scheduledActions.stream()
                    .filter(action -> action.executeAt <= now).toList();
            state.scheduledActions.removeAll(ready);
            if (player.isAlive()) ready.forEach(action -> action.action.accept(player));
        }
        if (state != null && !state.hailFields.isEmpty()) tickHailFields(player, state, now);
        if (state == null || state.cloudUntil <= 0L) return;
        if (now >= state.cloudUntil || !player.isAlive()) {
            state.cloudUntil = 0L;
            return;
        }
        if (now % 5L == 0L) {
            double radius = toxicCloudRadius(progress);
            burst(serverLevel(player), state.cloudCenter.add(0.0D, 0.8D, 0.0D),
                    ParticleTypes.SPORE_BLOSSOM_AIR, 22, radius * 0.55D);
        }
        if (now % 20L != 0L) return;
        double radius = toxicCloudRadius(progress);
        for (LivingEntity target : enemies(player, state.cloudCenter, radius)) {
            damage(player, target, RpgBalanceConfig.TOXIC_CLOUD_DAMAGE.get()
                    * MinorAbilityScaling.percentMultiplier(progress,
                    MagePlayerClass.CLOUD_DAMAGE_I, MagePlayerClass.CLOUD_DAMAGE_II), Element.POISON);
            ElementalCombat.applyPoison(target, 50,
                    progress.hasSkill(MagePlayerClass.VIRULENT_VENOM) ? 1 : 0);
        }
    }

    public static List<AbilityStatus> statuses(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        if (state == null) return List.of();
        long now = player.level.getGameTime();
        List<AbilityStatus> result = new ArrayList<>();
        state.cooldowns.forEach((id, ready) -> {
            int remaining = (int) Math.max(0L, ready - now);
            if (remaining > 0) result.add(new AbilityStatus(displayName(id), remaining,
                    Math.max(1, state.cooldownDurations.getOrDefault(id, remaining)), false, "COOLDOWN"));
        });
        if (state.cloudUntil > now) result.add(new AbilityStatus("Toxic Cloud",
                (int) (state.cloudUntil - now), Math.max(1, state.cloudDuration), true, "ACTIVE"));
        state.hailFields.stream().max(Comparator.comparingLong(HailField::expiresAt))
                .filter(field -> field.expiresAt > now)
                .ifPresent(field -> result.add(new AbilityStatus("Hailpiercer Slow Field",
                        (int) (field.expiresAt - now), field.duration, true, "ACTIVE")));
        return result;
    }

    public static void reset(ServerPlayer player) {
        STATES.remove(player.getUUID());
    }

    private static void fireballVolley(ServerPlayer player) {
        PlayerProgress progress = progress(player);
        int count = progress.hasSkill(MagePlayerClass.VOLLEY_MASTERY) ? 5 : 3;
        double damage = RpgBalanceConfig.FIREBALL_VOLLEY_DAMAGE.get()
                * MinorAbilityScaling.percentMultiplier(progress,
                MagePlayerClass.VOLLEY_DAMAGE_I, MagePlayerClass.VOLLEY_DAMAGE_II);
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 origin = player.getEyePosition().add(direction.scale(0.55D)).add(0.0D, -0.2D, 0.0D);
        int circleVariant = Math.floorMod((int) (player.level.getGameTime() / 20L), 7);
        vfx(player, origin.add(direction.scale(0.2D)), MageVfxEntity.FIRE_CIRCLE,
                30, player.getYRot(), player.getXRot(), circleVariant);
        vfx(player, origin.add(direction.scale(0.7D)), MageVfxEntity.BIG_FIREBALL_CHARGE,
                24, player.getYRot(), player.getXRot());
        for (int index = 0; index < count; index++) {
            double offset = (index - (count - 1) / 2.0D) * 0.09D;
            double cosine = Math.cos(offset);
            double sine = Math.sin(offset);
            Vec3 shotDirection = new Vec3(direction.x * cosine - direction.z * sine, direction.y,
                    direction.x * sine + direction.z * cosine).normalize();
            int style = index;
            schedule(player, 4 + index * 4, caster -> {
                FireballProjectile projectile = new FireballProjectile(caster, (float) damage,
                        0.0F, 0.35F, 1.0F, style,
                        RpgBalanceConfig.FIREBALL_VOLLEY_EXPLOSION_RADIUS.get());
                projectile.setPos(origin.x, origin.y, origin.z);
                projectile.setDeltaMovement(shotDirection);
                serverLevel(caster).addFreshEntity(projectile);
                spellSound(caster, ModSounds.MAGE_FIRE_BALL.get(), 0.55F, 0.95F + style * 0.025F);
            });
        }
        spellSound(player, ModSounds.MAGE_FIRE_CIRCLE.get(), 0.9F, 1.0F);
        cast(player, 24, 0, ParticleTypes.FLAME, SoundEvents.BLAZE_SHOOT, 4);
    }

    private static void flameRing(ServerPlayer player) {
        PlayerProgress progress = progress(player);
        double radius = RpgBalanceConfig.FLAME_RING_RADIUS.get()
                + (progress.hasSkill(MagePlayerClass.INFERNO_CORE) ? 2.0D : 0.0D);
        double burnSeconds = RpgBalanceConfig.FIRE_MAGE_BURN_SECONDS.get()
                + (progress.hasSkill(MagePlayerClass.INFERNO_CORE) ? 3.0D : 0.0D);
        Vec3 impact = grounded(player, clippedEnd(player, RpgBalanceConfig.FLAME_RING_TARGET_RANGE.get()));
        vfx(player, impact, MageVfxEntity.METEOR, 60, player.getYRot(), 0.0F);
        spellSound(player, ModSounds.MAGE_METEOR_CREATE.get(), 1.0F, 1.0F);
        schedule(player, 20, caster -> spellSound(caster, ModSounds.MAGE_METEOR_SHOOT.get(), 0.8F, 1.0F));
        double damage = RpgBalanceConfig.FLAME_RING_DAMAGE.get()
                * MinorAbilityScaling.percentMultiplier(progress,
                MagePlayerClass.METEOR_DAMAGE_I, MagePlayerClass.METEOR_DAMAGE_II);
        schedule(player, 40, caster -> meteorImpact(caster, impact, radius, damage, burnSeconds));
        cast(player, 40, 1, ParticleTypes.LAVA, SoundEvents.FIRECHARGE_USE, 3);
    }

    private static void iceLance(ServerPlayer player) {
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 origin = player.getEyePosition().add(direction.scale(0.75D));
        serverLevel(player).addFreshEntity(IceProjectile.hailpiercer(player, origin, direction,
                RpgBalanceConfig.ICE_LANCE_RANGE.get()));
        spellSound(player, ModSounds.MAGE_ICE_CHARGE.get(), 0.9F, 1.05F);
        cast(player, 10, 0, ParticleTypes.SNOWFLAKE, SoundEvents.AMETHYST_BLOCK_CHIME, 3);
    }

    public static void hailpiercerImpact(ServerPlayer player, Vec3 rawImpact, Vec3 travelDirection,
                                         double anchorOffset) {
        Vec3 forward = new Vec3(travelDirection.x, 0.0D, travelDirection.z);
        if (forward.lengthSqr() < 1.0E-6D) forward = horizontalDirection(player);
        else forward = forward.normalize();

        PlayerProgress progress = progress(player);
        int sizeNodes = arcaneBoltNodeCount(progress, MagePlayerClass.PIERCING_LANCE,
                MagePlayerClass.HAIL_SIZE_II);
        double sizeMultiplier = 1.0D + sizeNodes
                * RpgBalanceConfig.ICE_LANCE_SIZE_PER_NODE_PERCENT.get() / 100.0D;
        double depth = RpgBalanceConfig.ICE_LANCE_TRIANGLE_DEPTH.get() * sizeMultiplier;
        double halfWidth = RpgBalanceConfig.ICE_LANCE_TRIANGLE_HALF_WIDTH.get() * sizeMultiplier;
        int fieldDuration = RpgBalanceConfig.ticks(RpgBalanceConfig.ICE_LANCE_FIELD_DURATION_SECONDS);
        int visualDuration = fieldDuration + 11;
        Vec3 tip = grounded(player, rawImpact.add(forward.scale(anchorOffset)), 48);
        Vec3 rearCenter = tip.subtract(forward.scale(depth));
        Vec3 right = new Vec3(-forward.z, 0.0D, forward.x);
        Vec3 rearLeft = grounded(player, rearCenter.add(right.scale(halfWidth)), 48);
        Vec3 rearRight = grounded(player, rearCenter.subtract(right.scale(halfWidth)), 48);
        float yaw = (float) Math.toDegrees(Math.atan2(-forward.x, forward.z));

        vfx(player, tip, MageVfxEntity.HAIL_FALLING_STRIKE, visualDuration, yaw, 0.0F, 0);
        schedule(player, 4, caster -> {
            vfx(caster, rearLeft, MageVfxEntity.HAIL_FALLING_STRIKE,
                    visualDuration, yaw, 0.0F, 1);
            vfx(caster, rearRight, MageVfxEntity.HAIL_FALLING_STRIKE,
                    visualDuration, yaw, 0.0F, 2);
        });
        schedule(player, 7, caster -> spellSoundAt(caster, tip,
                ModSounds.MAGE_ICE_SPIKE.get(), 0.8F, 0.95F));
        schedule(player, 11, caster -> activateHailField(
                caster, tip, rearLeft, rearRight, fieldDuration));
    }

    private static void activateHailField(ServerPlayer player, Vec3 tip, Vec3 rearLeft,
                                          Vec3 rearRight, int duration) {
        HailField field = new HailField(tip, rearLeft, rearRight,
                player.level.getGameTime() + duration, duration);
        state(player).hailFields.add(field);
        boolean hailstorm = progress(player).hasSkill(MagePlayerClass.HAIL_STORM);
        affectHailTargets(player, field, hailstorm);
        drawHailTriangle(serverLevel(player), field);
        Vec3 center = tip.add(rearLeft).add(rearRight).scale(1.0D / 3.0D);
        burst(serverLevel(player), center.add(0.0D, 0.25D, 0.0D),
                ParticleTypes.SNOWFLAKE, 10, 0.6D);
        spellSoundAt(player, center, ModSounds.MAGE_GLACIAL_SPIKES.get(), 0.9F, 1.0F);
    }

    private static void tickHailFields(ServerPlayer player, State state, long now) {
        state.hailFields.removeIf(field -> now >= field.expiresAt || !player.isAlive());
        if (now % 10L != 0L) return;
        for (HailField field : state.hailFields) {
            boolean hailstorm = progress(player).hasSkill(MagePlayerClass.HAIL_STORM);
            affectHailTargets(player, field, hailstorm && now % 20L == 0L);
            drawHailTriangle(serverLevel(player), field);
            if (hailstorm) drawHailstorm(serverLevel(player), field);
        }
    }

    private static void affectHailTargets(ServerPlayer player, HailField field, boolean dealDamage) {
        Set<UUID> party = DungeonPartyManager.members(player);
        double minimumX = Math.min(field.tip.x, Math.min(field.rearLeft.x, field.rearRight.x));
        double maximumX = Math.max(field.tip.x, Math.max(field.rearLeft.x, field.rearRight.x));
        double minimumY = Math.min(field.tip.y, Math.min(field.rearLeft.y, field.rearRight.y));
        double maximumY = Math.max(field.tip.y, Math.max(field.rearLeft.y, field.rearRight.y));
        double minimumZ = Math.min(field.tip.z, Math.min(field.rearLeft.z, field.rearRight.z));
        double maximumZ = Math.max(field.tip.z, Math.max(field.rearLeft.z, field.rearRight.z));
        AABB bounds = new AABB(minimumX, minimumY - 1.0D, minimumZ,
                maximumX, maximumY + 4.0D, maximumZ).inflate(0.3D, 0.0D, 0.3D);
        PlayerProgress progress = progress(player);
        int slowNodes = arcaneBoltNodeCount(progress, MagePlayerClass.HAIL_SLOW_I,
                MagePlayerClass.HAIL_SLOW_II);
        int slowAmplifier = RpgBalanceConfig.ICE_LANCE_SLOW_AMPLIFIER.get()
                + slowNodes * RpgBalanceConfig.ICE_LANCE_SLOW_PER_NODE.get();
        for (LivingEntity target : player.level.getEntitiesOfClass(LivingEntity.class, bounds,
                target -> canHailpiercerAffect(player, target, party)
                        && insideTriangle(target.position(), field.tip, field.rearLeft, field.rearRight))) {
            if (dealDamage) {
                damageWithoutKnockback(player, target, shatterDamage(player, target,
                        RpgBalanceConfig.ICE_LANCE_HAILSTORM_DAMAGE.get()), Element.ICE);
            }
            ElementalCombat.applyIce(player, target, 18, slowAmplifier, 0);
        }
    }

    private static boolean canHailpiercerAffect(ServerPlayer player, LivingEntity target,
                                                Set<UUID> party) {
        if (!target.isAlive() || target == player) return false;
        if (target instanceof Player targetPlayer
                && (targetPlayer.isCreative() || targetPlayer.isSpectator())) return false;
        return !(target instanceof Player) || !party.contains(target.getUUID());
    }

    private static boolean insideTriangle(Vec3 point, Vec3 first, Vec3 second, Vec3 third) {
        double firstCross = triangleCross(point, first, second);
        double secondCross = triangleCross(point, second, third);
        double thirdCross = triangleCross(point, third, first);
        boolean hasNegative = firstCross < -1.0E-6D || secondCross < -1.0E-6D
                || thirdCross < -1.0E-6D;
        boolean hasPositive = firstCross > 1.0E-6D || secondCross > 1.0E-6D
                || thirdCross > 1.0E-6D;
        return !(hasNegative && hasPositive);
    }

    private static double triangleCross(Vec3 point, Vec3 first, Vec3 second) {
        return (point.x - second.x) * (first.z - second.z)
                - (first.x - second.x) * (point.z - second.z);
    }

    private static void drawHailTriangle(ServerLevel level, HailField field) {
        Vec3 lift = new Vec3(0.0D, 0.18D, 0.0D);
        beam(level, field.tip.add(lift), field.rearLeft.add(lift), ParticleTypes.SNOWFLAKE, 0.7D);
        beam(level, field.rearLeft.add(lift), field.rearRight.add(lift), ParticleTypes.SNOWFLAKE, 0.7D);
        beam(level, field.rearRight.add(lift), field.tip.add(lift), ParticleTypes.SNOWFLAKE, 0.7D);
    }

    private static void drawHailstorm(ServerLevel level, HailField field) {
        double minimumX = Math.min(field.tip.x, Math.min(field.rearLeft.x, field.rearRight.x));
        double maximumX = Math.max(field.tip.x, Math.max(field.rearLeft.x, field.rearRight.x));
        double minimumZ = Math.min(field.tip.z, Math.min(field.rearLeft.z, field.rearRight.z));
        double maximumZ = Math.max(field.tip.z, Math.max(field.rearLeft.z, field.rearRight.z));
        for (int index = 0; index < 12; index++) {
            Vec3 point = new Vec3(minimumX + level.random.nextDouble() * (maximumX - minimumX),
                    field.tip.y + 2.5D + level.random.nextDouble() * 1.5D,
                    minimumZ + level.random.nextDouble() * (maximumZ - minimumZ));
            if (insideTriangle(point, field.tip, field.rearLeft, field.rearRight)) {
                level.sendParticles(ParticleTypes.SNOWFLAKE, point.x, point.y, point.z,
                        1, 0.05D, 0.2D, 0.05D, 0.01D);
            }
        }
    }

    private static void frostNova(ServerPlayer player) {
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 origin = player.getEyePosition().add(direction.scale(0.75D));
        serverLevel(player).addFreshEntity(IceProjectile.cryoPrison(player, origin, direction,
                RpgBalanceConfig.FROST_NOVA_RANGE.get()));
        spellSound(player, ModSounds.MAGE_ICE_CHARGE.get(), 1.0F, 0.8F);
        cast(player, 10, 1, ParticleTypes.ITEM_SNOWBALL, SoundEvents.AMETHYST_BLOCK_CHIME, 3);
    }

    private static void meteorImpact(ServerPlayer player, Vec3 center, double radius,
                                     double baseDamage, double burnSeconds) {
        for (LivingEntity target : enemiesInRadius(player, center, radius)) {
            damage(player, target, baseDamage, Element.FIRE);
            ElementalCombat.applyFire(player, target, burnSeconds);
            knockAway(center, target, 0.8D);
        }
        vfx(player, center, MageVfxEntity.METEOR_CROSS, 108, player.getYRot(), 0.0F);
        vfx(player, center, MageVfxEntity.RUPTURE, 54, player.getYRot(), 0.0F);
        vfx(player, center.add(0.0D, 0.15D, 0.0D), MageVfxEntity.FIRE_EXPLOSION,
                8, player.getYRot(), 0.0F);
        schedule(player, 3, caster -> vfx(caster, center, MageVfxEntity.RUBBLE,
                32, caster.getYRot(), 0.0F));
        outlineRing(serverLevel(player), center.add(0.0D, 0.15D, 0.0D), radius, ParticleTypes.FLAME);
        burst(serverLevel(player), center.add(0.0D, 0.35D, 0.0D), ParticleTypes.LARGE_SMOKE,
                8, Math.min(1.25D, radius * 0.2D));
        spellSoundAt(player, center, ModSounds.MAGE_METEOR_EXPLODE.get(), 1.0F, 1.0F);
    }

    public static void cryoPrisonImpact(ServerPlayer player, LivingEntity target) {
        PlayerProgress progress = progress(player);
        int durationNodes = arcaneBoltNodeCount(progress, MagePlayerClass.CRYO_DURATION_I,
                MagePlayerClass.CRYO_DURATION_II, MagePlayerClass.CRYO_DURATION_III);
        int prisonTicks = RpgBalanceConfig.ticksValue(RpgBalanceConfig.FROST_NOVA_DURATION_SECONDS.get()
                + durationNodes * RpgBalanceConfig.FROST_NOVA_DURATION_PER_NODE_SECONDS.get());
        Vec3 center = target.position();
        damageWithoutKnockback(player, target, shatterDamage(player, target,
                RpgBalanceConfig.FROST_NOVA_DAMAGE.get()), Element.ICE);
        ElementalCombat.applyIce(player, target, prisonTicks, 4, prisonTicks + 140);
        vfx(player, center, MageVfxEntity.CRYO_PRISON, 114, target.getYRot(), 0.0F);
        cryoTargetSpikes(player, target, prisonTicks);
        vfx(player, center, MageVfxEntity.CRYO_CAGE, prisonTicks, target.getYRot(), 0.0F);
        UUID targetId = target.getUUID();
        Vec3 releasePosition = center.add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        if (progress.hasSkill(MagePlayerClass.CRYO_SHARDS)) {
            schedule(player, prisonTicks, caster -> releaseCryoShards(caster, targetId, releasePosition));
        }
        burst(serverLevel(player), center.add(0.0D, 0.8D, 0.0D), ParticleTypes.ITEM_SNOWBALL,
                14, Math.min(1.4D, target.getBbWidth() * 0.6D + 0.5D));
        spellSoundAt(player, center, ModSounds.MAGE_ICE_BREAK.get(), 1.0F, 1.0F);
    }

    private static void cryoTargetSpikes(ServerPlayer player, LivingEntity target, int prisonTicks) {
        int[] effects = {MageVfxEntity.HAIL_SPIKE_CENTER, MageVfxEntity.HAIL_SPIKE_LEFT,
                MageVfxEntity.HAIL_SPIKE_RIGHT};
        double radius = Math.max(0.8D, target.getBbWidth() * 0.5D + 0.5D);
        int spikeCount = Math.max(6, Math.min(12,
                (int) Math.ceil(Math.PI * 2.0D * radius / 0.85D)));
        for (int index = 0; index < spikeCount; index++) {
            double angle = index * Math.PI * 2.0D / spikeCount;
            Vec3 spikePosition = grounded(player, target.position().add(
                    Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius));
            vfx(player, spikePosition, effects[index % effects.length], prisonTicks,
                    (float) Math.toDegrees(angle) + 90.0F, 0.0F);
        }
    }

    private static void releaseCryoShards(ServerPlayer player, UUID targetId, Vec3 fallbackPosition) {
        ServerLevel level = serverLevel(player);
        Vec3 center = fallbackPosition;
        double clearance = 1.2D;
        if (level.getEntity(targetId) instanceof LivingEntity target && target.isAlive()) {
            center = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
            clearance = Math.max(clearance, target.getBbWidth() * 0.65D + 0.4D);
        }
        PlayerProgress progress = progress(player);
        int damageNodes = arcaneBoltNodeCount(progress, MagePlayerClass.CRYO_SHARD_DAMAGE_I,
                MagePlayerClass.CRYO_SHARD_DAMAGE_II);
        float damage = (float) (RpgBalanceConfig.FROST_NOVA_SHARD_DAMAGE.get()
                + damageNodes * RpgBalanceConfig.FROST_NOVA_SHARD_DAMAGE_PER_NODE.get());
        for (int index = 0; index < 12; index++) {
            double angle = index * Math.PI * 2.0D / 12.0D;
            Vec3 direction = new Vec3(Math.cos(angle), 0.08D, Math.sin(angle)).normalize();
            Vec3 origin = center.add(direction.scale(clearance));
            level.addFreshEntity(new IceProjectile(player, origin, direction, damage));
        }
        spellSoundAt(player, center, ModSounds.MAGE_GLACIAL_SPIKES.get(), 1.0F, 1.05F);
    }

    private static void venomBolt(ServerPlayer player) {
        PlayerProgress progress = progress(player);
        double range = RpgBalanceConfig.VENOM_BOLT_RANGE.get()
                * MinorAbilityScaling.percentMultiplier(progress, MagePlayerClass.VENOM_RANGE_I);
        LivingEntity target = firstTarget(player, range);
        Vec3 end = target == null ? clippedEnd(player, range) : target.getEyePosition();
        beam(serverLevel(player), player.getEyePosition(), end, ParticleTypes.ENTITY_EFFECT, 0.3D);
        if (target != null && !(target instanceof Player)) {
            double damage = RpgBalanceConfig.VENOM_BOLT_DAMAGE.get()
                    * MinorAbilityScaling.percentMultiplier(progress,
                    MagePlayerClass.VENOM_DAMAGE_I, MagePlayerClass.VENOM_DAMAGE_II);
            damage(player, target, damage, Element.POISON);
            boolean virulent = progress.hasSkill(MagePlayerClass.VIRULENT_VENOM);
            ElementalCombat.applyPoison(target,
                    RpgBalanceConfig.ticksValue(virulent ? 9.0D : 6.0D), virulent ? 1 : 0);
        }
        cast(player, 14, 0, ParticleTypes.SPORE_BLOSSOM_AIR, SoundEvents.SLIME_SQUISH);
    }

    private static void toxicCloud(ServerPlayer player, State state, long now) {
        Vec3 target = clippedEnd(player, 18.0D);
        state.cloudCenter = target;
        state.cloudDuration = RpgBalanceConfig.ticksValue(RpgBalanceConfig.TOXIC_CLOUD_DURATION_SECONDS.get()
                + (progress(player).hasSkill(MagePlayerClass.PLAGUE_CLOUD) ? 4.0D : 0.0D));
        state.cloudUntil = now + state.cloudDuration;
        burst(serverLevel(player), target.add(0.0D, 0.8D, 0.0D), ParticleTypes.SPORE_BLOSSOM_AIR, 60,
                toxicCloudRadius(progress(player)) * 0.5D);
        cast(player, 18, 1, ParticleTypes.ENTITY_EFFECT, SoundEvents.BREWING_STAND_BREW);
    }

    private static void chainLightning(ServerPlayer player) {
        PlayerProgress progress = progress(player);
        int maximumTargets = progress.hasSkill(MagePlayerClass.CONDUCTIVITY) ? 5 : 3;
        double jumpRange = RpgBalanceConfig.CHAIN_LIGHTNING_RANGE.get()
                + (progress.hasSkill(MagePlayerClass.CONDUCTIVITY) ? 3.0D : 0.0D);
        ChainLightningProjectile projectile = new ChainLightningProjectile(player,
                RpgBalanceConfig.CHAIN_LIGHTNING_PROJECTILE_SPEED.get(),
                RpgBalanceConfig.CHAIN_LIGHTNING_PROJECTILE_RANGE.get(), jumpRange,
                maximumTargets, (float) (RpgBalanceConfig.CHAIN_LIGHTNING_DAMAGE.get()
                * MinorAbilityScaling.percentMultiplier(progress,
                MagePlayerClass.CHAIN_DAMAGE_I, MagePlayerClass.CHAIN_DAMAGE_II)));
        serverLevel(player).addFreshEntity(projectile);
        spellSound(player, ModSounds.MAGE_THUNDER_STRIKE.get(), 0.85F, 1.2F);
        cast(player, 16, 0, ParticleTypes.ELECTRIC_SPARK, SoundEvents.LIGHTNING_BOLT_IMPACT);
    }

    public static void chainLightningImpact(ServerPlayer player, LivingEntity firstTarget,
                                            int maximumTargets, double jumpRange, float baseDamage) {
        Set<UUID> struck = new HashSet<>();
        Vec3 from = player.getEyePosition();
        LivingEntity current = firstTarget;
        for (int index = 0; index < maximumTargets && current != null; index++) {
            beam(serverLevel(player), from, current.getEyePosition(), ParticleTypes.ELECTRIC_SPARK, 0.22D);
            vfx(player, current.position(), MageVfxEntity.THUNDER_STRIKE, 12,
                    current.getYRot(), 0.0F, index % 4);
            double strikeDamage = baseDamage * Math.pow(0.85D, index);
            damage(player, current, ElementalCombat.lightningDamage(current, strikeDamage), Element.LIGHTNING);
            current.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1));
            struck.add(current.getUUID());
            from = current.getEyePosition();
            current = nearestEnemy(player, current.position(), jumpRange, struck);
        }
        spellSound(player, ModSounds.MAGE_THUNDER_STRIKE.get(), 1.0F, 1.0F);
    }

    private static void thunderstep(ServerPlayer player) {
        PlayerProgress progress = progress(player);
        double distance = RpgBalanceConfig.THUNDERSTEP_RANGE.get()
                + (progress.hasSkill(MagePlayerClass.OVERCHARGE) ? 4.0D : 0.0D);
        Vec3 start = player.position();
        Vec3 destination = clippedEnd(player, distance).subtract(player.getLookAngle().normalize().scale(0.8D));
        double damage = RpgBalanceConfig.THUNDERSTEP_DAMAGE.get()
                * (progress.hasSkill(MagePlayerClass.OVERCHARGE) ? 1.4D : 1.0D)
                * MinorAbilityScaling.percentMultiplier(progress,
                MagePlayerClass.THUNDERSTEP_DAMAGE_I, MagePlayerClass.THUNDERSTEP_DAMAGE_II);
        vfx(player, start, MageVfxEntity.THUNDER_TELEPORT, 18, player.getYRot(), 0.0F);
        vfx(player, start, MageVfxEntity.THUNDER_EXPLOSION, 18, player.getYRot(), 0.0F);
        shockArea(player, start, damage);
        player.teleportTo(destination.x, destination.y, destination.z);
        if (!player.level.noCollision(player)) {
            player.teleportTo(start.x, start.y, start.z);
            player.displayClientMessage(Component.literal(
                    "Thunderstep destination was blocked; you returned to your starting position."), true);
        }
        shockArea(player, player.position(), damage);
        vfx(player, player.position(), MageVfxEntity.THUNDER_TELEPORT, 18,
                player.getYRot(), 0.0F);
        vfx(player, player.position(), MageVfxEntity.THUNDER_EXPLOSION, 18,
                player.getYRot(), 0.0F);
        spellSound(player, ModSounds.MAGE_THUNDER_TELEPORT.get(), 1.0F, 1.0F);
        beam(serverLevel(player), start.add(0.0D, 1.0D, 0.0D), player.position().add(0.0D, 1.0D, 0.0D),
                ParticleTypes.ELECTRIC_SPARK, 0.3D);
        cast(player, 12, 2, ParticleTypes.ELECTRIC_SPARK, SoundEvents.LIGHTNING_BOLT_THUNDER);
    }

    private static void healingPulse(ServerPlayer player) {
        PlayerProgress progress = progress(player);
        double radius = doctorRadius(progress, RpgBalanceConfig.HEALING_PULSE_RADIUS.get());
        double amount = healing(player, RpgBalanceConfig.HEALING_PULSE_HEALTH.get()
                * (progress.hasSkill(MagePlayerClass.TRIAGE) ? 1.35D : 1.0D)
                * MinorAbilityScaling.percentMultiplier(progress,
                MagePlayerClass.PULSE_POWER_I, MagePlayerClass.PULSE_POWER_II));
        for (Player patient : player.level.getEntitiesOfClass(Player.class,
                new AABB(player.position(), player.position()).inflate(radius), Player::isAlive)) {
            double adjusted = progress.hasSkill(MagePlayerClass.TRIAGE)
                    && patient.getHealth() < patient.getMaxHealth() * 0.4F ? amount * 1.5D : amount;
            patient.heal((float) adjusted);
            burst(serverLevel(player), patient.position().add(0.0D, 1.0D, 0.0D),
                    ParticleTypes.HEART, 8, 0.35D);
        }
        cast(player, 18, 1, ParticleTypes.HAPPY_VILLAGER, SoundEvents.PLAYER_LEVELUP);
    }

    private static void purge(ServerPlayer player) {
        PlayerProgress progress = progress(player);
        double radius = doctorRadius(progress, RpgBalanceConfig.PURGE_RADIUS.get());
        for (Player patient : player.level.getEntitiesOfClass(Player.class,
                new AABB(player.position(), player.position()).inflate(radius), Player::isAlive)) {
            ElementalCombat.cleanse(patient);
            burst(serverLevel(player), patient.position().add(0.0D, 1.0D, 0.0D),
                    ParticleTypes.END_ROD, 12, 0.4D);
        }
        for (LivingEntity target : enemies(player, player.position(), radius)) {
            if (target.getMobType() == MobType.UNDEAD) damage(player, target, RpgBalanceConfig.PURGE_DAMAGE.get());
        }
        spellSound(player, ModSounds.MAGE_BARRIER_BREAK.get(), 0.9F, 1.2F);
        cast(player, 20, 1, ParticleTypes.END_ROD, SoundEvents.TOTEM_USE);
    }

    private static void adrenaline(ServerPlayer player) {
        PlayerProgress progress = progress(player);
        double radius = doctorRadius(progress, RpgBalanceConfig.HEALING_PULSE_RADIUS.get());
        int duration = RpgBalanceConfig.ticksValue(MinorAbilityScaling.increasedSeconds(
                RpgBalanceConfig.ADRENALINE_DURATION_SECONDS.get(), progress,
                MagePlayerClass.ADRENALINE_DURATION_I, MagePlayerClass.ADRENALINE_DURATION_II));
        for (Player patient : player.level.getEntitiesOfClass(Player.class,
                new AABB(player.position(), player.position()).inflate(radius), Player::isAlive)) {
            patient.addEffect(new MobEffectInstance(MobEffects.REGENERATION, duration, 0));
            patient.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, 0));
            patient.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, duration, 0));
            burst(serverLevel(player), patient.position().add(0.0D, 1.0D, 0.0D),
                    ParticleTypes.WAX_ON, 14, 0.45D);
        }
        cast(player, 20, 1, ParticleTypes.WAX_ON, SoundEvents.BEACON_POWER_SELECT);
    }

    private static void shockArea(ServerPlayer player, Vec3 center, double damage) {
        double radius = RpgBalanceConfig.THUNDERSTEP_RADIUS.get();
        for (LivingEntity target : enemies(player, center, radius)) {
            damage(player, target, ElementalCombat.lightningDamage(target, damage), Element.LIGHTNING);
            knockAway(center, target, 0.65D);
        }
        ring(serverLevel(player), center.add(0.0D, 0.25D, 0.0D), radius, ParticleTypes.ELECTRIC_SPARK);
    }

    private static double shatterDamage(ServerPlayer player, LivingEntity target, double base) {
        if (progress(player).hasSkill(MagePlayerClass.SHATTER)
                && target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            return base * (1.0D + RpgBalanceConfig.ICE_SHATTER_BONUS_PERCENT.get() / 100.0D);
        }
        return base;
    }

    private static double healing(ServerPlayer player, double base) {
        return base * (1.0D + RpgBalanceConfig.DOCTOR_HEALING_BONUS_PERCENT.get() / 100.0D);
    }

    private static void damage(ServerPlayer player, LivingEntity target, double base) {
        damage(player, target, base, null);
    }

    private static void damage(ServerPlayer player, LivingEntity target, double base, Element element) {
        if (target == player || target instanceof Player) return;
        float elementalBase = element == null ? (float) base
                : ElementalCombat.modifyDamage(target, element, (float) base);
        float amount = (float) (elementalBase * player.getAttributeValue(ModAttributes.MAGIC_DAMAGE.get()));
        target.hurt(net.minecraft.world.damagesource.DamageSource.indirectMagic(player, player), amount);
    }

    public static void iceArcaneStrikeImpact(ServerPlayer player, LivingEntity target, float damage) {
        if (target instanceof Player) return;
        damageWithoutKnockback(player, target, damage, Element.ICE);
        ElementalCombat.applyIce(player, target,
                RpgBalanceConfig.ticks(RpgBalanceConfig.ICE_MAGE_SLOW_SECONDS), 1, 0);
    }

    private static void damageWithoutKnockback(ServerPlayer player, LivingEntity target,
                                               double base, Element element) {
        Vec3 existingMovement = target.getDeltaMovement();
        damage(player, target, base, element);
        target.setDeltaMovement(existingMovement);
    }

    private static List<LivingEntity> enemies(ServerPlayer player, Vec3 center, double radius) {
        return player.level.getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(radius), target -> target.isAlive()
                        && target != player && !(target instanceof Player));
    }

    private static List<LivingEntity> enemiesInRadius(ServerPlayer player, Vec3 center, double radius) {
        double radiusSquared = radius * radius;
        return enemies(player, center, radius).stream()
                .filter(target -> target.position().distanceToSqr(center) <= radiusSquared)
                .toList();
    }

    private static LivingEntity firstTarget(ServerPlayer player, double range) {
        Vec3 start = player.getEyePosition();
        Vec3 end = clippedEnd(player, range);
        Vec3 ray = end.subtract(start);
        if (progress(player).hasSkill(MagePlayerClass.DOCTOR)) {
            double expansion = RpgBalanceConfig.DOCTOR_HEAL_TARGET_HITBOX_EXPANSION.get();
            LivingEntity patient = player.level.getEntitiesOfClass(Player.class,
                            new AABB(start, end).inflate(expansion + 1.0D),
                            target -> target != player && target.isAlive())
                    .stream()
                    .filter(target -> target.getBoundingBox().inflate(expansion).clip(start, end).isPresent())
                    .min(Comparator.comparingDouble(player::distanceToSqr))
                    .orElse(null);
            if (patient != null) return patient;
        }
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, end,
                player.getBoundingBox().expandTowards(ray).inflate(1.0D),
                entity -> entity instanceof LivingEntity living && living.isAlive()
                        && entity != player && entity.isPickable(), ray.lengthSqr());
        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    private static List<LivingEntity> firstTargetList(ServerPlayer player, double range) {
        LivingEntity target = firstTarget(player, range);
        return target == null || target instanceof Player ? List.of() : List.of(target);
    }

    private static List<LivingEntity> targetsAlongRay(ServerPlayer player, double range, double width) {
        Vec3 start = player.getEyePosition();
        Vec3 end = clippedEnd(player, range);
        Vec3 ray = end.subtract(start);
        double lengthSquared = ray.lengthSqr();
        return player.level.getEntitiesOfClass(LivingEntity.class,
                        new AABB(start, end).inflate(width), target -> target.isAlive()
                                && target != player && !(target instanceof Player))
                .stream().filter(target -> {
                    double projection = target.getEyePosition().subtract(start).dot(ray) / lengthSquared;
                    if (projection < 0.0D || projection > 1.0D) return false;
                    return target.getEyePosition().distanceTo(start.add(ray.scale(projection))) <= width;
                }).sorted(Comparator.comparingDouble(player::distanceToSqr)).toList();
    }

    private static LivingEntity nearestEnemy(ServerPlayer player, Vec3 center, double radius, Set<UUID> excluded) {
        return enemies(player, center, radius).stream().filter(target -> !excluded.contains(target.getUUID()))
                .filter(player::hasLineOfSight).min(Comparator.comparingDouble(target -> target.distanceToSqr(center)))
                .orElse(null);
    }

    private static Vec3 clippedEnd(ServerPlayer player, double range) {
        Vec3 start = player.getEyePosition();
        return clippedEnd(player, start, player.getLookAngle(), range);
    }

    private static Vec3 clippedEnd(ServerPlayer player, Vec3 start, Vec3 direction, double range) {
        Vec3 end = start.add(direction.normalize().scale(range));
        HitResult hit = player.level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
    }

    private static Vec3 horizontalDirection(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0.0D, look.z);
        return horizontal.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 0.0D, 1.0D) : horizontal.normalize();
    }

    private static double horizontalDistance(Vec3 first, Vec3 second) {
        double x = first.x - second.x;
        double z = first.z - second.z;
        return Math.sqrt(x * x + z * z);
    }

    private static Vec3 grounded(ServerPlayer player, Vec3 position) {
        return grounded(player, position, 16);
    }

    private static Vec3 grounded(ServerPlayer player, Vec3 position, int maximumDepth) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(
                position.x, Math.min(position.y, player.level.getMaxBuildHeight() - 1), position.z);
        for (int depth = 0; depth <= maximumDepth
                && cursor.getY() > player.level.getMinBuildHeight(); depth++) {
            if (!player.level.getBlockState(cursor).getCollisionShape(player.level, cursor).isEmpty()) {
                return new Vec3(position.x, cursor.getY() + 1.01D, position.z);
            }
            cursor.move(0, -1, 0);
        }
        return position;
    }

    private static void cast(ServerPlayer player, int duration, int style,
                             ParticleOptions particle, net.minecraft.sounds.SoundEvent sound) {
        cast(player, duration, style, particle, sound, 20);
    }

    private static void cast(ServerPlayer player, int duration, int style,
                             ParticleOptions particle, net.minecraft.sounds.SoundEvent sound, int particleCount) {
        ModNetwork.syncMageCast(player, duration, style);
        burst(serverLevel(player), player.position().add(0.0D, 1.0D, 0.0D), particle,
                particleCount, 0.4D);
        player.level.playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 0.9F, 1.1F);
        player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
    }

    private static void schedule(ServerPlayer player, int delayTicks, Consumer<ServerPlayer> action) {
        state(player).scheduledActions.add(new ScheduledAction(
                player.level.getGameTime() + Math.max(0, delayTicks), action));
    }

    private static void vfx(ServerPlayer player, Vec3 position, int effect, int duration,
                            float yaw, float pitch) {
        vfx(player, position, effect, duration, yaw, pitch, 0);
    }

    private static void vfx(ServerPlayer player, Vec3 position, int effect, int duration,
                            float yaw, float pitch, int variant) {
        MageVfxEntity.spawn(serverLevel(player), position, effect, duration, yaw, pitch, variant);
    }

    private static void spellSound(ServerPlayer player, net.minecraft.sounds.SoundEvent sound,
                                   float volume, float pitch) {
        player.level.playSound(null, player.blockPosition(), sound,
                SoundSource.PLAYERS, volume, pitch);
    }

    private static void spellSoundAt(ServerPlayer player, Vec3 position,
                                     net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        player.level.playSound(null, position.x, position.y, position.z, sound,
                SoundSource.PLAYERS, volume, pitch);
    }

    private static void beam(ServerLevel level, Vec3 start, Vec3 end,
                             ParticleOptions particle, double spacing) {
        double distance = start.distanceTo(end);
        int steps = Math.max(1, (int) Math.ceil(distance / spacing));
        for (int index = 0; index <= steps; index++) {
            Vec3 point = start.lerp(end, index / (double) steps);
            level.sendParticles(particle, point.x, point.y, point.z, 1, 0.025D, 0.025D, 0.025D, 0.0D);
        }
    }

    private static void ring(ServerLevel level, Vec3 center, double radius, ParticleOptions particle) {
        int points = Math.max(28, (int) Math.round(radius * 12.0D));
        for (int index = 0; index < points; index++) {
            double angle = index * Math.PI * 2.0D / points;
            level.sendParticles(particle, center.x + Math.cos(angle) * radius, center.y,
                    center.z + Math.sin(angle) * radius, 2, 0.06D, 0.12D, 0.06D, 0.01D);
        }
    }

    private static void outlineRing(ServerLevel level, Vec3 center, double radius, ParticleOptions particle) {
        int points = Math.max(12, (int) Math.round(radius * 3.0D));
        for (int index = 0; index < points; index++) {
            double angle = index * Math.PI * 2.0D / points;
            level.sendParticles(particle, center.x + Math.cos(angle) * radius, center.y,
                    center.z + Math.sin(angle) * radius, 1, 0.02D, 0.04D, 0.02D, 0.0D);
        }
    }

    private static void burst(ServerLevel level, Vec3 center, ParticleOptions particle,
                              int count, double spread) {
        level.sendParticles(particle, center.x, center.y, center.z, count,
                spread, spread, spread, 0.04D);
    }

    private static void knockAway(Vec3 center, LivingEntity target, double strength) {
        Vec3 direction = target.position().subtract(center).normalize().scale(strength);
        target.push(direction.x, 0.25D, direction.z);
    }

    private static ParticleOptions staffParticle(PlayerProgress progress) {
        if (progress.hasSkill(MagePlayerClass.FIRE_MAGE)) return ParticleTypes.FLAME;
        if (progress.hasSkill(MagePlayerClass.ICE_MAGE)) return ParticleTypes.SNOWFLAKE;
        if (progress.hasSkill(MagePlayerClass.POISON_MAGE)) return ParticleTypes.SPORE_BLOSSOM_AIR;
        if (progress.hasSkill(MagePlayerClass.LIGHTNING_MAGE)) return ParticleTypes.ELECTRIC_SPARK;
        if (progress.hasSkill(MagePlayerClass.DOCTOR)) return ParticleTypes.HAPPY_VILLAGER;
        return ParticleTypes.ENCHANT;
    }

    private static double toxicCloudRadius(PlayerProgress progress) {
        return RpgBalanceConfig.TOXIC_CLOUD_RADIUS.get()
                + (progress.hasSkill(MagePlayerClass.PLAGUE_CLOUD) ? 2.0D : 0.0D);
    }

    private static double doctorRadius(PlayerProgress progress, double base) {
        return base + (progress.hasSkill(MagePlayerClass.FIELD_MEDIC)
                ? RpgBalanceConfig.FIELD_MEDIC_RADIUS_BONUS.get() : 0.0D);
    }

    private static int cooldownTicks(ServerPlayer player, String attackId) {
        PlayerProgress progress = progress(player);
        double seconds = switch (attackId) {
            case "fireball_volley" -> RpgBalanceConfig.FIREBALL_VOLLEY_COOLDOWN_SECONDS.get();
            case "flame_ring" -> RpgBalanceConfig.FLAME_RING_COOLDOWN_SECONDS.get();
            case "ice_lance" -> RpgBalanceConfig.ICE_LANCE_COOLDOWN_SECONDS.get();
            case "frost_nova" -> RpgBalanceConfig.FROST_NOVA_COOLDOWN_SECONDS.get();
            case "venom_bolt" -> RpgBalanceConfig.VENOM_BOLT_COOLDOWN_SECONDS.get();
            case "toxic_cloud" -> RpgBalanceConfig.TOXIC_CLOUD_COOLDOWN_SECONDS.get();
            case "chain_lightning" -> RpgBalanceConfig.CHAIN_LIGHTNING_COOLDOWN_SECONDS.get();
            case "thunderstep" -> RpgBalanceConfig.THUNDERSTEP_COOLDOWN_SECONDS.get();
            case "healing_pulse" -> RpgBalanceConfig.HEALING_PULSE_COOLDOWN_SECONDS.get();
            case "purge" -> RpgBalanceConfig.PURGE_COOLDOWN_SECONDS.get();
            case "adrenaline" -> RpgBalanceConfig.ADRENALINE_COOLDOWN_SECONDS.get();
            default -> 1.0D;
        };
        if (progress.hasSkill(MagePlayerClass.FIELD_MEDIC)
                && (attackId.equals("healing_pulse") || attackId.equals("purge") || attackId.equals("adrenaline"))) {
            seconds *= 1.0D - RpgBalanceConfig.FIELD_MEDIC_COOLDOWN_REDUCTION_PERCENT.get() / 100.0D;
        }
        String[] recoveryNodes = switch (attackId) {
            case "fireball_volley" -> new String[]{MagePlayerClass.VOLLEY_RECOVERY_I, MagePlayerClass.VOLLEY_RECOVERY_II};
            case "flame_ring" -> new String[]{MagePlayerClass.METEOR_RECOVERY_I, MagePlayerClass.METEOR_RECOVERY_II};
            case "venom_bolt" -> new String[]{MagePlayerClass.VENOM_RECOVERY_I, MagePlayerClass.VENOM_RECOVERY_II};
            case "toxic_cloud" -> new String[]{MagePlayerClass.CLOUD_RECOVERY_I, MagePlayerClass.CLOUD_RECOVERY_II};
            case "chain_lightning" -> new String[]{MagePlayerClass.CHAIN_RECOVERY_I, MagePlayerClass.CHAIN_RECOVERY_II};
            case "thunderstep" -> new String[]{MagePlayerClass.THUNDERSTEP_RECOVERY_I, MagePlayerClass.THUNDERSTEP_RECOVERY_II};
            case "healing_pulse" -> new String[]{MagePlayerClass.PULSE_RECOVERY_I, MagePlayerClass.PULSE_RECOVERY_II};
            case "purge" -> new String[]{MagePlayerClass.PURGE_RECOVERY_I, MagePlayerClass.PURGE_RECOVERY_II};
            case "adrenaline" -> new String[]{MagePlayerClass.ADRENALINE_RECOVERY_I, MagePlayerClass.ADRENALINE_RECOVERY_II};
            default -> new String[0];
        };
        seconds = MinorAbilityScaling.reducedSeconds(seconds, progress, recoveryNodes);
        return Math.max(1, RpgBalanceConfig.ticksValue(seconds));
    }

    private static String displayName(String id) {
        return switch (id) {
            case "fireball_volley" -> "Blazing Barrage";
            case "flame_ring" -> "Meteor of Doom";
            case "ice_lance" -> "Hailpiercer";
            case "frost_nova" -> "Cryo Prison";
            case "venom_bolt" -> "Venom Bolt";
            case "toxic_cloud" -> "Toxic Cloud";
            case "chain_lightning" -> "Chain Lightning";
            case "thunderstep" -> "Thunderstep";
            case "healing_pulse" -> "Healing Pulse";
            case "purge" -> "Purge";
            case "adrenaline" -> "Adrenaline";
            default -> id;
        };
    }

    private static boolean isMageAttack(String id) {
        return id.equals("fireball_volley") || id.equals("flame_ring") || id.equals("ice_lance")
                || id.equals("frost_nova") || id.equals("venom_bolt") || id.equals("toxic_cloud")
                || id.equals("chain_lightning") || id.equals("thunderstep")
                || id.equals("healing_pulse") || id.equals("purge") || id.equals("adrenaline");
    }

    private static boolean holdingStaff(ServerPlayer player) {
        return player.getMainHandItem().getItem() instanceof MageStaffItem;
    }

    private static PlayerProgress progress(ServerPlayer player) {
        return PlayerProgressSavedData.get(player.getServer()).get(player.getUUID());
    }

    private static int arcaneBoltNodeCount(PlayerProgress progress, String... skillIds) {
        int count = 0;
        for (String skillId : skillIds) if (progress.hasSkill(skillId)) count++;
        return count;
    }

    private static ServerLevel serverLevel(ServerPlayer player) {
        return (ServerLevel) player.level;
    }

    private static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.getUUID(), ignored -> new State());
    }

    private static final class State {
        private final Map<String, Long> cooldowns = new HashMap<>();
        private final Map<String, Integer> cooldownDurations = new HashMap<>();
        private final List<ScheduledAction> scheduledActions = new ArrayList<>();
        private final List<HailField> hailFields = new ArrayList<>();
        private Vec3 cloudCenter = Vec3.ZERO;
        private long cloudUntil;
        private int cloudDuration;
    }

    private record ScheduledAction(long executeAt, Consumer<ServerPlayer> action) {
    }

    private record HailField(Vec3 tip, Vec3 rearLeft, Vec3 rearRight,
                             long expiresAt, int duration) {
    }
}
