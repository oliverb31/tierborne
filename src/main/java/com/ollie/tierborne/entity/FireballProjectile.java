package com.ollie.tierborne.entity;

import com.ollie.tierborne.combat.Element;
import com.ollie.tierborne.combat.ElementalCombat;
import com.ollie.tierborne.config.RpgBalanceConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import com.ollie.tierborne.registry.ModAttributes;
import com.ollie.tierborne.registry.ModSounds;

public final class FireballProjectile extends Projectile implements ItemSupplier {
    private static final EntityDataAccessor<Integer> VFX_STYLE =
            SynchedEntityData.defineId(FireballProjectile.class, EntityDataSerializers.INT);
    private float damage;
    private float enchantmentScale;
    private float charge = 1.0F;
    private float travelSpeed = 1.15F;
    private double explosionRadius;

    public FireballProjectile(EntityType<? extends FireballProjectile> type, Level level) { super(type, level); }

    public FireballProjectile(ServerPlayer owner, float damage, float enchantmentScale,
                              float charge, float travelSpeed) {
        this(owner, damage, enchantmentScale, charge, travelSpeed, 0);
    }

    public FireballProjectile(ServerPlayer owner, float damage, float enchantmentScale,
                              float charge, float travelSpeed, int vfxStyle) {
        this(owner, damage, enchantmentScale, charge, travelSpeed, vfxStyle, 0.0D);
    }

    public FireballProjectile(ServerPlayer owner, float damage, float enchantmentScale,
                              float charge, float travelSpeed, int vfxStyle, double explosionRadius) {
        this(ModEntities.FIREBALL.get(), owner.level);
        setOwner(owner);
        this.damage = damage;
        this.enchantmentScale = enchantmentScale;
        this.charge = charge;
        this.travelSpeed = travelSpeed;
        this.explosionRadius = Math.max(0.0D, explosionRadius);
        this.entityData.set(VFX_STYLE, Math.floorMod(vfxStyle, 4));
        Vec3 look = owner.getLookAngle();
        Vec3 spawnPosition = owner.getEyePosition().add(look.scale(0.45D)).add(0.0D, -0.15D, 0.0D);
        setPos(spawnPosition.x, spawnPosition.y, spawnPosition.z);
        setDeltaMovement(look.scale(travelSpeed));
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount > 300) { discard(); return; }
        HitResult hit = ProjectileUtil.getHitResult(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) onHit(hit);
        if (isRemoved()) return;
        Vec3 movement = getDeltaMovement();
        setPos(getX() + movement.x, getY() + movement.y, getZ() + movement.z);
        ProjectileUtil.rotateTowardsMovement(this, 0.2F);
        spawnFlightParticles();
    }

    private void spawnFlightParticles() {
        if (!(level instanceof ServerLevel server)) return;
        double visualCharge = Math.max(0.0D, Math.min(1.0D, charge));
        int coreCount = lerpCount(RpgBalanceConfig.FIREBALL_MIN_CORE_PARTICLES.get(),
                RpgBalanceConfig.FIREBALL_MAX_CORE_PARTICLES.get(), visualCharge);
        int trailCount = lerpCount(RpgBalanceConfig.FIREBALL_MIN_TRAIL_PARTICLES.get(),
                RpgBalanceConfig.FIREBALL_MAX_TRAIL_PARTICLES.get(), visualCharge);
        double radius = lerp(RpgBalanceConfig.FIREBALL_MIN_PARTICLE_RADIUS.get(),
                RpgBalanceConfig.FIREBALL_MAX_PARTICLE_RADIUS.get(), visualCharge);
        server.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), coreCount,
                radius, radius, radius, 0.01D);
        if (tickCount % 2 == 0 && trailCount > 0) {
            server.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), trailCount,
                    radius * 0.65D, radius * 0.65D, radius * 0.65D, 0.005D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
        if (explosionRadius <= 0.0D && result.getEntity() instanceof LivingEntity target
                && getOwner() instanceof ServerPlayer owner) {
            damageTarget(owner, target, getDeltaMovement().normalize());
        }
        impact();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (entity == getOwner()) return false;
        if (entity instanceof FireballProjectile other && other.getOwner() == getOwner()) return false;
        return super.canHitEntity(entity);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (result.getType() != HitResult.Type.ENTITY) {
            setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
            impact();
        }
    }

    private void impact() {
        if (level instanceof ServerLevel server) {
            if (explosionRadius > 0.0D && getOwner() instanceof ServerPlayer owner) {
                server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(explosionRadius),
                                target -> target.isAlive() && target != owner && !(target instanceof Player)
                                        && target.position().distanceToSqr(position())
                                        <= explosionRadius * explosionRadius)
                        .forEach(target -> damageTarget(owner, target,
                                target.position().subtract(position()).normalize()));
            }
            MageVfxEntity.spawn(server, position(), MageVfxEntity.FIRE_EXPLOSION,
                    8, getYRot(), 0.0F);
            server.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 10,
                    0.25D, 0.25D, 0.25D, 0.035D);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 3,
                    0.18D, 0.18D, 0.18D, 0.01D);
            server.playSound(null, blockPosition(), ModSounds.MAGE_FIRE_EXPLODE.get(),
                    SoundSource.PLAYERS, 1.0F, 0.9F);
        }
        discard();
    }

    private void damageTarget(ServerPlayer owner, LivingEntity target, Vec3 knockbackDirection) {
        float enchantmentDamage = net.minecraft.world.item.enchantment.EnchantmentHelper
                .getDamageBonus(owner.getMainHandItem(), target.getMobType()) * enchantmentScale;
        float amount = ElementalCombat.modifyDamage(target, Element.FIRE, damage + enchantmentDamage);
        amount *= (float) owner.getAttributeValue(ModAttributes.MAGIC_DAMAGE.get());
        if (!target.hurt(DamageSource.indirectMagic(this, owner), amount)) return;
        ElementalCombat.applyFire(owner, target, RpgBalanceConfig.FIREBALL_IGNITION_SECONDS.get());
        Vec3 horizontal = new Vec3(knockbackDirection.x, 0.0D, knockbackDirection.z).normalize();
        target.push(horizontal.x * RpgBalanceConfig.FIREBALL_KNOCKBACK.get(), 0.2D,
                horizontal.z * RpgBalanceConfig.FIREBALL_KNOCKBACK.get());
    }
    @Override public ItemStack getItem() { return new ItemStack(Items.FIRE_CHARGE); }

    public int getVfxStyle() { return entityData.get(VFX_STYLE); }

    private static int lerpCount(int minimum, int maximum, double amount) { return (int) Math.round(lerp(minimum, maximum, amount)); }
    private static double lerp(double minimum, double maximum, double amount) { return minimum + (maximum - minimum) * amount; }

    @Override protected void defineSynchedData() { entityData.define(VFX_STYLE, 0); }
    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        damage=tag.getFloat("Damage");
        enchantmentScale=tag.getFloat("EnchantmentScale");
        charge=tag.getFloat("Charge");
        travelSpeed=tag.getFloat("TravelSpeed");
        explosionRadius=tag.getDouble("ExplosionRadius");
        entityData.set(VFX_STYLE,tag.getInt("VfxStyle"));
    }
    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Damage",damage);
        tag.putFloat("EnchantmentScale",enchantmentScale);
        tag.putFloat("Charge",charge);
        tag.putFloat("TravelSpeed",travelSpeed);
        tag.putDouble("ExplosionRadius",explosionRadius);
        tag.putInt("VfxStyle",getVfxStyle());
    }
    @Override public Packet<?> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
