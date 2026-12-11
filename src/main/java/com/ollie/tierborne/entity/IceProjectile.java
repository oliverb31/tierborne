package com.ollie.tierborne.entity;

import com.ollie.tierborne.combat.Element;
import com.ollie.tierborne.combat.ElementalCombat;
import com.ollie.tierborne.combat.MageCombat;
import com.ollie.tierborne.dungeon.DungeonPartyManager;
import com.ollie.tierborne.registry.ModAttributes;
import com.ollie.tierborne.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.UUID;

public final class IceProjectile extends Projectile implements ItemSupplier {
    private static final EntityDataAccessor<Boolean> SINGLE_SPIKE_VISUAL =
            SynchedEntityData.defineId(IceProjectile.class, EntityDataSerializers.BOOLEAN);
    private static final int FROZEN_BLAZE_SHARD_COUNT = 8;
    private static final double RADIAL_SHARD_SPEED = 0.9D;
    private static final float RADIAL_SHARD_DAMAGE_MULTIPLIER = 0.5F;
    private float damage;
    private boolean hailpiercer;
    private boolean cryoPrison;
    private boolean arcaneStrike;
    private boolean radialShard;
    private boolean releasesRadialShards;
    private UUID excludedEntityUuid;
    private double maximumTravelDistance;
    private Vec3 launchPosition = Vec3.ZERO;
    private Vec3 launchDirection = Vec3.ZERO;

    public IceProjectile(EntityType<? extends IceProjectile> type, Level level) {
        super(type, level);
    }

    public IceProjectile(IceMob owner, LivingEntity target, float damage) {
        this(ModEntities.ICE_PROJECTILE.get(), owner.level);
        setOwner(owner);
        this.damage = damage;
        releasesRadialShards = owner.kind() == IceMob.Kind.FROZEN_BLAZE;
        entityData.set(SINGLE_SPIKE_VISUAL, owner.kind() == IceMob.Kind.ICE_WITCH
                || owner.kind() == IceMob.Kind.ICEOLOGER
                || owner.kind() == IceMob.Kind.FROZEN_BLAZE);
        Vec3 start = owner.position().add(0.0D, owner.getBbHeight() * 0.7D, 0.0D);
        Vec3 aim = target.getBoundingBox().getCenter().subtract(start).normalize();
        setPos(start.x, start.y, start.z);
        setDeltaMovement(aim.scale(0.9D));
    }

    public IceProjectile(ServerPlayer owner, Vec3 origin, Vec3 direction, float damage) {
        this(ModEntities.ICE_PROJECTILE.get(), owner.level);
        setOwner(owner);
        this.damage = damage;
        setPos(origin.x, origin.y, origin.z);
        setDeltaMovement(direction.normalize().scale(0.9D));
    }

    private IceProjectile(IceMob owner, Vec3 origin, Vec3 direction, float damage,
                          boolean radialShard, Entity excludedEntity) {
        this(ModEntities.ICE_PROJECTILE.get(), owner.level);
        setOwner(owner);
        this.damage = damage;
        this.radialShard = radialShard;
        entityData.set(SINGLE_SPIKE_VISUAL, true);
        excludedEntityUuid = excludedEntity == null ? null : excludedEntity.getUUID();
        setPos(origin.x, origin.y, origin.z);
        setDeltaMovement(direction.normalize().scale(RADIAL_SHARD_SPEED));
    }

    public static IceProjectile arcaneStrike(ServerPlayer owner, Vec3 origin, Vec3 direction,
                                             float damage, double maximumTravelDistance) {
        IceProjectile projectile = new IceProjectile(owner, origin, direction, damage);
        projectile.arcaneStrike = true;
        projectile.entityData.set(SINGLE_SPIKE_VISUAL, true);
        projectile.maximumTravelDistance = Math.max(1.0D, maximumTravelDistance);
        projectile.launchPosition = origin;
        projectile.launchDirection = direction.normalize();
        return projectile;
    }

    public static IceProjectile hailpiercer(ServerPlayer owner, Vec3 origin, Vec3 direction,
                                            double maximumTravelDistance) {
        IceProjectile projectile = new IceProjectile(owner, origin, direction, 0.0F);
        projectile.hailpiercer = true;
        projectile.maximumTravelDistance = Math.max(1.0D, maximumTravelDistance);
        projectile.launchPosition = origin;
        projectile.launchDirection = direction.normalize();
        return projectile;
    }

    public static IceProjectile cryoPrison(ServerPlayer owner, Vec3 origin, Vec3 direction,
                                           double maximumTravelDistance) {
        IceProjectile projectile = new IceProjectile(owner, origin, direction, 0.0F);
        projectile.cryoPrison = true;
        projectile.maximumTravelDistance = Math.max(1.0D, maximumTravelDistance);
        projectile.launchPosition = origin;
        projectile.launchDirection = direction.normalize();
        return projectile;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(SINGLE_SPIKE_VISUAL, false);
    }

