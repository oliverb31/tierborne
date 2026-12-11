package com.ollie.tierborne.entity;

import com.ollie.tierborne.item.ModItems;
import com.ollie.tierborne.dungeon.DungeonManager;
import com.ollie.tierborne.dungeon.DungeonSavedData;
import com.ollie.tierborne.dungeon.OrcDungeonLoot;
import com.ollie.tierborne.config.RpgBalanceConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.BossEvent;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Forge-native runtime shared by the purchased orc models. Orcs are only spawned explicitly. */
public final class OrcMob extends Raider implements AnimatedBlockbenchMob {
    private static final String RAID_ELITE_TAG = "tierborne:raid_elite";
    private static final String ORC_BANNER_TAG = "tierborne:orc_war_banner";
    private static final String DUNGEON_AWAKENED_TAG = "tierborne:dungeon_awakened";
    private static final EntityDataAccessor<String> ATTACK_ANIMATION =
            SynchedEntityData.defineId(OrcMob.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> ANIMATION_START =
            SynchedEntityData.defineId(OrcMob.class, EntityDataSerializers.INT);

    private int attackCooldown;
    private int activeAttack;
    private LivingEntity attackTarget;
    private boolean initialStepStarted;
    private final ServerBossEvent dungeonBossBar = new ServerBossEvent(
            Component.translatable("entity.tierborne.orc_boss"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    private final Set<UUID> dungeonBossBarPlayers = new HashSet<>();

    public OrcMob(EntityType<? extends OrcMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = kind() == Kind.BOSS ? 25 : kind() == Kind.ELITE ? 12 : 7;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACK_ANIMATION, "");
        this.entityData.define(ANIMATION_START, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        WaterAvoidingRandomStrollGoal strollGoal = new WaterAvoidingRandomStrollGoal(this, 0.85D) {
            @Override
            public boolean canUse() {
                return OrcMob.this.getTarget() == null && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return OrcMob.this.getTarget() == null && super.canContinueToUse();
            }
        };
        if (kind() == Kind.WARRIOR || kind() == Kind.SPEARTHROWER || kind() == Kind.SHAMAN) {
            strollGoal.setInterval(1);
        }
        this.goalSelector.addGoal(6, strollGoal);
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide || !isAlive()) {
            return;
        }

        startMandatoryFirstStep();
        updateRaidTargeting();
        updateDungeonTargeting();
        updateDungeonBossBar();

        if (this.activeAttack > 0) {
            tickAttack(this.tickCount - getAnimationStartTick());
            return;
        }

        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }

        faceTarget(target);
        double distance = distanceTo(target);
        double attackRange = kind() == Kind.SPEARTHROWER ? RpgBalanceConfig.ORC_SPEARTHROWER_ATTACK_RANGE.get()
                : isRanged() ? 15.0D : kind() == Kind.BOSS ? 7.0D : 4.0D;
        boolean canSeeTarget = hasLineOfSight(target);
        if (distance <= attackRange && this.attackCooldown <= 0 && canSeeTarget) {
            beginAttack(chooseAttack(distance), target);
        } else if (!canSeeTarget || distance > (isRanged() ? 10.0D : 2.5D)) {
            getNavigation().moveTo(target, kind() == Kind.BOSS ? 1.05D : 1.1D);
        } else {
            getNavigation().stop();
        }
    }

    private void startMandatoryFirstStep() {
        if (initialStepStarted) return;
        if (getCurrentRaid() != null) {
            initialStepStarted = true;
            return;
        }
        if (tickCount < 2) return;
        initialStepStarted = true;
        LivingEntity target = getTarget();
        if (target != null && target.isAlive()) {
            getNavigation().moveTo(target, kind() == Kind.BOSS ? 1.05D : 0.9D);
            return;
        }
        double angle = Math.toRadians(getYRot()) + (random.nextDouble() - 0.5D) * 0.7D;
        double distance = 3.0D;
        push(-Math.sin(angle) * 0.08D, 0.02D, Math.cos(angle) * 0.08D);
        hasImpulse = true;
        getNavigation().moveTo(getX() - Math.sin(angle) * distance, getY(),
                getZ() + Math.cos(angle) * distance, 0.85D);
    }

    private void updateRaidTargeting() {
        if (getCurrentRaid() == null || !(this.level instanceof ServerLevel serverLevel)) return;
        LivingEntity current = getTarget();
        if (current instanceof Player player && validRaidTarget(player)) return;
        Player nearest = serverLevel.players().stream()
                .filter(this::validRaidTarget)
                .min(java.util.Comparator.comparingDouble(this::distanceToSqr))
                .orElse(null);
        if (nearest != null) setTarget(nearest);
    }

    private boolean validRaidTarget(Player player) {
        return player.isAlive() && !player.isCreative() && !player.isSpectator();
    }

    private void updateDungeonTargeting() {
        if (!(this.level instanceof ServerLevel serverLevel)
                || !DungeonManager.isActiveDungeonPosition(serverLevel, blockPosition())) return;

        LivingEntity current = getTarget();
        if (current != null && current.isAlive()) {
            if (hasLineOfSight(current)) getPersistentData().putBoolean(DUNGEON_AWAKENED_TAG, true);
            return;
        }

        boolean awakened = getPersistentData().getBoolean(DUNGEON_AWAKENED_TAG);
        double range = getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
        Player nearest = this.level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(range),
                        player -> player.isAlive() && !player.isCreative() && !player.isSpectator()
                                && (awakened || hasLineOfSight(player)))
                .stream()
                .min(java.util.Comparator.comparingDouble(this::distanceToSqr))
                .orElse(null);
        if (nearest == null) return;
        setTarget(nearest);
        if (hasLineOfSight(nearest)) getPersistentData().putBoolean(DUNGEON_AWAKENED_TAG, true);
    }

