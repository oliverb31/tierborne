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

public final class IceProjectile extends Projectile implements ItemSupplier {
    private float damage;
    private boolean hailpiercer;
    private boolean cryoPrison;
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
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount > 100) {
            discard();
            return;
        }
        Vec3 start = position();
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
        if (cryoPrison && !(entity instanceof LivingEntity)) return false;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        if (getOwner() instanceof ServerPlayer caster && entity instanceof Player player
                && DungeonPartyManager.members(caster).contains(player.getUUID())) return false;
        return entity != getOwner() && super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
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
                target.hurt(DamageSource.indirectMagic(this, owner), damage);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
            } else if (getOwner() instanceof ServerPlayer caster) {
                float adjustedDamage = ElementalCombat.modifyDamage(target, Element.ICE, damage)
                        * (float) caster.getAttributeValue(ModAttributes.MAGIC_DAMAGE.get());
                target.hurt(DamageSource.indirectMagic(this, caster), adjustedDamage);
            }
        }
        impact();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (result.getType() != HitResult.Type.ENTITY) {
            if (hailpiercer) hailpiercerImpact(result.getLocation(), -0.45D);
            else if (cryoPrison) cryoPrisonMiss();
            else impact();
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

    private void impact() {
        if (level instanceof ServerLevel server) {
            MageVfxEntity.spawn(server, position(), MageVfxEntity.GLACIAL_SPIKE,
                    24, getYRot(), getXRot());
            server.playSound(null, blockPosition(), ModSounds.MAGE_GLACIAL_SPIKES.get(),
                    getOwner() instanceof ServerPlayer ? SoundSource.PLAYERS : SoundSource.HOSTILE,
                    0.9F, 0.9F);
            server.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(),
                    18, 0.3D, 0.3D, 0.3D, 0.04D);
        }
        discard();
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(Items.SNOWBALL);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        damage = tag.getFloat("Damage");
        hailpiercer = tag.getBoolean("Hailpiercer");
        cryoPrison = tag.getBoolean("CryoPrison");
        maximumTravelDistance = tag.getDouble("MaximumTravelDistance");
        launchPosition = new Vec3(tag.getDouble("LaunchX"), tag.getDouble("LaunchY"),
                tag.getDouble("LaunchZ"));
        launchDirection = new Vec3(tag.getDouble("DirectionX"), tag.getDouble("DirectionY"),
                tag.getDouble("DirectionZ"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Damage", damage);
        tag.putBoolean("Hailpiercer", hailpiercer);
        tag.putBoolean("CryoPrison", cryoPrison);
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
