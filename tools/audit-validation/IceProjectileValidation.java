package com.ollie.tierborne.dungeon;

import com.mojang.authlib.GameProfile;
import com.ollie.tierborne.entity.IceMob;
import com.ollie.tierborne.entity.IceProjectile;
import com.ollie.tierborne.entity.MageVfxEntity;
import com.ollie.tierborne.entity.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Exercises impact spawning without changing mob AI or loading a gameplay world. */
public final class IceProjectileValidation {
    public static void validate(ServerLevel level) throws Exception {
        FakePlayer target = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "IceAudit"));
        target.setPos(0, 80, 8);
        for (EntityType<IceMob> type : List.of(ModEntities.ICE_WITCH.get(),
                ModEntities.ICEOLOGER.get(), ModEntities.FROZEN_BLAZE.get(),
                ModEntities.SNOWBALL_SPIRIT.get())) {
            IceMob owner = type.create(level);
            owner.setPos(0, 80, 0);
            boolean blaze = owner.kind() == IceMob.Kind.FROZEN_BLAZE;
            boolean spirit = owner.kind() == IceMob.Kind.SNOWBALL_SPIRIT;
            for (boolean entityImpact : List.of(false, true)) {
                IceProjectile projectile = new IceProjectile(owner, target, 4.0F);
                require(projectile.usesSingleSpikeVisual() == !spirit,
                        owner.kind() + " projectile visual selection");
                CompoundTag saved = new CompoundTag();
                projectile.saveWithoutId(saved);
                require(saved.getBoolean("SingleSpikeVisual") == !spirit,
                        owner.kind() + " saved projectile visual selection");
                IceProjectile restored = new IceProjectile(ModEntities.ICE_PROJECTILE.get(), level);
                restored.load(saved);
                require(restored.usesSingleSpikeVisual() == !spirit,
                        owner.kind() + " restored projectile visual selection");
                require(saved.getBoolean("ReleasesRadialShards") == blaze,
                        owner.kind() + " initial shard flag");
                checkImpact(level, projectile, entityImpact ? target : null,
                        blaze ? 8 : 0, spirit ? 1 : 0);
            }
            if (owner.kind() == IceMob.Kind.ICEOLOGER) {
                IceProjectile legacy = new IceProjectile(owner, target, 4.0F);
                CompoundTag saved = new CompoundTag();
                legacy.saveWithoutId(saved);
                saved.putBoolean("ReleasesRadialShards", true);
                legacy.load(saved);
                checkImpact(level, legacy, target, 0, 0);
            }
        }
        IceProjectile playerShot = new IceProjectile(target, new Vec3(0, 80, 0), new Vec3(0, 0, 1), 4);
        require(!playerShot.usesSingleSpikeVisual(), "player projectile visual changed");
        checkImpact(level, playerShot, null, 0, 1);
        for (boolean entityImpact : List.of(false, true)) {
            IceProjectile strike = IceProjectile.arcaneStrike(target, new Vec3(0, 80, 0),
                    new Vec3(0, 0, 1), 4, 20);
            require(strike.usesSingleSpikeVisual(), "Arcane Strike must be one spike");
            CompoundTag saved = new CompoundTag();
            strike.saveWithoutId(saved);
            IceProjectile restored = new IceProjectile(ModEntities.ICE_PROJECTILE.get(), level);
            restored.load(saved);
            require(restored.usesSingleSpikeVisual() && saved.getBoolean("ArcaneStrike"),
                    "Arcane Strike persistence");
            checkImpact(level, strike, entityImpact ? target : null, 0, 0);
        }
    }

    private static void checkImpact(ServerLevel level, IceProjectile projectile, Entity target,
                                    int expectedShards, int expectedVisuals) throws Exception {
        List<Entity> before = new ArrayList<>();
        level.getAllEntities().forEach(before::add);
        var impact = IceProjectile.class.getDeclaredMethod("impact", Entity.class);
        impact.setAccessible(true);
        impact.invoke(projectile, target);
        List<Entity> spawned = new ArrayList<>();
        level.getAllEntities().forEach(entity -> {
            if (!before.contains(entity)) spawned.add(entity);
        });
        try {
            require(projectile.isRemoved(), "initial projectile survives impact");
            require(spawned.stream().filter(IceProjectile.class::isInstance).count() == expectedShards,
                    "unexpected impact projectile count: " + projectile.getOwner());
            require(spawned.stream().filter(MageVfxEntity.class::isInstance).count() == expectedVisuals,
                    "unexpected impact model count: " + projectile.getOwner());
            List<IceProjectile> shards = spawned.stream().filter(IceProjectile.class::isInstance)
                    .map(IceProjectile.class::cast).toList();
            for (int index = 0; index < shards.size(); index++) {
                IceProjectile shard = shards.get(index);
                require(shard.usesSingleSpikeVisual(), "burst shard must be one spike");
                Vec3 direction = shard.getDeltaMovement().normalize();
                require(Math.abs(direction.y) < 0.0001D, "burst must be horizontal");
                for (int other = index + 1; other < shards.size(); other++) {
                    double angle = Math.acos(Math.max(-1, Math.min(1,
                            direction.dot(shards.get(other).getDeltaMovement().normalize()))));
                    double steps = angle / (Math.PI / 4);
                    require(steps > 0.9D && Math.abs(steps - Math.rint(steps)) < 0.0001D,
                            "burst spacing must be 45 degrees");
                }
                FakePlayer victim = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "ShardAudit")) {
                    @Override
                    public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source) {
                        return false;
                    }
                };
                var spawnProtection = net.minecraft.server.level.ServerPlayer.class
                        .getDeclaredField("spawnInvulnerableTime");
                spawnProtection.setAccessible(true);
                spawnProtection.setInt(victim, 0);
                float health = victim.getHealth();
                var hit = IceProjectile.class.getDeclaredMethod("onHitEntity",
                        net.minecraft.world.phys.EntityHitResult.class);
                hit.setAccessible(true);
                hit.invoke(shard, new net.minecraft.world.phys.EntityHitResult(victim));
                require(victim.getHealth() == health - 2.0F, "burst shard damage");
                checkImpact(level, shard, null, 0, 0);
            }
        } finally {
            spawned.forEach(Entity::discard);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("Ice projectile regression: " + message);
    }
}