    private void updateDungeonBossBar() {
        if (kind() != Kind.BOSS || !(this.level instanceof ServerLevel serverLevel)) return;
        Optional<DungeonSavedData.Instance> found =
                DungeonManager.instanceAt(serverLevel.getServer(), getX(), getZ());
        if (found.isEmpty() || !found.get().state.equals("ACTIVE") || found.get().authoring) {
            clearDungeonBossBar();
            return;
        }

        LivingEntity target = getTarget();
        if (target instanceof Player && target.isAlive()) {
            getPersistentData().putBoolean("tierborne:dungeon_boss_engaged", true);
        }
        if (!getPersistentData().getBoolean("tierborne:dungeon_boss_engaged")) return;

        this.dungeonBossBar.setName(getDisplayName());
        this.dungeonBossBar.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
        Set<UUID> desiredPlayers = new HashSet<>();
        for (UUID playerId : found.get().party) {
            ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(playerId);
            if (player == null || player.level != serverLevel
                    || !found.get().contains(player.getX(), player.getZ())) continue;
            desiredPlayers.add(playerId);
            this.dungeonBossBar.addPlayer(player);
        }
        for (UUID playerId : new HashSet<>(this.dungeonBossBarPlayers)) {
            if (desiredPlayers.contains(playerId)) continue;
            ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(playerId);
            if (player != null) this.dungeonBossBar.removePlayer(player);
        }
        this.dungeonBossBarPlayers.clear();
        this.dungeonBossBarPlayers.addAll(desiredPlayers);
    }

    private void clearDungeonBossBar() {
        this.dungeonBossBar.removeAllPlayers();
        this.dungeonBossBarPlayers.clear();
    }

    private void beginAttack(int attack, LivingEntity target) {
        this.activeAttack = attack;
        this.attackTarget = target;
        this.entityData.set(ATTACK_ANIMATION, "atk" + attack);
        this.entityData.set(ANIMATION_START, this.tickCount);
        getNavigation().stop();
    }

    public void interruptAttack() {
        activeAttack = 0;
        attackTarget = null;
        entityData.set(ATTACK_ANIMATION, "");
        attackCooldown = Math.max(attackCooldown, 10);
        getNavigation().stop();
    }

    private void tickAttack(int tick) {
        int duration = attackDuration(this.activeAttack);
        if (this.attackTarget != null && this.attackTarget.isAlive()) {
            faceTarget(this.attackTarget);
        }
        performAttack(this.activeAttack, tick);
        if (tick >= duration) {
            this.activeAttack = 0;
            this.attackTarget = null;
            this.attackCooldown = kind() == Kind.BOSS ? 35
                    : kind() == Kind.SPEARTHROWER || kind() == Kind.SHAMAN ? 18 : 25;
            this.entityData.set(ATTACK_ANIMATION, "");
        }
    }