    public boolean usesSingleSpikeVisual() {
        return entityData.get(SINGLE_SPIKE_VISUAL)
                || getOwner() instanceof IceMob owner
                && (owner.kind() == IceMob.Kind.ICE_WITCH || owner.kind() == IceMob.Kind.ICEOLOGER);
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount > 100) {
            discard();
            return;
        }
        Vec3 start = position();
        if (!level.isClientSide && arcaneStrike) {
            double remaining = maximumTravelDistance - launchPosition.distanceTo(start);
            if (remaining <= 0.0001D) {
                discard();
                return;
            }
            if (getDeltaMovement().length() > remaining) {
                setDeltaMovement(launchDirection.scale(remaining));
            }
        }
        Vec3 end = start.add(getDeltaMovement());
        HitResult hit = ProjectileUtil.getHitResult(this, this::canHitEntity);
        EntityHitResult standardPlayerHit = CombatHitboxes.firstStandardPlayerHit(this, start, end);
        if (standardPlayerHit != null && canHitEntity(standardPlayerHit.getEntity())
                && (hit.getType() == HitResult.Type.MISS
                || start.distanceToSqr(standardPlayerHit.getLocation()) < start.distanceToSqr(hit.getLocation()))) {
            hit = standardPlayerHit;
        }
        if (hit.getType() != HitResult.Type.MISS) onHit(hit);
        if (isRemoved()) return;
        Vec3 movement = getDeltaMovement();
        if (!level.isClientSide && (hailpiercer || cryoPrison)
                && launchPosition.distanceTo(position().add(movement)) >= maximumTravelDistance) {
            Vec3 rangedImpact = launchPosition.add(launchDirection.scale(maximumTravelDistance));
            setPos(rangedImpact.x, rangedImpact.y, rangedImpact.z);
            if (hailpiercer) hailpiercerImpact(rangedImpact, 0.0D);
            else cryoPrisonMiss();
            return;
        }
        setPos(getX() + movement.x, getY() + movement.y, getZ() + movement.z);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(),
                    2, 0.05D, 0.05D, 0.05D, 0.0D);
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (arcaneStrike && entity instanceof Player) return false;
        if (cryoPrison && !(entity instanceof LivingEntity)) return false;
        if (radialShard && !(entity instanceof Player)) return false;
        if (excludedEntityUuid != null && excludedEntityUuid.equals(entity.getUUID())) return false;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        if (getOwner() instanceof ServerPlayer caster && entity instanceof Player player
                && DungeonPartyManager.members(caster).contains(player.getUUID())) return false;
        return entity != getOwner() && super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (arcaneStrike) {
            if (level instanceof ServerLevel && result.getEntity() instanceof LivingEntity target
                    && getOwner() instanceof ServerPlayer caster) {
                MageCombat.iceArcaneStrikeImpact(caster, target, damage);
            }
            impact(result.getEntity());
            return;
        }
        if (hailpiercer) {
            hailpiercerImpact(result.getLocation(), 0.55D);
            return;
        }
        if (cryoPrison) {
            if (result.getEntity() instanceof LivingEntity target
                    && getOwner() instanceof ServerPlayer caster) {
                MageCombat.cryoPrisonImpact(caster, target);
            }
            discard();
            return;
        }
        if (result.getEntity() instanceof LivingEntity target) {
            if (getOwner() instanceof IceMob owner) {
                boolean hit = (!radialShard || target instanceof Player)
                        && target.hurt(DamageSource.indirectMagic(this, owner), damage);
                if (hit && !radialShard && owner.kind() == IceMob.Kind.ICE_WITCH
                        && target instanceof Player player) {
                    IceMob.rootPlayer(player);
                } else if (hit && !radialShard && owner.kind() != IceMob.Kind.ICEOLOGER) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
                }
            } else if (getOwner() instanceof ServerPlayer caster) {
                float adjustedDamage = ElementalCombat.modifyDamage(target, Element.ICE, damage)
                        * (float) caster.getAttributeValue(ModAttributes.MAGIC_DAMAGE.get());
                target.hurt(DamageSource.indirectMagic(this, caster), adjustedDamage);
            }
        }
        impact(result.getEntity());
    }

    @Override
    protected void onHit(HitResult result) {
        if (releasesRadialShards) {
            Vec3 contact = result.getLocation();
            setPos(contact.x, contact.y, contact.z);
        }
        super.onHit(result);
        if (result.getType() != HitResult.Type.ENTITY) {
            if (hailpiercer) hailpiercerImpact(result.getLocation(), -0.45D);
            else if (cryoPrison) cryoPrisonMiss();
            else impact(null);
        }
    }

    private void hailpiercerImpact(Vec3 impactPosition, double anchorOffset) {
        if (level instanceof ServerLevel && getOwner() instanceof ServerPlayer caster) {
            MageCombat.hailpiercerImpact(caster, impactPosition, launchDirection, anchorOffset);
        }
        discard();
    }

    private void cryoPrisonMiss() {
        if (level instanceof ServerLevel server && getOwner() instanceof ServerPlayer caster) {
            MageVfxEntity.spawn(server, position(), MageVfxEntity.GLACIAL_SPIKE,
                    14, getYRot(), getXRot());
            server.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(),
                    12, 0.2D, 0.2D, 0.2D, 0.02D);
            caster.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Cryo Prison hit no valid target."), true);
        }
        discard();
    }

    private void impact(Entity excludedEntity) {
        if (level instanceof ServerLevel server) {
            if (releasesRadialShards && getOwner() instanceof IceMob owner
                    && owner.kind() == IceMob.Kind.FROZEN_BLAZE) {
                releaseRadialShards(server, owner, excludedEntity);
            }
            if (!arcaneStrike && (!(getOwner() instanceof IceMob owner)
                    || (owner.kind() != IceMob.Kind.FROZEN_BLAZE
                    && owner.kind() != IceMob.Kind.ICE_WITCH
                    && owner.kind() != IceMob.Kind.ICEOLOGER))) {
                MageVfxEntity.spawn(server, position(), MageVfxEntity.GLACIAL_SPIKE,
                        24, getYRot(), getXRot());
            }
            server.playSound(null, blockPosition(), ModSounds.MAGE_GLACIAL_SPIKES.get(),
                    getOwner() instanceof ServerPlayer ? SoundSource.PLAYERS : SoundSource.HOSTILE,
                    0.9F, 0.9F);
            server.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(),
                    18, 0.3D, 0.3D, 0.3D, 0.04D);
        }
        discard();
    }

    private void releaseRadialShards(ServerLevel server, IceMob owner, Entity excludedEntity) {
        Vec3 center = position();
        double clearance = 1.2D;
        if (excludedEntity instanceof LivingEntity target) {
            center = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
            clearance = Math.max(clearance, target.getBbWidth() * 0.65D + 0.4D);
        }
        int shardCount = FROZEN_BLAZE_SHARD_COUNT;
        float shardDamage = damage * RADIAL_SHARD_DAMAGE_MULTIPLIER;
        for (int index = 0; index < shardCount; index++) {
            double angle = index * Math.PI * 2.0D / shardCount;
            Vec3 direction = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
            Vec3 origin = center.add(direction.scale(clearance));
            server.addFreshEntity(new IceProjectile(owner, origin, direction, shardDamage, true,
                    excludedEntity));
        }
        server.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y, center.z,
                30, 0.5D, 0.15D, 0.5D, 0.08D);
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(Items.SNOWBALL);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(SINGLE_SPIKE_VISUAL, tag.getBoolean("SingleSpikeVisual"));
        damage = tag.getFloat("Damage");
        hailpiercer = tag.getBoolean("Hailpiercer");
        cryoPrison = tag.getBoolean("CryoPrison");
        arcaneStrike = tag.getBoolean("ArcaneStrike");
        radialShard = tag.getBoolean("RadialShard") || tag.getBoolean("FrozenBlazeShard");
        releasesRadialShards = tag.getBoolean("ReleasesRadialShards")
                || tag.getBoolean("ReleasesFrozenBlazeShards");
        excludedEntityUuid = tag.hasUUID("ExcludedEntity") ? tag.getUUID("ExcludedEntity") : null;
        maximumTravelDistance = tag.getDouble("MaximumTravelDistance");
        launchPosition = new Vec3(tag.getDouble("LaunchX"), tag.getDouble("LaunchY"),
                tag.getDouble("LaunchZ"));
        launchDirection = new Vec3(tag.getDouble("DirectionX"), tag.getDouble("DirectionY"),
                tag.getDouble("DirectionZ"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("SingleSpikeVisual", usesSingleSpikeVisual());
        tag.putFloat("Damage", damage);
        tag.putBoolean("Hailpiercer", hailpiercer);
        tag.putBoolean("CryoPrison", cryoPrison);
        tag.putBoolean("ArcaneStrike", arcaneStrike);
        tag.putBoolean("RadialShard", radialShard);
        tag.putBoolean("ReleasesRadialShards", releasesRadialShards);
        if (excludedEntityUuid != null) tag.putUUID("ExcludedEntity", excludedEntityUuid);
        tag.putDouble("MaximumTravelDistance", maximumTravelDistance);
        tag.putDouble("LaunchX", launchPosition.x);
        tag.putDouble("LaunchY", launchPosition.y);
        tag.putDouble("LaunchZ", launchPosition.z);
        tag.putDouble("DirectionX", launchDirection.x);
        tag.putDouble("DirectionY", launchDirection.y);
        tag.putDouble("DirectionZ", launchDirection.z);
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
