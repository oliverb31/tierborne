package com.ollie.tierborne.combat;

import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.data.PlayerProgress;
import com.ollie.tierborne.data.PlayerProgressSavedData;
import com.ollie.tierborne.dungeon.DungeonPartyManager;
import com.ollie.tierborne.playerclass.ShieldbearerPlayerClass;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PaladinCombat {
    private static final Map<UUID, State> STATES = new HashMap<>();

    private PaladinCombat() {
    }

    public static boolean input(ServerPlayer player, String attackId) {
        if (!"shieldbash".equals(attackId)) return false;
        PlayerProgress progress = progress(player);
        if (!ShieldbearerPlayerClass.ID.equals(progress.playerClassId())
                || !progress.hasSkill(ShieldbearerPlayerClass.PALADIN)) return false;
        startShieldbash(player, progress);
        return true;
    }

    public static void tick(ServerPlayer player) {
        State state = state(player);
        if (!state.shieldbashActive) return;
        long now = player.level.getGameTime();
        if (now >= state.shieldbashUntil || !player.isAlive()) {
            finishShieldbash(player, state);
            return;
        }
        player.setDeltaMovement(state.direction.x * state.speed,
                Math.max(player.getDeltaMovement().y, -0.15D), state.direction.z * state.speed);
        player.hasImpulse = true;
        hitShieldbashTargets(player, state);
        player.getLevel().sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.2D,
                player.getZ(), 2, 0.25D, 0.05D, 0.25D, 0.01D);
        if (player.horizontalCollision) finishShieldbash(player, state);
    }

    public static List<AbilityStatus> statuses(ServerPlayer player) {
        State state = state(player);
        long now = player.level.getGameTime();
        List<AbilityStatus> statuses = new ArrayList<>();
        if (state.shieldbashActive && state.shieldbashUntil > now) {
            statuses.add(new AbilityStatus("Shieldbash", (int) (state.shieldbashUntil - now),
                    Math.max(1, state.shieldbashDuration), true, "CHARGING"));
        } else if (state.cooldownUntil > now) {
            statuses.add(new AbilityStatus("Shieldbash", (int) (state.cooldownUntil - now),
                    Math.max(1, state.cooldownDuration), false, "COOLDOWN"));
        }
        return statuses;
    }

    public static float modifyUnholyDamage(ServerPlayer player, LivingEntity target, float amount) {
        PlayerProgress progress = progress(player);
        if (!ShieldbearerPlayerClass.ID.equals(progress.playerClassId())
                || !progress.hasSkill(ShieldbearerPlayerClass.PALADIN)
                || target.getMobType() != MobType.UNDEAD) return amount;
        return (float) (amount * (1.0D + RpgBalanceConfig.PALADIN_UNHOLY_DAMAGE_PERCENT.get() / 100.0D));
    }

    public static void onDamageApplied(ServerPlayer player, LivingEntity target, float damage) {
        if (damage <= 0.0F) return;
        PlayerProgress progress = progress(player);
        if (!ShieldbearerPlayerClass.ID.equals(progress.playerClassId())
                || !progress.hasSkill(ShieldbearerPlayerClass.PALADIN)) return;
        Set<UUID> party = DungeonPartyManager.members(player);
        if (party.contains(target.getUUID())) return;
        double radius = progress.hasSkill(ShieldbearerPlayerClass.BETTER_HEAL_RADIUS)
                ? RpgBalanceConfig.PALADIN_UPGRADED_HEAL_RADIUS.get() : RpgBalanceConfig.PALADIN_HEAL_RADIUS.get();
        float healing = (progress.hasSkill(ShieldbearerPlayerClass.BETTER_HEAL)
                ? RpgBalanceConfig.PALADIN_UPGRADED_HEAL_AMOUNT.get()
                : RpgBalanceConfig.PALADIN_HEAL_AMOUNT.get()).floatValue();
        if (healing <= 0.0F) return;
        for (UUID memberId : party) {
            ServerPlayer member = player.getServer().getPlayerList().getPlayer(memberId);
            if (member == null || member.level != player.level || !member.isAlive()
                    || member.distanceToSqr(player) > radius * radius) continue;
            float before = member.getHealth();
            member.heal(healing);
            if (member.getHealth() > before) player.getLevel().sendParticles(ParticleTypes.HEART,
                    member.getX(), member.getY() + 1.0D, member.getZ(), 1, 0.25D, 0.25D, 0.25D, 0.0D);
        }
    }

    public static void reset(ServerPlayer player) {
        State state = STATES.remove(player.getUUID());
        if (state != null && state.shieldbashActive && player.isUsingItem()) player.stopUsingItem();
    }

    public static boolean isShieldbashing(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        return state != null && state.shieldbashActive && state.shieldbashUntil > player.level.getGameTime();
    }

    private static void startShieldbash(ServerPlayer player, PlayerProgress progress) {
        State state = state(player);
        long now = player.level.getGameTime();
        if (state.cooldownUntil > now || state.shieldbashActive) {
            player.displayClientMessage(Component.literal("Shieldbash is still recovering."), true);
            return;
        }
        InteractionHand shieldHand = shieldHand(player);
        if (shieldHand == null) {
            player.displayClientMessage(Component.literal("Shieldbash requires a shield in either hand."), true);
            return;
        }
        Vec3 direction = player.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize();
        if (direction.lengthSqr() < 0.01D) {
            player.displayClientMessage(Component.literal("Shieldbash needs a horizontal direction."), true);
            return;
        }
        int duration = Math.max(1, RpgBalanceConfig.ticks(RpgBalanceConfig.SHIELDBASH_DURATION_SECONDS));
        double distance = progress.hasSkill(ShieldbearerPlayerClass.SHIELDBASH_DISTANCE)
                ? RpgBalanceConfig.SHIELDBASH_UPGRADED_DISTANCE.get() : RpgBalanceConfig.SHIELDBASH_DISTANCE.get();
        state.direction = direction;
        state.speed = distance / duration;
        state.shieldbashUntil = now + duration;
        state.shieldbashDuration = duration;
        state.shieldbashActive = true;
        state.shieldHand = shieldHand;
        state.hitTargets.clear();
        state.successMessageShown = false;
        player.startUsingItem(shieldHand);
        player.getLevel().playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK,
                SoundSource.PLAYERS, 1.0F, 0.8F);
        player.displayClientMessage(Component.literal("Shieldbash started."), true);
    }

    private static void hitShieldbashTargets(ServerPlayer player, State state) {
        PlayerProgress progress = progress(player);
        Set<UUID> party = DungeonPartyManager.members(player);
        float damage = (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE)
                * (progress.hasSkill(ShieldbearerPlayerClass.SHIELDBASH_DAMAGE)
                ? RpgBalanceConfig.SHIELDBASH_UPGRADED_DAMAGE_PERCENT.get()
                : RpgBalanceConfig.SHIELDBASH_DAMAGE_PERCENT.get()) / 100.0D);
        int stunTicks = RpgBalanceConfig.ticks(progress.hasSkill(ShieldbearerPlayerClass.SHIELDBASH_STUN)
                ? RpgBalanceConfig.SHIELDBASH_UPGRADED_STUN_SECONDS : RpgBalanceConfig.SHIELDBASH_STUN_SECONDS);
        double impactArea = progress.hasSkill(ShieldbearerPlayerClass.SHIELDBASH_AREA) ? 1.0D : 0.65D;
        for (LivingEntity target : player.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(impactArea), target -> target != player && target.isAlive()
                        && !party.contains(target.getUUID()) && !state.hitTargets.contains(target.getUUID()))) {
            state.hitTargets.add(target.getUUID());
            target.hurt(DamageSource.playerAttack(player), damage);
            TankCombat.applyStun(target, player.getUUID(), stunTicks);
            Vec3 knockback = state.direction.scale(0.7D);
            target.push(knockback.x, 0.15D, knockback.z);
            if (!state.successMessageShown) {
                player.displayClientMessage(Component.literal("Shieldbash successful. Enemy stunned."), true);
                state.successMessageShown = true;
            }
        }
    }

    private static void finishShieldbash(ServerPlayer player, State state) {
        if (!state.shieldbashActive) return;
        state.shieldbashActive = false;
        if (player.isUsingItem() && player.getUsedItemHand() == state.shieldHand) player.stopUsingItem();
        state.cooldownDuration = RpgBalanceConfig.ticks(RpgBalanceConfig.SHIELDBASH_COOLDOWN_SECONDS);
        state.cooldownUntil = player.level.getGameTime() + state.cooldownDuration;
        if (state.hitTargets.isEmpty()) {
            player.displayClientMessage(Component.literal("Shieldbash missed."), true);
        }
    }

    private static InteractionHand shieldHand(ServerPlayer player) {
        if (player.getMainHandItem().getItem() instanceof ShieldItem) return InteractionHand.MAIN_HAND;
        if (player.getOffhandItem().getItem() instanceof ShieldItem) return InteractionHand.OFF_HAND;
        return null;
    }

    private static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.getUUID(), ignored -> new State());
    }

    private static PlayerProgress progress(ServerPlayer player) {
        return PlayerProgressSavedData.get(player.getServer()).get(player.getUUID());
    }

    private static final class State {
        boolean shieldbashActive;
        long shieldbashUntil;
        int shieldbashDuration;
        long cooldownUntil;
        int cooldownDuration;
        Vec3 direction = Vec3.ZERO;
        double speed;
        InteractionHand shieldHand;
        boolean successMessageShown;
        final Set<UUID> hitTargets = new HashSet<>();
    }
}
