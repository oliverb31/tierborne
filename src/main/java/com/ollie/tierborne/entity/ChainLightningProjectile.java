package com.ollie.tierborne.entity;

import com.ollie.tierborne.combat.MageCombat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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

public final class ChainLightningProjectile extends Projectile implements ItemSupplier {
    private double maximumTravelDistance;
    private double jumpRange;
    private int maximumTargets;
    private float damage;
    private Vec3 launchPosition = Vec3.ZERO;

    public ChainLightningProjectile(EntityType<? extends ChainLightningProjectile> type, Level level) {
        super(type, level);
    }

    public ChainLightningProjectile(ServerPlayer owner, double speed, double maximumTravelDistance,
                                    double jumpRange, int maximumTargets, float damage) {
        this(ModEntities.CHAIN_LIGHTNING_PROJECTILE.get(), owner.level);
        setOwner(owner);
        this.maximumTravelDistance = maximumTravelDistance;
        this.jumpRange = jumpRange;
        this.maximumTargets = maximumTargets;
        this.damage = damage;
        Vec3 direction = owner.getLookAngle().normalize();
        launchPosition = owner.getEyePosition().add(direction.scale(0.55D)).add(0.0D, -0.15D, 0.0D);
        setPos(launchPosition.x, launchPosition.y, launchPosition.z);
        setDeltaMovement(direction.scale(speed));
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && (tickCount > 200
                || launchPosition.distanceToSqr(position()) >= maximumTravelDistance * maximumTravelDistance)) {
            discard();
            return;
        }

        HitResult hit = ProjectileUtil.getHitResult(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) onHit(hit);
        if (isRemoved()) return;

        Vec3 movement = getDeltaMovement();
        setPos(getX() + movement.x, getY() + movement.y, getZ() + movement.z);
        ProjectileUtil.rotateTowardsMovement(this, 0.2F);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(),
                    4, 0.09D, 0.09D, 0.09D, 0.01D);
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(),
                    1, 0.03D, 0.03D, 0.03D, 0.0D);
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity instanceof LivingEntity living && living.isAlive()
                && !(entity instanceof Player) && entity != getOwner() && super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level.isClientSide && result.getEntity() instanceof LivingEntity target
                && getOwner() instanceof ServerPlayer owner) {
            MageCombat.chainLightningImpact(owner, target, maximumTargets, jumpRange, damage);
        }
        discard();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (result.getType() != HitResult.Type.ENTITY) discard();
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(Items.GLOWSTONE_DUST);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        maximumTravelDistance = tag.getDouble("MaximumTravelDistance");
        jumpRange = tag.getDouble("JumpRange");
        maximumTargets = tag.getInt("MaximumTargets");
        damage = tag.getFloat("Damage");
        launchPosition = new Vec3(tag.getDouble("LaunchX"), tag.getDouble("LaunchY"), tag.getDouble("LaunchZ"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("MaximumTravelDistance", maximumTravelDistance);
        tag.putDouble("JumpRange", jumpRange);
        tag.putInt("MaximumTargets", maximumTargets);
        tag.putFloat("Damage", damage);
        tag.putDouble("LaunchX", launchPosition.x);
        tag.putDouble("LaunchY", launchPosition.y);
        tag.putDouble("LaunchZ", launchPosition.z);
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