    private void faceTarget(LivingEntity target) {
        double deltaX = target.getX() - getX();
        double deltaZ = target.getZ() - getZ();
        float targetYaw = (float)(Mth.atan2(deltaZ, deltaX) * (180.0D / Math.PI)) - 90.0F;
        float facingYaw = Mth.rotLerp(0.35F, getYRot(), targetYaw);
        setYRot(facingYaw);
        setYBodyRot(facingYaw);
        setYHeadRot(facingYaw);
        getLookControl().setLookAt(target, 30.0F, 30.0F);
    }

    private int chooseAttack(double distance) {
        return switch (kind()) {
            case WARRIOR -> this.random.nextBoolean() ? 1 : 3;
            case SPEARTHROWER -> distance <= 3.0D ? 2 : 1;
            case SHAMAN -> distance <= 3.0D ? 2 : (this.random.nextBoolean() ? 1 : 3);
            case ELITE -> {
                if (distance > 5.0D) yield 4;
                int[] attacks = {1, 2, 3};
                yield attacks[this.random.nextInt(attacks.length)];
            }
            case BOSS -> this.random.nextInt(8) + 1;
        };
    }

    private int attackDuration(int attack) {
        if (kind() == Kind.BOSS) {
            return switch (attack) {
                case 1 -> 80;
                case 2 -> 37;
                case 3 -> 85;
                case 4 -> 120;
                case 5 -> 50;
                case 6 -> 35;
                case 7 -> 60;
                default -> 120;
            };
        }
        if (kind() == Kind.ELITE && attack == 4) return 60;
        if (kind() == Kind.SHAMAN && attack == 3) return 40;
        if (attack == 2) return 37;
        return 35;
    }

    private void performAttack(int attack, int tick) {
        switch (kind()) {
            case WARRIOR -> {
                if (tick == 18) coneHit(4.0D, 90.0D, 1.0F, attack == 3 ? 0.35D : 0.1D, 0.2D);
            }
            case SPEARTHROWER -> {
                if (attack == 2 && tick == 12) coneHit(3.0D, 90.0D, 0.6F, 0.7D, 0.35D);
                if (attack == 1 && tick == 18) launchProjectile(OrcProjectile.SPEAR, 1.25F);
            }
            case SHAMAN -> {
                if (attack == 2 && tick == 12) coneHit(3.0D, 90.0D, 0.6F, 0.6D, 0.3D);
                if (attack == 1 && tick == 21) launchProjectile(OrcProjectile.ESSENCE, 0.75F);
                if (attack == 3 && (tick == 10 || tick == 20 || tick == 30)) {
                    launchProjectile(OrcProjectile.ESSENCE, 0.75F);
                }
            }
            case ELITE -> {
                if (attack == 1 && tick == 17) coneHit(4.0D, 90.0D, 1.5F, 0.15D, 0.2D);
                if (attack == 2 && tick == 12) coneHit(3.0D, 90.0D, 0.6F, 0.7D, 0.35D);
                if (attack == 3 && (tick == 15 || tick == 27)) coneHit(4.5D, 100.0D, 0.8F, 0.2D, 0.2D);
                if (attack == 4 && (tick == 18 || tick == 40)) launchProjectile(OrcProjectile.AXE, 0.75F);
            }
            case BOSS -> performBossAttack(attack, tick);
        }
    }

    private void performBossAttack(int attack, int tick) {
        switch (attack) {
            case 1 -> {
                if (tick == 45) shockwave(position().add(getLookAngle().scale(5.0D)), 8.0D, 1.0F, 0.8D);
            }
            case 2 -> {
                if (tick == 12) coneHit(4.5D, 90.0D, 0.6F, 0.9D, 0.45D);
            }
            case 3 -> {
                if ((tick == 16 || tick == 20 || tick == 24) && this.attackTarget != null) lungeAt(this.attackTarget, 0.65D);
                if (tick == 41) shockwave(position().add(getLookAngle().scale(2.0D)), 8.0D, 1.0F, 1.0D);
            }
            case 4 -> {
                if (tick >= 16 && tick <= 90 && tick % 2 == 0 && this.attackTarget != null) lungeAt(this.attackTarget, 0.22D);
                if (tick >= 18 && tick <= 102 && (tick - 18) % 7 == 0) shockwave(position(), 4.5D, 1.0F, 0.25D);
            }
            case 5 -> {
                if (tick == 25) coneHit(5.5D, 60.0D, 1.0F, 1.1D, 0.5D);
            }
            case 6 -> {
                if (tick == 10) coneHit(5.0D, 60.0D, 1.0F, 1.1D, 0.5D);
            }
            case 7 -> {
                if (tick == 17) shockwave(position(), 6.0D, 1.0F, 1.2D);
            }
            case 8 -> {
                if (tick == 40) shockwave(position(), 8.0D, 1.0F, 1.3D);
            }
            default -> {
            }
        }
    }

