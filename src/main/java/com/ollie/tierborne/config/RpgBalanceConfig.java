package com.ollie.tierborne.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class RpgBalanceConfig {
    // Item construction caches these base stats, so keep them independent of server config loading.
    public static final ToolStats COPPER_TOOL_STATS = new ToolStats(190, 5.0F, 1.5F);
    public static final ToolStats TIER_4_TOOL_STATS = new ToolStats(1561, 8.0F, 3.0F);
    public static final ToolStats TIER_5_TOOL_STATS = new ToolStats(2300, 10.0F, 4.5F);

    public record ToolStats(int durability, float miningSpeed, float attackDamageBonus) {
    }

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue KINGDOM_BLOCKS_PER_BUILDER_SECOND;
    public static final ForgeConfigSpec.IntValue KINGDOM_BLOCKS_PER_CREW_SLOT;
    public static final ForgeConfigSpec.IntValue KINGDOM_MAX_CREW;
    public static final ForgeConfigSpec.IntValue KINGDOM_ORC_EXPEDITION_REWARD;
    public static final ForgeConfigSpec.IntValue KINGDOM_TOWN_UPGRADE_COST;
    public static final ForgeConfigSpec.IntValue KINGDOM_TOWN_MINIMUM_RESIDENTS;
    public static final ForgeConfigSpec.IntValue KINGDOM_FIRST_EXPANSION_BLOCKS;
    public static final ForgeConfigSpec.DoubleValue DUNGEON_HEALTH_PER_EXTRA_PLAYER;
    public static final ForgeConfigSpec.DoubleValue DUNGEON_DAMAGE_PER_EXTRA_PLAYER;
    public static final ForgeConfigSpec.DoubleValue DUNGEON_MOB_VISION_RANGE;
    public static final ForgeConfigSpec.DoubleValue DUNGEON_MARKER_ACTIVATION_RANGE;
    public static final ForgeConfigSpec.DoubleValue DUNGEON_EXHAUSTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue ORC_SPEARTHROWER_ATTACK_RANGE;
    public static final ForgeConfigSpec.DoubleValue ORC_TIER_3_TEMPLATE_DROP_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_BOSS_HAMMER_DROP_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_ELITE_AXE_DROP_CHANCE;
    public static final ForgeConfigSpec.DoubleValue SHAMANIC_ROBE_DROP_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_BOW_DROP_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_AXE_DROP_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_CHEST_ARROW_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_CHEST_BREAD_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_CHEST_MOB_DROP_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_CHEST_DIAMOND_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_CHEST_EXTRA_TIER_4_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_CHEST_GOLDEN_APPLE_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ORC_BOW_DAMAGE_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SHAMANIC_ROBE_MAGIC_DAMAGE_PERCENT;
    public static final ForgeConfigSpec.IntValue BIOME_DISCOVERY_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue VANILLA_MOB_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue ORC_WARRIOR_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue ORC_SPEARTHROWER_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue ORC_SHAMAN_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue ICE_MOB_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue ICE_MINION_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue ICE_BOSS_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue RAID_WAVE_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue RAID_COMPLETION_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue DUNGEON_COMPLETION_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue LINEAR_EXPERIENCE_PER_LEVEL;
    public static final ForgeConfigSpec.IntValue LINEAR_EXPERIENCE_LEVELS;
    public static final ForgeConfigSpec.DoubleValue EXPERIENCE_GROWTH_PERCENT;
    public static final ForgeConfigSpec.IntValue FIRST_TOOL_TIER_CRAFT_EXPERIENCE;
    public static final ForgeConfigSpec.IntValue FIRST_ARMOR_TIER_CRAFT_EXPERIENCE;
    public static final ForgeConfigSpec.DoubleValue RAID_REWARD_RADIUS;
    public static final ForgeConfigSpec.DoubleValue ENEMY_HEALTH_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue ENEMY_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue ARMOR_DEFENSE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue ARMOR_BUFF_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue TIER_4_ARMOR_EFFECT_LEVEL;
    public static final ForgeConfigSpec.IntValue TIER_5_ARMOR_EFFECT_LEVEL;
    public static final ForgeConfigSpec.DoubleValue SWORD_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue AXE_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue BOW_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue CROSSBOW_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue FIST_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue NODE_BUFF_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue MINOR_ABILITY_PERCENT_PER_NODE;
    public static final ForgeConfigSpec.DoubleValue MINOR_ABILITY_SECONDS_PER_NODE;
    public static final ForgeConfigSpec.DoubleValue MAGE_STAFF_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue MAGE_STAFF_RANGE;
    public static final ForgeConfigSpec.DoubleValue MAGE_STAFF_UPGRADED_RANGE;
    public static final ForgeConfigSpec.DoubleValue MAGE_STAFF_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue MAGE_STAFF_QUICK_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue MAGE_STAFF_DAMAGE_PER_NODE;
    public static final ForgeConfigSpec.DoubleValue MAGE_STAFF_RANGE_PER_NODE;
    public static final ForgeConfigSpec.DoubleValue MAGE_STAFF_COOLDOWN_REDUCTION_PER_NODE;
    public static final ForgeConfigSpec.DoubleValue FIRE_MAGE_MAGIC_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue FIRE_MAGE_BURN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_VOLLEY_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_VOLLEY_EXPLOSION_RADIUS;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_VOLLEY_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FLAME_RING_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue FLAME_RING_RADIUS;
    public static final ForgeConfigSpec.DoubleValue FLAME_RING_TARGET_RANGE;
    public static final ForgeConfigSpec.DoubleValue FLAME_RING_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue ICE_MAGE_MAGIC_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue ICE_MAGE_SLOW_SECONDS;
    public static final ForgeConfigSpec.DoubleValue ICE_LANCE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue ICE_LANCE_RANGE;
    public static final ForgeConfigSpec.DoubleValue ICE_LANCE_TRIANGLE_DEPTH;
    public static final ForgeConfigSpec.DoubleValue ICE_LANCE_TRIANGLE_HALF_WIDTH;
    public static final ForgeConfigSpec.DoubleValue ICE_LANCE_FIELD_DURATION_SECONDS;
    public static final ForgeConfigSpec.IntValue ICE_LANCE_SLOW_AMPLIFIER;
    public static final ForgeConfigSpec.DoubleValue ICE_LANCE_SIZE_PER_NODE_PERCENT;
    public static final ForgeConfigSpec.IntValue ICE_LANCE_SLOW_PER_NODE;
    public static final ForgeConfigSpec.DoubleValue ICE_LANCE_HAILSTORM_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue ICE_LANCE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FROST_NOVA_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue FROST_NOVA_RANGE;
    public static final ForgeConfigSpec.DoubleValue FROST_NOVA_DURATION_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FROST_NOVA_SHARD_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue FROST_NOVA_DURATION_PER_NODE_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FROST_NOVA_SHARD_DAMAGE_PER_NODE;
    public static final ForgeConfigSpec.DoubleValue FROST_NOVA_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue ICE_SHATTER_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue POISON_MAGE_POISON_SECONDS;
    public static final ForgeConfigSpec.DoubleValue VENOM_BOLT_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue VENOM_BOLT_RANGE;
    public static final ForgeConfigSpec.DoubleValue VENOM_BOLT_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue TOXIC_CLOUD_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue TOXIC_CLOUD_RADIUS;
    public static final ForgeConfigSpec.DoubleValue TOXIC_CLOUD_DURATION_SECONDS;
    public static final ForgeConfigSpec.DoubleValue TOXIC_CLOUD_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_MAGE_MAGIC_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue CHAIN_LIGHTNING_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue CHAIN_LIGHTNING_RANGE;
    public static final ForgeConfigSpec.DoubleValue CHAIN_LIGHTNING_PROJECTILE_RANGE;
    public static final ForgeConfigSpec.DoubleValue CHAIN_LIGHTNING_PROJECTILE_SPEED;
    public static final ForgeConfigSpec.DoubleValue CHAIN_LIGHTNING_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue THUNDERSTEP_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue THUNDERSTEP_RANGE;
    public static final ForgeConfigSpec.DoubleValue THUNDERSTEP_RADIUS;
    public static final ForgeConfigSpec.DoubleValue THUNDERSTEP_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue DOCTOR_HEALING_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue DOCTOR_MOVEMENT_SPEED_PERCENT;
    public static final ForgeConfigSpec.DoubleValue DOCTOR_HEAL_TARGET_HITBOX_EXPANSION;
    public static final ForgeConfigSpec.DoubleValue HEALING_PULSE_HEALTH;
    public static final ForgeConfigSpec.DoubleValue HEALING_PULSE_RADIUS;
    public static final ForgeConfigSpec.DoubleValue HEALING_PULSE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue PURGE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue PURGE_RADIUS;
    public static final ForgeConfigSpec.DoubleValue PURGE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue ADRENALINE_DURATION_SECONDS;
    public static final ForgeConfigSpec.DoubleValue ADRENALINE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FIELD_MEDIC_RADIUS_BONUS;
    public static final ForgeConfigSpec.DoubleValue FIELD_MEDIC_COOLDOWN_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue THERMAL_SHOCK_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue POISON_COMBUSTION_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue CONDUCTIVE_LIGHTNING_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue ICE_MOB_FIRE_VULNERABILITY_PERCENT;
    public static final ForgeConfigSpec.DoubleValue ICE_MOB_ICE_RESISTANCE_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UNDEAD_POISON_RESISTANCE_PERCENT;

    public static final ForgeConfigSpec.DoubleValue SWORDMASTER_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue SWORDMASTER_SPEED;
    public static final ForgeConfigSpec.DoubleValue DASH_VELOCITY;
    public static final ForgeConfigSpec.DoubleValue DASH_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue DASH_UPGRADE_VELOCITY;
    public static final ForgeConfigSpec.DoubleValue DASH_UPGRADE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue DASH_STRIKE_DISTANCE;
    public static final ForgeConfigSpec.DoubleValue DASH_STRIKE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DASH_STRIKE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue DASH_STRIKE_UPGRADE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue SWORDMASTER_UPGRADE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue SWORDMASTER_UPGRADE_SPEED;

    public static final ForgeConfigSpec.DoubleValue DUAL_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DUAL_ATTACK_SPEED;
    public static final ForgeConfigSpec.DoubleValue DUAL_DAMAGE_UPGRADE;
    public static final ForgeConfigSpec.DoubleValue DUAL_SPEED_UPGRADE;
    public static final ForgeConfigSpec.DoubleValue BLOCK_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SHIELD_BLOCK_PERCENT;
    public static final ForgeConfigSpec.DoubleValue PARRY_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue MULTISLASH_DURATION_SECONDS;
    public static final ForgeConfigSpec.DoubleValue MULTISLASH_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue MULTISLASH_BONUS_RANGE;
    public static final ForgeConfigSpec.DoubleValue MULTISLASH_SWEEP_WIDTH;
    public static final ForgeConfigSpec.DoubleValue MULTISLASH_SWEEP_HEIGHT;
    public static final ForgeConfigSpec.DoubleValue MULTISLASH_OFFHAND_SWING_I_SECONDS;
    public static final ForgeConfigSpec.DoubleValue MULTISLASH_MAIN_SWING_II_SECONDS;
    public static final ForgeConfigSpec.DoubleValue MULTISLASH_OFFHAND_SWING_II_SECONDS;
    public static final ForgeConfigSpec.DoubleValue BLOCK_MAX_DURATION_SECONDS;
    public static final ForgeConfigSpec.DoubleValue BLOCK_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue DASH_STRIKE_UPGRADED_DISTANCE;
    public static final ForgeConfigSpec.DoubleValue DASH_STRIKE_UPGRADED_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_DAMAGE_PERCENT;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_KNOCKBACK;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_IGNITION_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_CAST_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_UPGRADED_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue MAGIC_SWORD_FIRE_SECONDS;
    public static final ForgeConfigSpec.DoubleValue ELEMENTAL_VULNERABILITY_SECONDS;
    public static final ForgeConfigSpec.DoubleValue ELEMENTAL_VULNERABILITY_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_MAX_CHARGE_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_MIN_CHARGE_PERCENT;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_MIN_DAMAGE_PERCENT;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_MAX_DAMAGE_PERCENT;
    public static final ForgeConfigSpec.DoubleValue TRIPLE_FIREBALL_RECAST_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FLAME_SLASH_WIDTH;
    public static final ForgeConfigSpec.DoubleValue FLAME_SLASH_HEIGHT;
    public static final ForgeConfigSpec.DoubleValue FLAME_SLASH_MAX_RANGE;
    public static final ForgeConfigSpec.DoubleValue FLAME_SLASH_SPEED;
    public static final ForgeConfigSpec.DoubleValue FLAME_SLASH_MAX_BLOCK_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue FLAME_SLASH_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_BASE_SPEED;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_SPEED_I;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_SPEED_II;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_DAMAGE_I;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_DAMAGE_II;
    public static final ForgeConfigSpec.IntValue FIREBALL_MIN_CORE_PARTICLES;
    public static final ForgeConfigSpec.IntValue FIREBALL_MAX_CORE_PARTICLES;
    public static final ForgeConfigSpec.IntValue FIREBALL_MIN_TRAIL_PARTICLES;
    public static final ForgeConfigSpec.IntValue FIREBALL_MAX_TRAIL_PARTICLES;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_MIN_PARTICLE_RADIUS;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_MAX_PARTICLE_RADIUS;

    public static final ForgeConfigSpec.DoubleValue HEAVY_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue HEAVY_ATTACK_SPEED;
    public static final ForgeConfigSpec.DoubleValue HEAVY_MOVE_PENALTY;
    public static final ForgeConfigSpec.DoubleValue HEAVY_MOVE_LINGER_SECONDS;
    public static final ForgeConfigSpec.DoubleValue HEAVY_DRAW_DELAY_SECONDS;
    public static final ForgeConfigSpec.DoubleValue HEAVY_ATTACK_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue HEAVY_ATTACK_UPGRADE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue HEAVY_ATTACK_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue HEAVY_ATTACK_UPGRADE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue HEAVY_RANGE;
    public static final ForgeConfigSpec.DoubleValue HEAVY_UPGRADE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue LEAP_LAUNCH;
    public static final ForgeConfigSpec.DoubleValue LEAP_RADIUS;
    public static final ForgeConfigSpec.DoubleValue LEAP_KNOCKBACK;
    public static final ForgeConfigSpec.DoubleValue LEAP_COOLDOWN_SECONDS;

    public static final ForgeConfigSpec.DoubleValue ROGUE_SPEED;
    public static final ForgeConfigSpec.DoubleValue CLOAK_DURATION_SECONDS;
    public static final ForgeConfigSpec.DoubleValue CLOAK_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue BACKSTAB_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue ROGUE_BASE_BACKSTAB_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue BACKSTAB_DOT_THRESHOLD;
    public static final ForgeConfigSpec.DoubleValue FIRST_HIT_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue FIRST_HIT_RESET_SECONDS;
    public static final ForgeConfigSpec.DoubleValue NON_AGGRO_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue ROGUE_RETARGET_RADIUS;
    public static final ForgeConfigSpec.DoubleValue ARCHER_BOW_DAMAGE, ARCHER_CROSSBOW_DAMAGE, ARCHER_DASH_VELOCITY, ARCHER_DASH_DISTANCE, ARCHER_DASH_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue CROSSBOW_DAMAGE_I, CROSSBOW_CHARGE_SPEED_I, MULTISHOT_DELAY_SECONDS, MULTISHOT_COOLDOWN_SECONDS, CROSSBOWMAN_DAMAGE, CROSSBOWMAN_DRAW_MOVEMENT_PERCENT, CROSSBOW_DAMAGE_II, CROSSBOW_CHARGE_SPEED_II;
    public static final ForgeConfigSpec.DoubleValue BOW_DAMAGE_I, BOW_HANDLING_SPEED, FULLY_CHARGED_MIN_MULTIPLIER, FULLY_CHARGED_MAX_MULTIPLIER, FULLY_CHARGED_DRAW_TIME_MULTIPLIER, FULLY_CHARGED_READY_WINDOW_SECONDS, FULLY_CHARGED_MOVEMENT_PENALTY, FULLY_CHARGED_IMPROVED_MOVEMENT_PENALTY, FULLY_CHARGED_COOLDOWN_SECONDS, LONGBOWMAN_DAMAGE, LONGBOWMAN_CHARGE_SPEED, LONGBOWMAN_DRAW_MOVEMENT, LONGBOW_DAMAGE_UPGRADE;
    public static final ForgeConfigSpec.DoubleValue ELEMENTAL_RANGED_DAMAGE_I, ELEMENTAL_RANGED_DAMAGE_II, ELEMENTAL_SHOT_COOLDOWN_SECONDS, ELEMENTAL_SHOT_FIRE_SECONDS, ELEMENTAL_SHOT_SLOW_SECONDS, FIRE_PASSIVE_SECONDS, FIRE_UPGRADED_SECONDS, FIRE_BONUS_DAMAGE, ICE_PASSIVE_SECONDS, ICE_UPGRADED_SECONDS;
    public static final ForgeConfigSpec.IntValue ELEMENTAL_SHOT_SLOW_LEVEL, ICE_PASSIVE_LEVEL, ICE_UPGRADED_LEVEL;
    public static final ForgeConfigSpec.DoubleValue RANGER_RANGED_DAMAGE, RANGER_PRE_MOVEMENT, RANGER_MOVEMENT, RANGER_FIRE_SPEED_PER_NODE, BACKSTEP_DAMAGE_PER_NODE, BACKSTEP_DISTANCE, BACKSTEP_DISTANCE_PER_NODE, BACKSTEP_UPGRADED_DISTANCE, BACKSTEP_UPDRAFT_VELOCITY, BACKSTEP_COOLDOWN_SECONDS, BACKSTEP_RECAST_SECONDS, ROOTS_RANGE, ROOTS_CHANNEL_SECONDS, ROOTS_TAIL_SECONDS, ROOTS_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FIGHTER_ROOT_GENERAL_DAMAGE,FIGHTER_ROOT_FIST_DAMAGE,FIGHTER_MONK_PATH_MOVE,FIGHTER_MONK_PATH_FIST,FIGHTER_CHAMPION_PATH_DAMAGE,FIGHTER_CHAMPION_PATH_CHARGE,FIGHTER_DUELIST_PATH_DAMAGE,FIGHTER_DUELIST_PATH_CHARGE;
    public static final ForgeConfigSpec.DoubleValue MONK_MOVE,MONK_FIST,MONK_FIST_KNOCKBACK_MULTIPLIER,PULL_RANGE,PULL_COOLDOWN_SECONDS,PULL_STRENGTH,PULL_MAX_SECONDS,PULL_FIST_DAMAGE_MULTIPLIER,PULL_UPGRADED_RANGE,PULL_UPGRADED_COOLDOWN_SECONDS,MONK_FIST_UPGRADE;
    public static final ForgeConfigSpec.DoubleValue UPPERCUT_DAMAGE_PERCENT,UPPERCUT_RANGE,
            UPPERCUT_HORIZONTAL_KNOCKBACK,UPPERCUT_VERTICAL_KNOCKBACK,UPPERCUT_WINDUP_SECONDS,
            UPPERCUT_ANIMATION_SECONDS,UPPERCUT_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue COMBO_COMPOUND_PERCENT,COMBO_WINDOW_SECONDS,COMBO_WINDOW_I_SECONDS,COMBO_WINDOW_II_SECONDS,CHAIN_READY_SECONDS,CHAIN_OPENING_PERCENT,CHAIN_UPGRADED_OPENING_PERCENT,CHAIN_WINDOW_SECONDS,CHAIN_UPGRADED_WINDOW_SECONDS,CHAIN_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue DUELIST_DAMAGE,DUELIST_DAMAGE_UPGRADE,DUELIST_COUNTER_CHANCE,DUELIST_UPGRADED_COUNTER_CHANCE,DISARM_RANGE,DISARM_DURATION_SECONDS,DISARM_UPGRADED_DURATION_SECONDS,DISARM_HEALTH_RATIO,DISARM_COOLDOWN_SECONDS,DISARM_UPGRADED_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue BARBARIAN_AXE_DAMAGE, BARBARIAN_AXE_CHARGE_SPEED;
    public static final ForgeConfigSpec.DoubleValue BERSERKER_MAX_HEALTH, BERSERKER_HEALTH_I,
            BERSERKER_HEALTH_II, BERSERK_AXE_DAMAGE, BERSERK_UPGRADED_AXE_DAMAGE,
            BERSERK_MAXIMUM_AXE_DAMAGE, BERSERK_MOVEMENT_SPEED, BERSERK_UPGRADED_MOVEMENT_SPEED,
            BERSERK_MAXIMUM_MOVEMENT_SPEED, BERSERK_AXE_CHARGE_SPEED,
            BERSERK_UPGRADED_AXE_CHARGE_SPEED, BERSERK_TOGGLE_COOLDOWN_SECONDS,
            BERSERK_MAX_DURATION_SECONDS, BERSERK_UPGRADED_DURATION_SECONDS,
            BERSERK_MAXIMUM_DURATION_SECONDS, BERSERK_LIFESTEAL_PERCENT,
            BERSERK_UPGRADED_LIFESTEAL_PERCENT, BERSERK_MAXIMUM_LIFESTEAL_PERCENT,
            BERSERK_BLEED_PERCENT, BERSERK_INTERMEDIATE_BLEED_PERCENT,
            BERSERK_REDUCED_BLEED_PERCENT, BERSERK_BLEED_THRESHOLD,
            BERSERK_BLEED_HIGH_DRAIN_PERCENT, BERSERK_BLEED_LOW_DRAIN,
            BERSERK_BLEED_INTERVAL_SECONDS, BERSERK_COMBAT_LOCK_SECONDS,
            BERSERK_LOW_HEALTH_ALL_DAMAGE, BERSERK_LOW_HEALTH_MOVEMENT_SPEED;
    public static final ForgeConfigSpec.DoubleValue EXECUTIONER_AXE_DAMAGE,
            EXECUTIONER_LOW_HEALTH_DAMAGE, EXECUTIONER_UPGRADED_LOW_HEALTH_DAMAGE,
            EXECUTIONER_ATTACK_SPEED, EXECUTE_CHARGE_SECONDS, EXECUTE_UPGRADED_CHARGE_SECONDS,
            EXECUTE_MOVEMENT_PENALTY, EXECUTE_UPGRADED_MOVEMENT_PENALTY,
            EXECUTE_HEALTH_DAMAGE_PERCENT, EXECUTE_UPGRADED_HEALTH_DAMAGE_PERCENT,
            EXECUTE_KILL_THRESHOLD_PERCENT, EXECUTE_RANGE, EXECUTE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue EXPLORER_WALL_CLIMB_SECONDS,
            EXPLORER_WALL_CLIMB_UPGRADED_SECONDS, EXPLORER_WALL_CLIMB_COOLDOWN_SECONDS,
            EXPLORER_WALL_CLIMB_SPEED, EXPLORER_LADDER_CLIMB_SPEED,
            EXPLORER_MOB_FINDER_DURATION_SECONDS, EXPLORER_MOB_FINDER_COOLDOWN_SECONDS,
            EXPLORER_STRUCTURE_FIND_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.IntValue EXPLORER_ZOOM_OUTLINE_RANGE,
            EXPLORER_STRUCTURE_SEARCH_RADIUS_CHUNKS;
    public static final ForgeConfigSpec.DoubleValue SHIELDBEARER_SHIELD_BLOCK_PERCENT,
            SHIELDBEARER_DAMAGE_REDUCTION_PERCENT,
            SHIELDBEARER_MAX_HEALTH,
            SHIELDBEARER_BLOCKING_KNOCKBACK_REDUCTION_PERCENT,
            TANK_MAX_HEALTH, TANK_UPGRADED_MAX_HEALTH,
            TANK_DAMAGE_REDUCTION_PERCENT, TANK_UPGRADED_DAMAGE_REDUCTION_PERCENT,
            TANK_SHIELD_BLOCK_PERCENT, TANK_SHATTER_DAMAGE, TANK_UPGRADED_SHATTER_DAMAGE,
            TANK_SHATTER_RANGE, TANK_UPGRADED_SHATTER_RANGE, TANK_SHATTER_STUN_SECONDS,
            TANK_UPGRADED_SHATTER_STUN_SECONDS, TANK_SHATTER_COOLDOWN_SECONDS,
            TANK_TAUNT_RANGE, TANK_UPGRADED_TAUNT_RANGE, TANK_TAUNT_DURATION_SECONDS,
            TANK_UPGRADED_TAUNT_DURATION_SECONDS, TANK_TAUNT_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue PALADIN_MAX_HEALTH, PALADIN_UPGRADED_MAX_HEALTH,
            PALADIN_DAMAGE_REDUCTION_PERCENT, PALADIN_UPGRADED_DAMAGE_REDUCTION_PERCENT,
            PALADIN_UNHOLY_DAMAGE_PERCENT, PALADIN_HEAL_AMOUNT, PALADIN_UPGRADED_HEAL_AMOUNT,
            PALADIN_HEAL_RADIUS, PALADIN_UPGRADED_HEAL_RADIUS, SHIELDBASH_DISTANCE,
            SHIELDBASH_UPGRADED_DISTANCE, SHIELDBASH_DURATION_SECONDS, SHIELDBASH_DAMAGE_PERCENT,
            SHIELDBASH_UPGRADED_DAMAGE_PERCENT, SHIELDBASH_STUN_SECONDS,
            SHIELDBASH_UPGRADED_STUN_SECONDS, SHIELDBASH_COOLDOWN_SECONDS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("kingdomConstruction");
        KINGDOM_BLOCKS_PER_BUILDER_SECOND = b.defineInRange("blocksPerBuilderSecond", 1, 1, 8);
        KINGDOM_BLOCKS_PER_CREW_SLOT = b.defineInRange("blocksPerCrewSlot", 24, 1, 1024);
        KINGDOM_MAX_CREW = b.defineInRange("maxCrew", 6, 1, 8);
        b.pop();
        b.push("kingdomProgression");
        KINGDOM_ORC_EXPEDITION_REWARD = b.defineInRange("orcExpeditionCoinReward", 100, 1, 1_000_000);
        KINGDOM_TOWN_UPGRADE_COST = b.defineInRange("townUpgradeCoinCost", 100, 1, 1_000_000);
        KINGDOM_TOWN_MINIMUM_RESIDENTS = b.defineInRange("townMinimumResidents", 3, 2, 1000);
        KINGDOM_FIRST_EXPANSION_BLOCKS = b.defineInRange("firstExpansionBlocks", 16, 1, 128);
        b.pop();
        b.push("dungeons");
        DUNGEON_HEALTH_PER_EXTRA_PLAYER = percent(b, "healthPerExtraPlayerPercent", 65.0);
        DUNGEON_DAMAGE_PER_EXTRA_PLAYER = percent(b, "damagePerExtraPlayerPercent", 35.0);
        DUNGEON_MOB_VISION_RANGE = b.comment("How far dungeon mobs can acquire players when line of sight is unobstructed.")
                .defineInRange("mobVisionRangeBlocks", 48.0, 16.0, 256.0);
        DUNGEON_MARKER_ACTIVATION_RANGE = b.comment("Marker mobs spawn inside this distance even when a wall blocks line of sight. Maximum: 30 blocks.")
                .defineInRange("markerActivationRangeBlocks", 30.0, 1.0, 30.0);
        DUNGEON_EXHAUSTION_PERCENT = percent(b, "playerExhaustionPercent", 40.0);
        ORC_SPEARTHROWER_ATTACK_RANGE = b.comment("Maximum attack range for Orc Spearthrowers.")
                .defineInRange("orcSpearthrowerAttackRangeBlocks", 28.0, 1.0, 64.0);
        b.push("orcLoot");
        ORC_TIER_3_TEMPLATE_DROP_CHANCE = lootChance(b, "tier3TemplateDropChancePercent", 15.0);
        ORC_BOSS_HAMMER_DROP_CHANCE = lootChance(b, "bossHammerDropChancePercent", 20.0);
        ORC_ELITE_AXE_DROP_CHANCE = lootChance(b, "eliteAxeDropChancePercent", 20.0);
        SHAMANIC_ROBE_DROP_CHANCE = lootChance(b, "shamanicRobeDropChancePercent", 15.0);
        ORC_BOW_DROP_CHANCE = lootChance(b, "archerBowDropChancePercent", 15.0);
        ORC_AXE_DROP_CHANCE = lootChance(b, "warriorAxeDropChancePercent", 12.0);
        ORC_CHEST_ARROW_CHANCE = lootChance(b, "chestArrowChancePercent", 90.0);
        ORC_CHEST_BREAD_CHANCE = lootChance(b, "chestBreadChancePercent", 70.0);
        ORC_CHEST_MOB_DROP_CHANCE = lootChance(b, "chestOrcMobDropChancePercent", 18.0);
        ORC_CHEST_DIAMOND_CHANCE = lootChance(b, "chestDiamondChancePercent", 12.0);
        ORC_CHEST_EXTRA_TIER_4_CHANCE = lootChance(b, "chestExtraTier4TemplateChancePercent", 30.0);
        ORC_CHEST_GOLDEN_APPLE_CHANCE = lootChance(b, "chestGoldenAppleChancePercent", 5.0);
        ORC_BOW_DAMAGE_BONUS_PERCENT = percent(b, "orcBowDamageBonusPercent", 15.0);
        SHAMANIC_ROBE_MAGIC_DAMAGE_PERCENT = percent(b, "shamanicRobeMagicDamageBonusPercent", 15.0);
        b.pop();
        b.pop().push("progression").push("experience");
        BIOME_DISCOVERY_EXPERIENCE = b.comment("Tierborne XP awarded the first time a player discovers a biome.")
                .defineInRange("biomeDiscovery", 20, 0, 100000);
        VANILLA_MOB_EXPERIENCE = b.comment("Tierborne XP awarded whenever a player kills a vanilla Minecraft mob.")
                .defineInRange("vanillaMobKill", 5, 0, 100000);
        ORC_WARRIOR_EXPERIENCE = b.comment("Tierborne XP awarded for killing an Orc Warrior.")
                .defineInRange("orcWarriorKill", 25, 0, 100000);
        ORC_SPEARTHROWER_EXPERIENCE = b.comment("Tierborne XP awarded for killing an Orc Spearthrower.")
                .defineInRange("orcSpearthrowerKill", 25, 0, 100000);
        ORC_SHAMAN_EXPERIENCE = b.comment("Tierborne XP awarded for killing an Orc Shaman.")
                .defineInRange("orcShamanKill", 30, 0, 100000);
        ICE_MOB_EXPERIENCE = b.comment("Tierborne XP awarded for killing a standard ice mob.")
                .defineInRange("iceMobKill", 8, 0, 100000);
        ICE_MINION_EXPERIENCE = b.comment("Tierborne XP awarded for killing an Ice Knight minion.")
                .defineInRange("iceMinionKill", 12, 0, 100000);
        ICE_BOSS_EXPERIENCE = b.comment("Tierborne XP awarded for killing the Ice Knight.")
                .defineInRange("iceBossKill", 40, 0, 100000);
        RAID_WAVE_EXPERIENCE = b.comment("Tierborne XP awarded to nearby players whenever an Orc raid wave is defeated.")
                .defineInRange("orcRaidWave", 20, 0, 100000);
        RAID_COMPLETION_EXPERIENCE = b.comment("Tierborne XP shared by a party whenever an Orc raid is completed.")
                .defineInRange("orcRaidCompletion", 100, 0, 100000);
        DUNGEON_COMPLETION_EXPERIENCE = b.comment("Tierborne XP shared by a party whenever a dungeon is completed.")
                .defineInRange("dungeonCompletion", 100, 0, 100000);
        LINEAR_EXPERIENCE_PER_LEVEL = b.comment(
                        "XP multiplier for the initial levels. At the default, level N requires 100 * N XP.")
                .defineInRange("linearPerLevel", 100, 1, 1000000);
        LINEAR_EXPERIENCE_LEVELS = b.comment(
                        "Number of initial levels that use linearPerLevel * level.")
                .defineInRange("linearLevelCount", 10, 1, 100000);
        EXPERIENCE_GROWTH_PERCENT = b.comment(
                        "Percentage added to the previous level's XP requirement after the linear levels.")
                .defineInRange("growthPercentAfterLinearLevels", 15.0, 0.0, 1000.0);
        FIRST_TOOL_TIER_CRAFT_EXPERIENCE = b.comment(
                        "Tierborne XP awarded the first time a player crafts a tool from each progression tier.")
                .defineInRange("firstToolTierCraftExperience", 100, 0, 1000000);
        FIRST_ARMOR_TIER_CRAFT_EXPERIENCE = b.comment(
                        "Tierborne XP awarded the first time a player crafts armour from each progression tier.")
                .defineInRange("firstArmorTierCraftExperience", 100, 0, 1000000);
        b.pop();
        RAID_REWARD_RADIUS = value(b, "orcRaidRewardRadiusBlocks", 128.0, 1.0, 512.0);
        b.pop().push("enemyScaling");
        ENEMY_HEALTH_MULTIPLIER = multiplier(b, "healthMultiplier", 1.0);
        ENEMY_DAMAGE_MULTIPLIER = multiplier(b, "damageMultiplier", 1.0);
        b.pop().push("armorScaling");
        ARMOR_DEFENSE_MULTIPLIER = multiplier(b, "defenseMultiplier", 1.0);
        ARMOR_BUFF_MULTIPLIER = multiplier(b, "pathBuffMultiplier", 1.0);
        TIER_4_ARMOR_EFFECT_LEVEL = b.defineInRange("tier4EffectRequiredLevel", 10, 1, 100000);
        TIER_5_ARMOR_EFFECT_LEVEL = b.defineInRange("tier5EffectRequiredLevel", 20, 1, 100000);
        b.pop().push("weaponScaling");
        SWORD_DAMAGE_MULTIPLIER = multiplier(b, "swordDamageMultiplier", 1.0);
        AXE_DAMAGE_MULTIPLIER = multiplier(b, "axeDamageMultiplier", 1.0);
        BOW_DAMAGE_MULTIPLIER = multiplier(b, "bowDamageMultiplier", 1.0);
        CROSSBOW_DAMAGE_MULTIPLIER = multiplier(b, "crossbowDamageMultiplier", 1.0);
        FIST_DAMAGE_MULTIPLIER = multiplier(b, "fistDamageMultiplier", 1.0);
        b.pop().push("skillNodes");
        NODE_BUFF_MULTIPLIER = multiplier(b, "numericalBuffMultiplier", 1.0);
        MINOR_ABILITY_PERCENT_PER_NODE = percent(b, "minorAbilityPercentPerNode", 5.0);
        MINOR_ABILITY_SECONDS_PER_NODE = seconds(b, "minorAbilitySecondsPerNode", 0.5);
        b.pop().push("swordmaster");
        SWORDMASTER_DAMAGE = percent(b, "subclassSwordDamagePercent", 20.0);
        SWORDMASTER_SPEED = percent(b, "subclassMovementSpeedPercent", 10.0);
        DASH_VELOCITY = value(b, "dashVelocity", 1.35, 0.0, 5.0);
        DASH_COOLDOWN_SECONDS = seconds(b, "dashCooldownSeconds", 4.0);
        DASH_UPGRADE_VELOCITY = value(b, "upgradedDashVelocity", 1.75, 0.0, 5.0);
        DASH_UPGRADE_COOLDOWN_SECONDS = seconds(b, "upgradedDashCooldownSeconds", 2.5);
        DASH_STRIKE_DISTANCE = value(b, "dashStrikeDistanceBlocks", 5.0, 1.0, 16.0);
        DASH_STRIKE_DAMAGE = percent(b, "dashStrikeExtraDamagePercent", 30.0);
        DASH_STRIKE_COOLDOWN_SECONDS = seconds(b, "dashStrikeCooldownSeconds", 5.0);
        DASH_STRIKE_UPGRADE_DAMAGE = percent(b, "upgradedDashStrikeExtraDamagePercent", 55.0);
        DASH_STRIKE_UPGRADED_DISTANCE = value(b, "upgradedDashStrikeDistanceBlocks", 7.0, 1.0, 24.0);
        DASH_STRIKE_UPGRADED_COOLDOWN_SECONDS = seconds(b, "upgradedDashStrikeCooldownSeconds", 4.0);
        SWORDMASTER_UPGRADE_DAMAGE = percent(b, "swordDamageUpgradePercent", 20.0);
        SWORDMASTER_UPGRADE_SPEED = percent(b, "movementSpeedUpgradePercent", 10.0);
        b.pop().push("dualSwordsman");
        DUAL_DAMAGE = percent(b, "damagePerSwordPercent", -30.0);
        DUAL_ATTACK_SPEED = percent(b, "attackSpeedPercent", 0.0);
        DUAL_DAMAGE_UPGRADE = percent(b, "upgradedDamagePerSwordPercent", -15.0);
        DUAL_SPEED_UPGRADE = percent(b, "upgradedAttackSpeedPercent", 25.0);
        BLOCK_PERCENT = percent(b, "dualSwordsmanBaseBlockPercent", 100.0);
        SHIELD_BLOCK_PERCENT = percent(b, "shieldBlockPercent", 40.0);
        PARRY_COOLDOWN_SECONDS = seconds(b, "parryCooldownSeconds", 3.0);
        MULTISLASH_DURATION_SECONDS = seconds(b, "multislashDurationSeconds", 1.2);
        MULTISLASH_COOLDOWN_SECONDS = seconds(b, "multislashCooldownSeconds", 6.0);
        MULTISLASH_BONUS_RANGE = value(b, "multislashBonusRangeBlocks", 1.0, 0.0, 8.0);
        MULTISLASH_SWEEP_WIDTH = value(b, "multislashSweepWidthBlocks", 3.0, 0.5, 10.0);
        MULTISLASH_SWEEP_HEIGHT = value(b, "multislashSweepHeightBlocks", 2.5, 0.5, 8.0);
        MULTISLASH_OFFHAND_SWING_I_SECONDS = seconds(b, "multislashOffhandSwingISeconds", 0.35);
        MULTISLASH_MAIN_SWING_II_SECONDS = seconds(b, "multislashMainSwingIISeconds", 0.70);
        MULTISLASH_OFFHAND_SWING_II_SECONDS = seconds(b, "multislashOffhandSwingIISeconds", 1.05);
        BLOCK_MAX_DURATION_SECONDS = seconds(b, "dualSwordsmanMaxBlockDurationSeconds", 5.0);
        BLOCK_COOLDOWN_SECONDS = seconds(b, "dualSwordsmanBlockCooldownSeconds", 5.0);
        b.pop().push("magicSwordsman");
        FIREBALL_DAMAGE_PERCENT = percent(b, "fireballSwordDamagePercent", 100.0);
        FIREBALL_KNOCKBACK = value(b, "fireballKnockbackStrength", 1.0, 0.0, 5.0);
        FIREBALL_IGNITION_SECONDS = seconds(b, "fireballIgnitionSeconds", 4.0);
        FIREBALL_CAST_SECONDS = seconds(b, "fireballCastTimeSeconds", 1.5);
        FIREBALL_COOLDOWN_SECONDS = seconds(b, "fireballCooldownSeconds", 6.0);
        FIREBALL_UPGRADED_COOLDOWN_SECONDS = seconds(b, "upgradedFireballCooldownSeconds", 4.0);
        MAGIC_SWORD_FIRE_SECONDS = seconds(b, "intrinsicSwordFireSeconds", 4.0);
        ELEMENTAL_VULNERABILITY_SECONDS = seconds(b, "elementalVulnerabilityDurationSeconds", 6.0);
        ELEMENTAL_VULNERABILITY_BONUS_PERCENT = percent(b, "elementalVulnerabilityDamageBonusPercent", 25.0);
        FIREBALL_MAX_CHARGE_SECONDS = seconds(b, "fireballMaximumChargeSeconds", 1.5);
        FIREBALL_MIN_CHARGE_PERCENT = percent(b, "fireballMinimumUsableChargePercent", 10.0);
        FIREBALL_MIN_DAMAGE_PERCENT = percent(b, "fireballMinimumDamageMultiplierPercent", 30.0);
        FIREBALL_MAX_DAMAGE_PERCENT = percent(b, "fireballMaximumDamageMultiplierPercent", 100.0);
        TRIPLE_FIREBALL_RECAST_SECONDS = seconds(b, "tripleFireballRecastWindowSeconds", 1.0);
        FLAME_SLASH_WIDTH = value(b, "flameSlashWidthBlocks", 2.0, 0.5, 8.0);
        FLAME_SLASH_HEIGHT = value(b, "flameSlashHeightBlocks", 2.0, 0.5, 8.0);
        FLAME_SLASH_MAX_RANGE = value(b, "flameSlashMaxRangeBlocks", 15.0, 1.0, 64.0);
        FLAME_SLASH_SPEED = value(b, "flameSlashSpeedBlocksPerTick", 0.8, 0.1, 3.0);
        FLAME_SLASH_MAX_BLOCK_RESISTANCE = value(b, "flameSlashMaximumBlockBlastResistance", 2.0, 0.0, 100.0);
        FLAME_SLASH_COOLDOWN_SECONDS = seconds(b, "flameSlashCooldownSeconds", 8.0);
        FIREBALL_BASE_SPEED = value(b, "fireballSpeedBlocksPerSecond", 23.0, 1.0, 80.0);
        FIREBALL_SPEED_I = value(b, "fireballSpeedAfterUpgradeI", 27.0, 1.0, 80.0);
        FIREBALL_SPEED_II = value(b, "fireballSpeedAfterUpgradeII", 31.0, 1.0, 80.0);
        FIREBALL_DAMAGE_I = percent(b, "fireballDamageAfterUpgradeIPercent", 125.0);
        FIREBALL_DAMAGE_II = percent(b, "fireballDamageAfterUpgradeIIPercent", 150.0);
        FIREBALL_MIN_CORE_PARTICLES = b.defineInRange("fireballMinimumCoreParticles", 3, 0, 64);
        FIREBALL_MAX_CORE_PARTICLES = b.defineInRange("fireballMaximumCoreParticles", 10, 0, 96);
        FIREBALL_MIN_TRAIL_PARTICLES = b.defineInRange("fireballMinimumTrailParticles", 1, 0, 32);
        FIREBALL_MAX_TRAIL_PARTICLES = b.defineInRange("fireballMaximumTrailParticles", 3, 0, 48);
        FIREBALL_MIN_PARTICLE_RADIUS = value(b, "fireballMinimumParticleRadius", 0.06, 0.0, 1.0);
        FIREBALL_MAX_PARTICLE_RADIUS = value(b, "fireballMaximumParticleRadius", 0.28, 0.0, 1.5);
        b.pop().push("heavySwordsman");
        HEAVY_DAMAGE = percent(b, "subclassSwordDamagePercent", 75.0);
        HEAVY_ATTACK_SPEED = percent(b, "attackSpeedPercent", -40.0);
        HEAVY_MOVE_PENALTY = percent(b, "swordMovementSpeedPercent", -15.0);
        HEAVY_MOVE_LINGER_SECONDS = seconds(b, "movementPenaltyLingerSeconds", 1.0);
        HEAVY_DRAW_DELAY_SECONDS = seconds(b, "swordDrawDelaySeconds", 1.0);
        HEAVY_ATTACK_DAMAGE = percent(b, "heavyAttackExtraDamagePercent", 100.0);
        HEAVY_ATTACK_UPGRADE_DAMAGE = percent(b, "upgradedHeavyAttackExtraDamagePercent", 150.0);
        HEAVY_ATTACK_COOLDOWN_SECONDS = seconds(b, "heavyAttackCooldownSeconds", 5.0);
        HEAVY_ATTACK_UPGRADE_COOLDOWN_SECONDS = seconds(b, "upgradedHeavyAttackCooldownSeconds", 4.0);
        HEAVY_RANGE = value(b, "meleeRangeBonusBlocks", 1.5, 0.0, 8.0);
        HEAVY_UPGRADE_DAMAGE = percent(b, "swordDamageUpgradePercent", 35.0);
        LEAP_LAUNCH = value(b, "leapLaunchVelocity", 0.85, 0.1, 3.0);
        LEAP_RADIUS = value(b, "leapImpactRadiusBlocks", 2.0, 0.5, 12.0);
        LEAP_KNOCKBACK = value(b, "leapKnockbackStrength", 1.6, 0.0, 8.0);
        LEAP_COOLDOWN_SECONDS = seconds(b, "leapCooldownSeconds", 8.0);
        b.pop().push("rogue");
        ROGUE_SPEED = percent(b, "movementSpeedPercent", 35.0);
        CLOAK_DURATION_SECONDS = seconds(b, "cloakDurationSeconds", 5.0);
        CLOAK_COOLDOWN_SECONDS = seconds(b, "cloakCooldownSeconds", 12.0);
        ROGUE_BASE_BACKSTAB_DAMAGE = percent(b, "baseBackstabExtraDamagePercent", 50.0);
        BACKSTAB_DAMAGE = percent(b, "additionalBackstabExtraDamagePercent", 50.0);
        BACKSTAB_DOT_THRESHOLD = value(b, "backstabFacingDotThreshold", 0.5, -1.0, 1.0);
        FIRST_HIT_DAMAGE = percent(b, "firstHitExtraDamagePercent", 35.0);
        FIRST_HIT_RESET_SECONDS = seconds(b, "firstHitResetSeconds", 10.0);
        NON_AGGRO_DAMAGE = percent(b, "nonAggroExtraDamagePercent", 25.0);
        ROGUE_RETARGET_RADIUS = value(b, "alternativePlayerTargetRadiusBlocks", 16.0, 1.0, 64.0);
        b.pop().push("archer");
        ARCHER_BOW_DAMAGE=percent(b,"rootBowDamagePercent",15); ARCHER_CROSSBOW_DAMAGE=percent(b,"rootCrossbowDamagePercent",15); ARCHER_DASH_VELOCITY=value(b,"dashVelocity",1.35,0,5); ARCHER_DASH_DISTANCE=value(b,"dashDistanceBlocks",5,0,20); ARCHER_DASH_COOLDOWN_SECONDS=seconds(b,"dashCooldownSeconds",4);
        b.pop().push("crossbowman");
        CROSSBOW_DAMAGE_I=percent(b,"preSubclassDamagePercent",15); CROSSBOW_CHARGE_SPEED_I=percent(b,"preSubclassChargeSpeedPercent",20); MULTISHOT_DELAY_SECONDS=seconds(b,"multishotSecondShotDelaySeconds",0.5); MULTISHOT_COOLDOWN_SECONDS=seconds(b,"multishotCooldownSeconds",7); CROSSBOWMAN_DAMAGE=percent(b,"subclassDamagePercent",50); CROSSBOWMAN_DRAW_MOVEMENT_PERCENT=percent(b,"movementWhileDrawingPercent",-60); CROSSBOW_DAMAGE_II=percent(b,"exclusiveDamagePercent",25); CROSSBOW_CHARGE_SPEED_II=percent(b,"exclusiveChargeSpeedPercent",25);
        b.pop().push("longbowman");
        BOW_DAMAGE_I=percent(b,"preSubclassDamagePercent",15); BOW_HANDLING_SPEED=percent(b,"preSubclassChargeSpeedPercent",10); FULLY_CHARGED_MIN_MULTIPLIER=value(b,"fullyChargedMinimumDamageMultiplier",3,1,20); FULLY_CHARGED_MAX_MULTIPLIER=value(b,"fullyChargedMaximumDamageMultiplier",4,1,20); FULLY_CHARGED_DRAW_TIME_MULTIPLIER=value(b,"fullyChargedDrawTimeMultiplier",2,1,10); FULLY_CHARGED_READY_WINDOW_SECONDS=seconds(b,"fullyChargedReadyWindowSeconds",3); FULLY_CHARGED_MOVEMENT_PENALTY=percent(b,"fullyChargedMovementPercent",-50); FULLY_CHARGED_IMPROVED_MOVEMENT_PENALTY=percent(b,"improvedFullyChargedMovementPercent",-25); FULLY_CHARGED_COOLDOWN_SECONDS=seconds(b,"fullyChargedCooldownSeconds",10); LONGBOWMAN_DAMAGE=percent(b,"subclassBowDamagePercent",75); LONGBOWMAN_CHARGE_SPEED=percent(b,"normalBowChargeSpeedPercent",-50); LONGBOWMAN_DRAW_MOVEMENT=percent(b,"movementWhileDrawingPercent",-50); LONGBOW_DAMAGE_UPGRADE=percent(b,"exclusiveBowDamagePercent",35);
        b.pop().push("elementalArcher");
        ELEMENTAL_RANGED_DAMAGE_I=percent(b,"preSubclassRangedDamageIPercent",10); ELEMENTAL_RANGED_DAMAGE_II=percent(b,"preSubclassRangedDamageIIPercent",10); ELEMENTAL_SHOT_COOLDOWN_SECONDS=seconds(b,"elementalShotCooldownSeconds",10); ELEMENTAL_SHOT_FIRE_SECONDS=seconds(b,"elementalShotFireSeconds",5); ELEMENTAL_SHOT_SLOW_LEVEL=b.defineInRange("elementalShotSlownessLevel",5,1,10); ELEMENTAL_SHOT_SLOW_SECONDS=seconds(b,"elementalShotSlownessSeconds",2); FIRE_PASSIVE_SECONDS=seconds(b,"fireArrowBurnSeconds",5); FIRE_UPGRADED_SECONDS=seconds(b,"upgradedFireArrowBurnSeconds",8); FIRE_BONUS_DAMAGE=percent(b,"fireArrowBonusDamagePercent",20); ICE_PASSIVE_LEVEL=b.defineInRange("iceArrowSlownessLevel",3,1,10); ICE_UPGRADED_LEVEL=b.defineInRange("upgradedIceArrowSlownessLevel",5,1,10); ICE_PASSIVE_SECONDS=seconds(b,"iceArrowSlownessSeconds",0.5); ICE_UPGRADED_SECONDS=seconds(b,"upgradedIceArrowSlownessSeconds",1.5);
        b.pop().push("ranger");
        RANGER_RANGED_DAMAGE=percent(b,"preSubclassRangedDamagePercent",5); RANGER_PRE_MOVEMENT=percent(b,"preSubclassMovementSpeedPercent",5); RANGER_MOVEMENT=percent(b,"subclassMovementSpeedPercent",5); RANGER_FIRE_SPEED_PER_NODE=percent(b,"bowFireSpeedPerNodePercent",10); BACKSTEP_DAMAGE_PER_NODE=percent(b,"backstepDamagePerNodePercent",10); BACKSTEP_DISTANCE=value(b,"backstepDistanceBlocks",5,0,20); BACKSTEP_DISTANCE_PER_NODE=value(b,"backstepDistancePerNodeBlocks",1,0,10); BACKSTEP_UPGRADED_DISTANCE=value(b,"upgradedBackstepDistanceBlocks",7,0,30); BACKSTEP_UPDRAFT_VELOCITY=value(b,"backstepUpdraftVelocity",1.15,0.1,5.0); BACKSTEP_COOLDOWN_SECONDS=seconds(b,"backstepCooldownSeconds",6); BACKSTEP_RECAST_SECONDS=seconds(b,"backstepRecastWindowSeconds",1); ROOTS_RANGE=value(b,"naturesRootsRangeBlocks",16,1,64); ROOTS_CHANNEL_SECONDS=seconds(b,"naturesRootsMaximumChannelSeconds",5); ROOTS_TAIL_SECONDS=seconds(b,"naturesRootsTargetTailSeconds",0.5); ROOTS_COOLDOWN_SECONDS=seconds(b,"naturesRootsCooldownSeconds",15);
        b.pop().push("fighterPreNodes");
        FIGHTER_ROOT_GENERAL_DAMAGE=percent(b,"rootGeneralDamagePercent",10);FIGHTER_ROOT_FIST_DAMAGE=percent(b,"rootAdditionalFistDamagePercent",25);FIGHTER_MONK_PATH_MOVE=percent(b,"monkPathMovementPercent",10);FIGHTER_MONK_PATH_FIST=percent(b,"monkPathFistDamagePercent",50);FIGHTER_CHAMPION_PATH_DAMAGE=percent(b,"championPathGeneralDamagePercent",5);FIGHTER_CHAMPION_PATH_CHARGE=percent(b,"championPathMeleeChargeSpeedPercent",10);FIGHTER_DUELIST_PATH_DAMAGE=percent(b,"duelistPathGeneralDamagePercent",5);FIGHTER_DUELIST_PATH_CHARGE=percent(b,"duelistPathMeleeChargeSpeedPercent",10);
        b.pop().push("monk");
        MONK_MOVE=percent(b,"movementSpeedPercent",20);MONK_FIST=percent(b,"fistDamagePercent",900);MONK_FIST_KNOCKBACK_MULTIPLIER=value(b,"fistKnockbackMultiplier",0.15,0,1);PULL_RANGE=value(b,"pullRangeBlocks",6,1,32);PULL_COOLDOWN_SECONDS=seconds(b,"pullCooldownSeconds",5);PULL_STRENGTH=value(b,"pullStrength",1.15,0.1,5);PULL_MAX_SECONDS=seconds(b,"pullMaximumDurationSeconds",1.5);PULL_FIST_DAMAGE_MULTIPLIER=value(b,"pullFistDamageMultiplier",2.0,0.0,100.0);PULL_UPGRADED_RANGE=value(b,"upgradedPullRangeBlocks",9,1,48);PULL_UPGRADED_COOLDOWN_SECONDS=seconds(b,"upgradedPullCooldownSeconds",3.5);MONK_FIST_UPGRADE=percent(b,"fistDamageUpgradePercent",150);
        UPPERCUT_DAMAGE_PERCENT=percent(b,"uppercutExtraDamagePercent",50);
        UPPERCUT_RANGE=value(b,"uppercutRangeBlocks",3.25,1,8);
        UPPERCUT_HORIZONTAL_KNOCKBACK=value(b,"uppercutHorizontalKnockback",0.65,0,5);
        UPPERCUT_VERTICAL_KNOCKBACK=value(b,"uppercutVerticalKnockback",0.9,0,5);
        UPPERCUT_WINDUP_SECONDS=seconds(b,"uppercutWindupSeconds",0.2);
        UPPERCUT_ANIMATION_SECONDS=seconds(b,"uppercutAnimationSeconds",0.6);
        UPPERCUT_COOLDOWN_SECONDS=seconds(b,"uppercutCooldownSeconds",6);
        b.pop().push("champion");
        COMBO_COMPOUND_PERCENT=percent(b,"comboCompoundPercent",10);COMBO_WINDOW_SECONDS=seconds(b,"comboWindowSeconds",1);COMBO_WINDOW_I_SECONDS=seconds(b,"comboWindowISeconds",1.1);COMBO_WINDOW_II_SECONDS=seconds(b,"comboWindowIISeconds",1.2);CHAIN_READY_SECONDS=seconds(b,"chainReadySeconds",5);CHAIN_OPENING_PERCENT=percent(b,"chainOpeningBonusPercent",50);CHAIN_UPGRADED_OPENING_PERCENT=percent(b,"upgradedChainOpeningBonusPercent",60);CHAIN_WINDOW_SECONDS=seconds(b,"chainWindowSeconds",1);CHAIN_UPGRADED_WINDOW_SECONDS=seconds(b,"upgradedChainWindowSeconds",1.4);CHAIN_COOLDOWN_SECONDS=seconds(b,"chainCooldownSeconds",10);
        b.pop().push("duelist");
        DUELIST_DAMAGE=percent(b,"generalDamagePercent",10);DUELIST_DAMAGE_UPGRADE=percent(b,"generalDamageUpgradePercent",10);DUELIST_COUNTER_CHANCE=percent(b,"counterChancePercent",10);DUELIST_UPGRADED_COUNTER_CHANCE=percent(b,"upgradedCounterChancePercent",15);DISARM_RANGE=value(b,"disarmRangeBlocks",6,1,32);DISARM_DURATION_SECONDS=seconds(b,"disarmDurationSeconds",2);DISARM_UPGRADED_DURATION_SECONDS=seconds(b,"upgradedDisarmDurationSeconds",2.5);DISARM_HEALTH_RATIO=value(b,"disarmCurrentHealthRatio",1.5,0.1,20);DISARM_COOLDOWN_SECONDS=seconds(b,"disarmCooldownSeconds",10);DISARM_UPGRADED_COOLDOWN_SECONDS=seconds(b,"upgradedDisarmCooldownSeconds",7);
        b.pop().push("barbarian");
        BARBARIAN_AXE_DAMAGE=percent(b,"rootAxeDamagePercent",25);
        BARBARIAN_AXE_CHARGE_SPEED=percent(b,"rootAxeChargeSpeedPercent",20);
        b.pop().push("berserker");
        BERSERKER_MAX_HEALTH=value(b,"maximumHealthBonus",4,0,100);
        BERSERKER_HEALTH_I=value(b,"healthBonusAfterIronBloodI",6,0,100);
        BERSERKER_HEALTH_II=value(b,"healthBonusAfterIronBloodII",8,0,100);
        BERSERK_AXE_DAMAGE=percent(b,"berserkAxeDamagePercent",15);
        BERSERK_UPGRADED_AXE_DAMAGE=percent(b,"berserkAxeDamageAfterFrenzyI",25);
        BERSERK_MAXIMUM_AXE_DAMAGE=percent(b,"berserkAxeDamageAfterFrenzyII",35);
        BERSERK_MOVEMENT_SPEED=percent(b,"berserkMovementSpeedPercent",10);
        BERSERK_UPGRADED_MOVEMENT_SPEED=percent(b,"berserkMovementSpeedAfterRushI",15);
        BERSERK_MAXIMUM_MOVEMENT_SPEED=percent(b,"berserkMovementSpeedAfterRushII",20);
        BERSERK_LOW_HEALTH_ALL_DAMAGE=percent(b,"bloodiedFrenzyAllDamagePercent",20);
        BERSERK_LOW_HEALTH_MOVEMENT_SPEED=percent(b,"bloodiedFrenzyMovementSpeedPercent",20);
        BERSERK_AXE_CHARGE_SPEED=percent(b,"berserkAxeChargeSpeedPercent",15);
        BERSERK_UPGRADED_AXE_CHARGE_SPEED=percent(b,"berserkAxeChargeSpeedAfterUpgradePercent",25);
        BERSERK_TOGGLE_COOLDOWN_SECONDS=seconds(b,"toggleCooldownSeconds",5);
        BERSERK_MAX_DURATION_SECONDS=seconds(b,"maximumDurationSeconds",20);
        BERSERK_UPGRADED_DURATION_SECONDS=seconds(b,"maximumDurationAfterEnduringRageISeconds",25);
        BERSERK_MAXIMUM_DURATION_SECONDS=seconds(b,"maximumDurationAfterEnduringRageIISeconds",30);
        BERSERK_LIFESTEAL_PERCENT=percent(b,"lifestealPercent",5);
        BERSERK_UPGRADED_LIFESTEAL_PERCENT=percent(b,"lifestealAfterBloodFeastIPercent",7.5);
        BERSERK_MAXIMUM_LIFESTEAL_PERCENT=percent(b,"lifestealAfterBloodFeastIIPercent",10);
        BERSERK_BLEED_PERCENT=percent(b,"damageAddedToBleedPercent",50);
        BERSERK_INTERMEDIATE_BLEED_PERCENT=percent(b,"damageAddedToBleedAfterControlIPercent",42.5);
        BERSERK_REDUCED_BLEED_PERCENT=percent(b,"reducedDamageAddedToBleedPercent",35);
        BERSERK_BLEED_THRESHOLD=value(b,"highBleedThreshold",10,0,1000);
        BERSERK_BLEED_HIGH_DRAIN_PERCENT=percent(b,"highBleedDrainPercent",10);
        BERSERK_BLEED_LOW_DRAIN=value(b,"lowBleedDrainHealth",1,0,100);
        BERSERK_BLEED_INTERVAL_SECONDS=seconds(b,"bleedIntervalSeconds",0.25);
        BERSERK_COMBAT_LOCK_SECONDS=seconds(b,"combatLockSeconds",10);
        b.pop().push("executioner");
        EXECUTIONER_AXE_DAMAGE=percent(b,"subclassAxeDamagePercent",35);
        EXECUTIONER_LOW_HEALTH_DAMAGE=percent(b,"lowerHealthTargetDamagePercent",20);
        EXECUTIONER_UPGRADED_LOW_HEALTH_DAMAGE=percent(b,"upgradedLowerHealthTargetDamagePercent",30);
        EXECUTIONER_ATTACK_SPEED=percent(b,"axeAttackSpeedPercent",-10);
        EXECUTE_CHARGE_SECONDS=seconds(b,"executeChargeSeconds",2);
        EXECUTE_UPGRADED_CHARGE_SECONDS=seconds(b,"upgradedExecuteChargeSeconds",1.5);
        EXECUTE_MOVEMENT_PENALTY=percent(b,"executeMovementPercent",-50);
        EXECUTE_UPGRADED_MOVEMENT_PENALTY=percent(b,"upgradedExecuteMovementPercent",-30);
        EXECUTE_HEALTH_DAMAGE_PERCENT=percent(b,"executeMaximumHealthDamagePercent",25);
        EXECUTE_UPGRADED_HEALTH_DAMAGE_PERCENT=percent(b,"upgradedExecuteMaximumHealthDamagePercent",35);
        EXECUTE_KILL_THRESHOLD_PERCENT=percent(b,"executeInstantKillHealthPercent",10);
        EXECUTE_RANGE=value(b,"executeRangeBlocks",4,1,16);
        EXECUTE_COOLDOWN_SECONDS=seconds(b,"executeCooldownSeconds",12);
        b.pop().push("explorer");
        EXPLORER_WALL_CLIMB_SECONDS=seconds(b,"wallClimbDurationSeconds",2.5);
        EXPLORER_WALL_CLIMB_UPGRADED_SECONDS=seconds(b,"upgradedWallClimbDurationSeconds",4.0);
        EXPLORER_WALL_CLIMB_COOLDOWN_SECONDS=seconds(b,"wallClimbCooldownSeconds",5.0);
        EXPLORER_WALL_CLIMB_SPEED=value(b,"wallClimbSpeedBlocksPerTick",0.22,0.05,1.0);
        EXPLORER_LADDER_CLIMB_SPEED=value(b,"ladderClimbSpeedBlocksPerTick",0.32,0.05,1.0);
        EXPLORER_ZOOM_OUTLINE_RANGE=b.comment("Maximum distance at which Mob Finder outlines mobs through walls.")
                .defineInRange("mobFinderRangeBlocks",30,1,128);
        EXPLORER_MOB_FINDER_DURATION_SECONDS=seconds(b,"mobFinderMaximumDurationSeconds",30.0);
        EXPLORER_MOB_FINDER_COOLDOWN_SECONDS=seconds(b,"mobFinderCooldownSeconds",60.0);
        EXPLORER_STRUCTURE_SEARCH_RADIUS_CHUNKS=b.defineInRange("structureSearchRadiusChunks",32,1,100);
        EXPLORER_STRUCTURE_FIND_COOLDOWN_SECONDS=seconds(b,"structureFindCooldownSeconds",60.0);
        b.pop().push("shieldbearer");
        SHIELDBEARER_SHIELD_BLOCK_PERCENT=percent(b,"shieldBlockPercent",55.0);
        SHIELDBEARER_DAMAGE_REDUCTION_PERCENT=percent(b,"baseDamageReductionPercent",5.0);
        SHIELDBEARER_MAX_HEALTH=value(b,"maximumHealthBonus",15.0,0.0,100.0);
        SHIELDBEARER_BLOCKING_KNOCKBACK_REDUCTION_PERCENT=percent(b,"blockingKnockbackReductionPercent",50.0);
        b.push("tank");
        TANK_MAX_HEALTH=value(b,"maximumHealthBonus",10.0,0.0,100.0);
        TANK_UPGRADED_MAX_HEALTH=value(b,"upgradedMaximumHealthBonus",8.0,0.0,100.0);
        TANK_DAMAGE_REDUCTION_PERCENT=percent(b,"damageReductionPercent",5.0);
        TANK_UPGRADED_DAMAGE_REDUCTION_PERCENT=percent(b,"upgradedDamageReductionPercent",8.0);
        TANK_SHIELD_BLOCK_PERCENT=percent(b,"upgradedShieldBlockPercent",60.0);
        TANK_SHATTER_DAMAGE=value(b,"shatterDamage",8.0,0.0,1000.0);
        TANK_UPGRADED_SHATTER_DAMAGE=value(b,"upgradedShatterDamage",12.0,0.0,1000.0);
        TANK_SHATTER_RANGE=value(b,"shatterRangeBlocks",5.0,1.0,32.0);
        TANK_UPGRADED_SHATTER_RANGE=value(b,"upgradedShatterRangeBlocks",7.0,1.0,32.0);
        TANK_SHATTER_STUN_SECONDS=seconds(b,"shatterStunSeconds",2.0);
        TANK_UPGRADED_SHATTER_STUN_SECONDS=seconds(b,"upgradedShatterStunSeconds",3.5);
        TANK_SHATTER_COOLDOWN_SECONDS=seconds(b,"shatterCooldownSeconds",12.0);
        TANK_TAUNT_RANGE=value(b,"tauntRangeBlocks",24.0,1.0,64.0);
        TANK_UPGRADED_TAUNT_RANGE=value(b,"upgradedTauntRangeBlocks",32.0,1.0,64.0);
        TANK_TAUNT_DURATION_SECONDS=seconds(b,"tauntDurationSeconds",15.0);
        TANK_UPGRADED_TAUNT_DURATION_SECONDS=seconds(b,"upgradedTauntDurationSeconds",20.0);
        TANK_TAUNT_COOLDOWN_SECONDS=seconds(b,"tauntCooldownSeconds",25.0);
        b.pop().push("paladin");
        PALADIN_MAX_HEALTH=value(b,"maximumHealthBonus",14.0,0.0,100.0);
        PALADIN_UPGRADED_MAX_HEALTH=value(b,"upgradedMaximumHealthBonus",10.0,0.0,100.0);
        PALADIN_DAMAGE_REDUCTION_PERCENT=percent(b,"damageReductionPercent",10.0);
        PALADIN_UPGRADED_DAMAGE_REDUCTION_PERCENT=percent(b,"upgradedDamageReductionPercent",10.0);
        PALADIN_UNHOLY_DAMAGE_PERCENT=percent(b,"unholyDamageBonusPercent",25.0);
        PALADIN_HEAL_AMOUNT=value(b,"restorativeStrikeHealing",0.5,0.0,100.0);
        PALADIN_UPGRADED_HEAL_AMOUNT=value(b,"upgradedRestorativeStrikeHealing",1.0,0.0,100.0);
        PALADIN_HEAL_RADIUS=value(b,"restorativeStrikeRadiusBlocks",6.0,0.0,64.0);
        PALADIN_UPGRADED_HEAL_RADIUS=value(b,"upgradedRestorativeStrikeRadiusBlocks",10.0,0.0,64.0);
        SHIELDBASH_DISTANCE=value(b,"shieldbashDistanceBlocks",5.0,1.0,32.0);
        SHIELDBASH_UPGRADED_DISTANCE=value(b,"upgradedShieldbashDistanceBlocks",8.0,1.0,32.0);
        SHIELDBASH_DURATION_SECONDS=seconds(b,"shieldbashDurationSeconds",0.5);
        SHIELDBASH_DAMAGE_PERCENT=percent(b,"shieldbashNormalHitDamagePercent",100.0);
        SHIELDBASH_UPGRADED_DAMAGE_PERCENT=percent(b,"upgradedShieldbashNormalHitDamagePercent",140.0);
        SHIELDBASH_STUN_SECONDS=seconds(b,"shieldbashStunSeconds",1.5);
        SHIELDBASH_UPGRADED_STUN_SECONDS=seconds(b,"upgradedShieldbashStunSeconds",1.75);
        SHIELDBASH_COOLDOWN_SECONDS=seconds(b,"shieldbashCooldownSeconds",8.0);
        b.pop();
        b.pop().push("mage");
        MAGE_STAFF_DAMAGE=value(b,"staffArcaneBoltDamage",12,0,1000);
        MAGE_STAFF_RANGE=value(b,"staffArcaneBoltRangeBlocks",18,1,128);
        MAGE_STAFF_UPGRADED_RANGE=value(b,"arcaneReachStaffRangeBlocks",24,1,128);
        MAGE_STAFF_COOLDOWN_SECONDS=seconds(b,"staffArcaneBoltCooldownSeconds",1.2);
        MAGE_STAFF_QUICK_COOLDOWN_SECONDS=seconds(b,"quickFocusStaffCooldownSeconds",0.8);
        MAGE_STAFF_DAMAGE_PER_NODE=value(b,"arcaneBoltDamagePerNode",1.0,0.0,100.0);
        MAGE_STAFF_RANGE_PER_NODE=value(b,"arcaneBoltRangePerNodeBlocks",2.0,0.0,32.0);
        MAGE_STAFF_COOLDOWN_REDUCTION_PER_NODE=seconds(b,"arcaneBoltCooldownReductionPerNodeSeconds",0.1);
        b.pop().push("fireMage");
        FIRE_MAGE_MAGIC_DAMAGE=percent(b,"subclassMagicDamagePercent",15);
        FIRE_MAGE_BURN_SECONDS=seconds(b,"arcaneBoltBurnSeconds",1);
        FIREBALL_VOLLEY_DAMAGE=value(b,"fireballVolleyDamagePerBolt",5,0,1000);
        FIREBALL_VOLLEY_EXPLOSION_RADIUS=value(b,"fireballVolleyExplosionRadiusBlocks",2.75,0.5,12);
        FIREBALL_VOLLEY_COOLDOWN_SECONDS=seconds(b,"fireballVolleyCooldownSeconds",7);
        FLAME_RING_DAMAGE=value(b,"flameRingDamage",10,0,1000);
        FLAME_RING_RADIUS=value(b,"flameRingRadiusBlocks",6,1,32);
        FLAME_RING_TARGET_RANGE=value(b,"meteorTargetRangeBlocks",18,2,64);
        FLAME_RING_COOLDOWN_SECONDS=seconds(b,"flameRingCooldownSeconds",10);
        b.pop().push("iceMage");
        ICE_MAGE_MAGIC_DAMAGE=percent(b,"subclassMagicDamagePercent",10);
        ICE_MAGE_SLOW_SECONDS=seconds(b,"arcaneBoltSlowSeconds",2);
        ICE_LANCE_DAMAGE=value(b,"iceLanceDamage",12,0,1000);
        ICE_LANCE_RANGE=value(b,"hailpiercerRangeBlocks",18,3,64);
        ICE_LANCE_TRIANGLE_DEPTH=value(b,"hailpiercerTriangleDepthBlocks",5,2,16);
        ICE_LANCE_TRIANGLE_HALF_WIDTH=value(b,"hailpiercerTriangleHalfWidthBlocks",3,1,12);
        ICE_LANCE_FIELD_DURATION_SECONDS=seconds(b,"hailpiercerSlowFieldSeconds",4);
        ICE_LANCE_SLOW_AMPLIFIER=b.defineInRange("hailpiercerSlowAmplifier",0,0,10);
        ICE_LANCE_SIZE_PER_NODE_PERCENT=percent(b,"hailpiercerSizePerNodePercent",15);
        ICE_LANCE_SLOW_PER_NODE=b.defineInRange("hailpiercerSlowAmplifierPerNode",1,0,10);
        ICE_LANCE_HAILSTORM_DAMAGE=value(b,"hailpiercerHailstormDamagePerSecond",4.0,0.0,1000.0);
        ICE_LANCE_COOLDOWN_SECONDS=seconds(b,"iceLanceCooldownSeconds",6);
        FROST_NOVA_DAMAGE=value(b,"frostNovaDamage",8,0,1000);
        FROST_NOVA_RANGE=value(b,"cryoPrisonRangeBlocks",18,1,64);
        FROST_NOVA_DURATION_SECONDS=seconds(b,"frostNovaDurationSeconds",2);
        FROST_NOVA_SHARD_DAMAGE=value(b,"frostNovaShardDamage",6,0,1000);
        FROST_NOVA_DURATION_PER_NODE_SECONDS=seconds(b,"cryoPrisonDurationPerNodeSeconds",0.5);
        FROST_NOVA_SHARD_DAMAGE_PER_NODE=value(b,"cryoPrisonShardDamagePerNode",1.0,0.0,100.0);
        FROST_NOVA_COOLDOWN_SECONDS=seconds(b,"frostNovaCooldownSeconds",11);
        ICE_SHATTER_BONUS_PERCENT=percent(b,"shatterDamageBonusPercent",35);
        b.pop().push("poisonMage");
        POISON_MAGE_POISON_SECONDS=seconds(b,"arcaneBoltPoisonSeconds",4);
        VENOM_BOLT_DAMAGE=value(b,"venomBoltDamage",8,0,1000);
        VENOM_BOLT_RANGE=value(b,"venomBoltRangeBlocks",28,1,128);
        VENOM_BOLT_COOLDOWN_SECONDS=seconds(b,"venomBoltCooldownSeconds",5);
        TOXIC_CLOUD_DAMAGE=value(b,"toxicCloudDamagePerSecond",3,0,1000);
        TOXIC_CLOUD_RADIUS=value(b,"toxicCloudRadiusBlocks",5,1,32);
        TOXIC_CLOUD_DURATION_SECONDS=seconds(b,"toxicCloudDurationSeconds",8);
        TOXIC_CLOUD_COOLDOWN_SECONDS=seconds(b,"toxicCloudCooldownSeconds",14);
        b.pop().push("lightningMage");
        LIGHTNING_MAGE_MAGIC_DAMAGE=percent(b,"subclassMagicDamagePercent",20);
        CHAIN_LIGHTNING_DAMAGE=value(b,"chainLightningDamagePerTarget",9,0,1000);
        CHAIN_LIGHTNING_RANGE=value(b,"chainLightningJumpRangeBlocks",7,1,32);
        CHAIN_LIGHTNING_PROJECTILE_RANGE=value(b,"chainLightningProjectileRangeBlocks",24,1,128);
        CHAIN_LIGHTNING_PROJECTILE_SPEED=value(b,"chainLightningProjectileSpeedBlocksPerTick",1.2,0.1,4.0);
        CHAIN_LIGHTNING_COOLDOWN_SECONDS=seconds(b,"chainLightningCooldownSeconds",9);
        THUNDERSTEP_DAMAGE=value(b,"thunderstepImpactDamage",8,0,1000);
        THUNDERSTEP_RANGE=value(b,"thunderstepRangeBlocks",10,1,64);
        THUNDERSTEP_RADIUS=value(b,"thunderstepImpactRadiusBlocks",4,1,32);
        THUNDERSTEP_COOLDOWN_SECONDS=seconds(b,"thunderstepCooldownSeconds",10);
        b.pop().push("doctor");
        DOCTOR_HEALING_BONUS_PERCENT=percent(b,"subclassHealingBonusPercent",25);
        DOCTOR_MOVEMENT_SPEED_PERCENT=percent(b,"subclassMovementSpeedPercent",20);
        DOCTOR_HEAL_TARGET_HITBOX_EXPANSION=value(b,"staffHealTargetHitboxExpansionBlocks",1.25,0,8);
        HEALING_PULSE_HEALTH=value(b,"healingPulseHealth",8,0,1000);
        HEALING_PULSE_RADIUS=value(b,"healingPulseRadiusBlocks",7,1,64);
        HEALING_PULSE_COOLDOWN_SECONDS=seconds(b,"healingPulseCooldownSeconds",8);
        PURGE_DAMAGE=value(b,"purgeUndeadDamage",12,0,1000);
        PURGE_RADIUS=value(b,"purgeRadiusBlocks",7,1,64);
        PURGE_COOLDOWN_SECONDS=seconds(b,"purgeCooldownSeconds",12);
        ADRENALINE_DURATION_SECONDS=seconds(b,"adrenalineDurationSeconds",8);
        ADRENALINE_COOLDOWN_SECONDS=seconds(b,"adrenalineCooldownSeconds",18);
        FIELD_MEDIC_RADIUS_BONUS=value(b,"fieldMedicRadiusBonusBlocks",3,0,32);
        FIELD_MEDIC_COOLDOWN_REDUCTION_PERCENT=percent(b,"fieldMedicCooldownReductionPercent",25);
        b.pop().push("elementalInteractions");
        THERMAL_SHOCK_DAMAGE=value(b,"thermalShockDamage",4,0,1000);
        POISON_COMBUSTION_DAMAGE=value(b,"poisonCombustionDamage",3,0,1000);
        CONDUCTIVE_LIGHTNING_BONUS_PERCENT=percent(b,"conductiveLightningBonusPercent",25);
        ICE_MOB_FIRE_VULNERABILITY_PERCENT=percent(b,"iceMobFireVulnerabilityPercent",25);
        ICE_MOB_ICE_RESISTANCE_PERCENT=percent(b,"iceMobIceResistancePercent",50);
        UNDEAD_POISON_RESISTANCE_PERCENT=percent(b,"undeadPoisonResistancePercent",100);
        b.pop();SPEC = b.build();
    }

    private RpgBalanceConfig() {}
    private static ForgeConfigSpec.DoubleValue percent(ForgeConfigSpec.Builder b, String name, double value) { return b.comment("Percentage value.").defineInRange(name, value, -100.0, 1000.0); }
    private static ForgeConfigSpec.DoubleValue seconds(ForgeConfigSpec.Builder b, String name, double value) { return b.comment("Duration in seconds.").defineInRange(name, value, 0.0, 3600.0); }
    private static ForgeConfigSpec.DoubleValue value(ForgeConfigSpec.Builder b, String name, double value, double min, double max) { return b.defineInRange(name, value, min, max); }
    private static ForgeConfigSpec.DoubleValue multiplier(ForgeConfigSpec.Builder b, String name, double value) { return b.comment("Multiplier where 1.0 keeps the current value.").defineInRange(name, value, 0.0, 100.0); }
    private static ForgeConfigSpec.DoubleValue lootChance(ForgeConfigSpec.Builder b, String name, double value) { return b.comment("Percentage chance from 0 to 100.").defineInRange(name, value, 0.0, 100.0); }
    public static int ticks(ForgeConfigSpec.DoubleValue seconds) { return Math.max(0, (int)Math.round(seconds.get() * 20.0)); }
    public static int ticksValue(double seconds) { return Math.max(0, (int)Math.round(seconds * 20.0)); }
    public static int scaledNodeBonus(int value) {
        double multiplier = SPEC.isLoaded() ? NODE_BUFF_MULTIPLIER.get() : 1.0D;
        return (int) Math.round(value * multiplier);
    }
}
