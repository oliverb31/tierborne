package com.ollie.tierborne.combat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Keeps ongoing Fire Mage burn ticks from replacing a mob's deliberate combat target. */
public final class FireAggroGuard {
    private static final Map<UUID, BurnOwner> BURNS = new HashMap<>();
    private static final Map<Mob, TargetSnapshot> PENDING_RESTORES = new HashMap<>();

    private FireAggroGuard() {
    }

    public static void trackBurn(ServerPlayer caster, LivingEntity target, int burnTicks) {
        BURNS.put(target.getUUID(), new BurnOwner(caster.getUUID(),
                target.level.getGameTime() + Math.max(1, burnTicks) + 20L));
    }

    public static void beforeFireDamage(Mob mob, DamageSource source) {
        if (!source.isFire()) return;
        BurnOwner burn = BURNS.get(mob.getUUID());
        if (burn == null) return;
        if (burn.expiresAt <= mob.level.getGameTime()) {
            BURNS.remove(mob.getUUID());
            return;
        }
        PENDING_RESTORES.put(mob, new TargetSnapshot(burn.caster,
                mob.getTarget(), mob.getLastHurtByMob()));
    }

    public static void flush() {
        PENDING_RESTORES.forEach((mob, snapshot) -> {
            if (!mob.isAlive()) return;
            LivingEntity current = mob.getTarget();
            if (current != null && current.getUUID().equals(snapshot.caster)
                    && (snapshot.target == null || snapshot.target != current)) {
                mob.setTarget(snapshot.target != null && snapshot.target.isAlive() ? snapshot.target : null);
                mob.setLastHurtByMob(snapshot.lastHurtBy != null && snapshot.lastHurtBy.isAlive()
                        ? snapshot.lastHurtBy : null);
            }
        });
        PENDING_RESTORES.clear();
    }

    public static void clear(LivingEntity entity) {
        BURNS.remove(entity.getUUID());
        if (entity instanceof Mob mob) PENDING_RESTORES.remove(mob);
    }

    private record BurnOwner(UUID caster, long expiresAt) {
    }

    private record TargetSnapshot(UUID caster, LivingEntity target, LivingEntity lastHurtBy) {
    }
}