    private void coneHit(double radius, double angle, float multiplier, double horizontalKnockback, double verticalKnockback) {
        Vec3 forward = getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize();
        double minimumDot = Math.cos(Math.toRadians(angle * 0.5D));
        for (Player player : this.level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(radius), Player::isAlive)) {
            if (player.isCreative() || player.isSpectator()
                    || !CombatHitboxes.intersectsCone(position(), forward, player, radius, minimumDot)
                    || !CombatHitboxes.hasLineOfSightToPlayer(this, player)) continue;
            Vec3 offset = player.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
            damage(player, multiplier);
            Vec3 push = offset.lengthSqr() < 0.001D ? forward.scale(horizontalKnockback)
                    : offset.normalize().scale(horizontalKnockback);
            player.push(push.x, verticalKnockback, push.z);
        }
        attackSound();
    }

    private void shockwave(Vec3 center, double radius, float multiplier, double knockback) {
        if (!(this.level instanceof ServerLevel server)) return;
        for (Player player : this.level.getEntitiesOfClass(Player.class,
                getBoundingBox().move(center.subtract(position())).inflate(radius), Player::isAlive)) {
            if (player.isCreative() || player.isSpectator()
                    || !CombatHitboxes.intersectsHorizontalRadius(center, player, radius)
                    || !CombatHitboxes.hasLineOfSightToPlayer(this, player)) continue;
            Vec3 offset = player.position().subtract(center);
            damage(player, multiplier);
            Vec3 push = offset.multiply(1.0D, 0.0D, 1.0D).normalize().scale(knockback);
            player.push(push.x, 0.5D, push.z);
        }
        server.sendParticles(ParticleTypes.POOF, center.x, center.y + 0.25D, center.z,
                90, radius * 0.35D, 0.25D, radius * 0.35D, 0.08D);
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,
                        this.level.getBlockState(new net.minecraft.core.BlockPos(center).below())),
                center.x, center.y + 0.1D, center.z,
                120, radius * 0.35D, 0.15D, radius * 0.35D, 0.25D);
        server.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.65F);
    }

    private void launchProjectile(int style, float multiplier) {
        if (this.attackTarget == null || !this.attackTarget.isAlive() || !(this.level instanceof ServerLevel server)) return;
        OrcProjectile projectile = new OrcProjectile(this, this.attackTarget, style,
                (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * multiplier);
        server.addFreshEntity(projectile);
        server.playSound(null, blockPosition(), style == OrcProjectile.ESSENCE
                        ? SoundEvents.ILLUSIONER_CAST_SPELL : SoundEvents.WITCH_THROW,
                SoundSource.HOSTILE, 0.9F, style == OrcProjectile.ESSENCE ? 1.5F : 0.6F);
    }

    private void lungeAt(LivingEntity target, double speed) {
        Vec3 direction = target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D).normalize();
        setDeltaMovement(direction.x * speed, Math.max(getDeltaMovement().y, 0.08D), direction.z * speed);
        hasImpulse = true;
    }

    private void damage(Player player, float multiplier) {
        player.invulnerableTime = 0;
        player.hurt(DamageSource.mobAttack(this),
                (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * multiplier);
    }

    private void attackSound() {
        this.level.playSound(null, blockPosition(), SoundEvents.WITCH_THROW, SoundSource.HOSTILE, 0.8F,
                kind() == Kind.BOSS ? 0.45F : 0.75F);
    }

    public String getAnimationName() {
        if (this.deathTime > 0) return "death";
        String attack = this.entityData.get(ATTACK_ANIMATION);
        if (!attack.isEmpty()) return attack;
        return getDeltaMovement().horizontalDistanceSqr() > 0.0025D ? "walk" : "idle";
    }

    public int getAnimationStartTick() {
        return this.entityData.get(ANIMATION_START);
    }

    public boolean hasActiveAttackAnimation() {
        return !this.entityData.get(ATTACK_ANIMATION).isEmpty() || this.deathTime > 0;
    }

    @Override
    public void die(DamageSource source) {
        boolean wasInRaid = getCurrentRaid() != null;
        ItemStack headItem = getItemBySlot(EquipmentSlot.HEAD);
        boolean wasCaptain = isPatrolLeader() && (isOrcLeaderBanner(headItem)
                || ItemStack.matches(headItem, Raid.getLeaderBannerInstance()));
        if (!this.level.isClientSide) {
            this.entityData.set(ATTACK_ANIMATION, "death");
            this.entityData.set(ANIMATION_START, this.tickCount);
        }
        clearDungeonBossBar();
        super.die(source);
        boolean wasInDungeon = this.level instanceof ServerLevel serverLevel
                && DungeonManager.isActiveDungeonPosition(serverLevel, blockPosition());
        if (wasInDungeon && kind() == Kind.BOSS && this.level instanceof ServerLevel serverLevel) {
            DungeonManager.completeFromOrcBoss(serverLevel, getX(), getZ());
        }
        if (!this.level.isClientSide && !wasInRaid && !wasCaptain && !wasInDungeon
                && (kind() == Kind.WARRIOR || kind() == Kind.SPEARTHROWER || kind() == Kind.SHAMAN)) {
            Player player = killingPlayer(source);
            if (player != null) grantBadOmen(player);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        clearDungeonBossBar();
        super.remove(reason);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        OrcDungeonLoot.dropFor(this);
        if (kind() == Kind.ELITE && getPersistentData().getBoolean(RAID_ELITE_TAG)) {
            spawnAtLocation(new ItemStack(ModItems.ORC_ELITE_AXE.get()));
        }
    }

    @Override
    public void applyRaidBuffs(int wave, boolean unused) {
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.PILLAGER_CELEBRATE;
    }

    public void markAsRaidElite() {
        getPersistentData().putBoolean(RAID_ELITE_TAG, true);
    }

    public static ItemStack createLeaderBanner() {
        ItemStack banner = new ItemStack(Items.BLACK_BANNER);
        banner.setHoverName(Component.literal("Orc War Banner"));
        banner.getOrCreateTag().putBoolean(ORC_BANNER_TAG, true);
        ListTag patterns = new ListTag();
        CompoundTag border = new CompoundTag();
        border.putString("Pattern", "bo");
        border.putInt("Color", 13);
        patterns.add(border);
        CompoundTag orcFace = new CompoundTag();
        orcFace.putString("Pattern", "pig");
        orcFace.putInt("Color", 13);
        patterns.add(orcFace);
        banner.getOrCreateTagElement("BlockEntityTag").put("Patterns", patterns);
        return banner;
    }

    private static boolean isOrcLeaderBanner(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(ORC_BANNER_TAG);
    }

    private Player killingPlayer(DamageSource source) {
        if (source.getEntity() instanceof Player player) return player;
        if (source.getEntity() instanceof Wolf wolf && wolf.isTame()
                && wolf.getOwner() instanceof Player player) return player;
        return null;
    }

    private void grantBadOmen(Player player) {
        if (level.getGameRules().getBoolean(GameRules.RULE_DISABLE_RAIDS)) return;
        MobEffectInstance current = player.getEffect(MobEffects.BAD_OMEN);
        int amplifier = current == null ? 0 : Mth.clamp(current.getAmplifier() + 1, 0, 4);
        player.removeEffectNoUpdate(MobEffects.BAD_OMEN);
        player.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN,
                120000, amplifier, false, false, true));
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= 60 && !this.level.isClientSide && !isRemoved()) {
            this.level.broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return kind() == Kind.BOSS ? SoundEvents.RAVAGER_AMBIENT : SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return kind() == Kind.BOSS ? SoundEvents.RAVAGER_HURT : SoundEvents.ZOGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return kind() == Kind.BOSS ? SoundEvents.RAVAGER_DEATH : SoundEvents.ZOGLIN_DEATH;
    }

    private boolean isRanged() {
        Kind kind = kind();
        return kind == Kind.SPEARTHROWER || kind == Kind.SHAMAN || kind == Kind.ELITE;
    }

    public Kind kind() {
        EntityType<?> type = getType();
        if (type == ModEntities.ORC_SPEARTHROWER.get()) return Kind.SPEARTHROWER;
        if (type == ModEntities.ORC_SHAMAN.get()) return Kind.SHAMAN;
        if (type == ModEntities.ORC_ELITE.get()) return Kind.ELITE;
        if (type == ModEntities.ORC_BOSS.get()) return Kind.BOSS;
        return Kind.WARRIOR;
    }

    public enum Kind {
        WARRIOR,
        SPEARTHROWER,
        SHAMAN,
        ELITE,
        BOSS
    }
}
