package com.ollie.tierborne.playerclass;

import com.ollie.tierborne.Tierborne;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Set;

public final class ShieldbearerPlayerClass extends PlayerClass {
    public static final String ID = "shieldbearer";
    public static final String ROOT = "shieldbearer_root";
    public static final String STEADFAST_SHIELD = "shieldbearer_steadfast_shield";

    public static final String TANK = "shieldbearer_subclass_tank";
    public static final String TANK_SHIELD_BLOCK = "tank_shield_block";
    public static final String SHATTER = "tank_shatter";
    public static final String SHATTER_DAMAGE = "tank_shatter_damage";
    public static final String SHATTER_DAMAGE_II = "tank_shatter_damage_2";
    public static final String SHATTER_RANGE = "tank_shatter_range";
    public static final String SHATTER_RANGE_II = "tank_shatter_range_2";
    public static final String STUN_TIME = "tank_stun_time";
    public static final String STUN_TIME_II = "tank_stun_time_2";
    public static final String SHATTER_RECOVERY_I = "tank_shatter_recovery_1";
    public static final String SHATTER_RECOVERY_II = "tank_shatter_recovery_2";
    public static final String TAUNT = "tank_taunt";
    public static final String TAUNT_RANGE = "tank_taunt_range";
    public static final String TAUNT_RANGE_II = "tank_taunt_range_2";
    public static final String TAUNT_DURATION = "tank_taunt_duration";
    public static final String TAUNT_DURATION_II = "tank_taunt_duration_2";
    public static final String TAUNT_RECOVERY_I = "tank_taunt_recovery_1";
    public static final String TAUNT_RECOVERY_II = "tank_taunt_recovery_2";
    public static final String TANK_MAX_HEALTH = "tank_max_health";
    public static final String TANK_DAMAGE_REDUCTION = "tank_damage_reduction";

    public static final String PALADIN = "shieldbearer_subclass_paladin";
    public static final String SHIELDBASH = "paladin_shieldbash";
    public static final String BETTER_HEAL = "paladin_better_heal";
    public static final String BETTER_HEAL_II = "paladin_better_heal_2";
    public static final String BETTER_HEAL_RADIUS = "paladin_better_heal_radius";
    public static final String BETTER_HEAL_RADIUS_II = "paladin_better_heal_radius_2";
    public static final String PALADIN_MAX_HEALTH = "paladin_max_health";
    public static final String PALADIN_DAMAGE_REDUCTION = "paladin_damage_reduction";
    public static final String SHIELDBASH_DISTANCE = "paladin_shieldbash_distance";
    public static final String SHIELDBASH_DISTANCE_II = "paladin_shieldbash_distance_2";
    public static final String SHIELDBASH_DAMAGE = "paladin_shieldbash_damage";
    public static final String SHIELDBASH_DAMAGE_II = "paladin_shieldbash_damage_2";
    public static final String SHIELDBASH_STUN = "paladin_shieldbash_stun";
    public static final String SHIELDBASH_STUN_II = "paladin_shieldbash_stun_2";
    public static final String SHIELDBASH_AREA = "paladin_shieldbash_area";
    public static final String SHIELDBASH_RECOVERY_I = "paladin_shieldbash_recovery_1";
    public static final String SHIELDBASH_RECOVERY_II = "paladin_shieldbash_recovery_2";

    private static final List<String> SUBCLASSES = List.of(TANK, PALADIN);
    private static final List<Skill> SKILLS = List.of(
            skill(ROOT, "Shieldbearer", "Gain 15 maximum health, damage resistance, improved shield blocking, and natural regeneration at half hunger.", 0, Items.SHIELD,
                    0, 0, List.of(), List.of(), true, SkillEffect.NONE),
            upgrade("shieldbearer_minor_damage", "Measured Force", SkillBonusType.SWORD_DAMAGE, 5,
                    Items.IRON_SWORD, 8, 0, ROOT),
            upgrade("shieldbearer_minor_speed", "Armoured Footwork", SkillBonusType.MOVEMENT_SPEED, 5,
                    Items.LEATHER_BOOTS, 9, 0, "shieldbearer_minor_damage"),
            upgrade("shieldbearer_minor_recovery", "Ready Guard", SkillBonusType.MELEE_CHARGE_SPEED, 5,
                    Items.SUGAR, 8, 1, ROOT),
            upgrade("shieldbearer_minor_damage_2", "Measured Force II", SkillBonusType.SWORD_DAMAGE, 5,
                    Items.IRON_SWORD, 9, 1, "shieldbearer_minor_recovery"),
            node(STEADFAST_SHIELD, "Steadfast Shield", "Reduces knockback while actively shielding.",
                    Items.SHIELD, 0, -2, ROOT),

            subclass(TANK, "Tank", "Gain maximum health and an additional 5% damage reduction.", Items.IRON_CHESTPLATE,
                    -3, -2),
            node(TANK_SHIELD_BLOCK, "Reinforced Guard", "Further improves shield blocking.",
                    Items.SHIELD, -3, -3, TANK),
            alt(SHATTER, "Shatter", "Slam a shield down, damaging and stunning nearby non-party entities.",
                    Items.ANVIL, -5, -4, TANK_SHIELD_BLOCK),
            node(SHATTER_DAMAGE, "Shatter Damage I", "Increases Shatter damage.",
                    Items.IRON_AXE, -6, -5, SHATTER),
            node(SHATTER_DAMAGE_II, "Shatter Damage II", "Adds another 5% Shatter damage.",
                    Items.IRON_AXE, -7, -5, SHATTER_DAMAGE),
            node(SHATTER_RANGE, "Shatter Range I", "Increases Shatter radius.",
                    Items.COMPASS, -5, -6, SHATTER_DAMAGE),
            node(SHATTER_RANGE_II, "Shatter Range II", "Adds another 5% Shatter radius.",
                    Items.COMPASS, -6, -6, SHATTER_RANGE),
            node(STUN_TIME, "Shatter Stun I", "Increases Shatter stun duration.",
                    Items.CLOCK, -6, -7, SHATTER_RANGE),
            node(STUN_TIME_II, "Shatter Stun II", "Extends Shatter stun by another 0.5 seconds.",
                    Items.CLOCK, -7, -7, STUN_TIME),
            node(SHATTER_RECOVERY_I, "Shatter Recovery I", "Reduces Shatter cooldown by 0.5 seconds.",
                    Items.CLOCK, -5, -8, SHATTER_RANGE),
            node(SHATTER_RECOVERY_II, "Shatter Recovery II", "Reduces Shatter cooldown by another 0.5 seconds.",
                    Items.CLOCK, -6, -9, SHATTER_RECOVERY_I),
            alt(TAUNT, "Taunt", "Force nearby hostile mobs to target you for a limited time.",
                    Items.GOAT_HORN, -1, -4, TANK_SHIELD_BLOCK),
            node(TAUNT_RANGE, "Taunt Range I", "Increases Taunt acquisition range.",
                    Items.SPYGLASS, 0, -5, TAUNT),
            node(TAUNT_RANGE_II, "Taunt Range II", "Adds another 5% Taunt range.",
                    Items.SPYGLASS, 1, -5, TAUNT_RANGE),
            node(TAUNT_DURATION, "Taunt Duration I", "Increases Taunt duration.",
                    Items.CLOCK, -1, -6, TAUNT_RANGE),
            node(TAUNT_DURATION_II, "Taunt Duration II", "Extends Taunt by another 0.5 seconds.",
                    Items.CLOCK, 0, -6, TAUNT_DURATION),
            node(TAUNT_RECOVERY_I, "Taunt Recovery I", "Reduces Taunt cooldown by 0.5 seconds.",
                    Items.CLOCK, 1, -7, TAUNT_DURATION),
            node(TAUNT_RECOVERY_II, "Taunt Recovery II", "Reduces Taunt cooldown by another 0.5 seconds.",
                    Items.CLOCK, 2, -7, TAUNT_RECOVERY_I),
            node(TANK_MAX_HEALTH, "Bulwark", "Further increases Tank maximum health.",
                    Items.GOLDEN_APPLE, -4, -8, STUN_TIME),
            node(TANK_DAMAGE_REDUCTION, "Unbreakable", "Further increases Tank damage reduction.",
                    Items.NETHERITE_CHESTPLATE, -2, -8, TAUNT_DURATION),

            subclass(PALADIN, "Paladin", "Gain higher health and an additional 10% damage reduction, damage unholy enemies more, and heal nearby party members when attacks land.",
                    Items.GOLDEN_CHESTPLATE, 3, 2),
            alt(SHIELDBASH, "Shieldbash", "Charge forward behind a shield, damaging and stunning targets you hit.",
                    Items.SHIELD, 3, 3, PALADIN),
            node(BETTER_HEAL, "Restorative Strikes I", "Increases healing caused by successful hits.",
                    Items.GLISTERING_MELON_SLICE, 1, 4, PALADIN),
            node(BETTER_HEAL_II, "Restorative Strikes II", "Adds another 5% hit healing.",
                    Items.GLISTERING_MELON_SLICE, 0, 4, BETTER_HEAL),
            node(BETTER_HEAL_RADIUS, "Wider Grace I", "Increases Restorative Strikes' party-healing radius.",
                    Items.HEART_OF_THE_SEA, 1, 5, BETTER_HEAL),
            node(BETTER_HEAL_RADIUS_II, "Wider Grace II", "Adds another 5% healing radius.",
                    Items.HEART_OF_THE_SEA, 0, 5, BETTER_HEAL_RADIUS),
            node(PALADIN_MAX_HEALTH, "Sacred Vitality", "Further increases Paladin maximum health.",
                    Items.GOLDEN_APPLE, 2, 6, BETTER_HEAL_RADIUS),
            node(PALADIN_DAMAGE_REDUCTION, "Sacred Armour", "Further increases Paladin damage reduction.",
                    Items.DIAMOND_CHESTPLATE, 3, 7, PALADIN_MAX_HEALTH),
            node(SHIELDBASH_DISTANCE, "Long Charge I", "Increases Shieldbash travel distance.",
                    Items.SUGAR, 5, 4, SHIELDBASH),
            node(SHIELDBASH_DISTANCE_II, "Long Charge II", "Adds another 5% Shieldbash distance.",
                    Items.SUGAR, 6, 4, SHIELDBASH_DISTANCE),
            node(SHIELDBASH_DAMAGE, "Crushing Charge I", "Increases Shieldbash damage.",
                    Items.IRON_AXE, 5, 5, SHIELDBASH_DISTANCE),
            node(SHIELDBASH_DAMAGE_II, "Crushing Charge II", "Adds another 5% Shieldbash damage.",
                    Items.IRON_AXE, 6, 5, SHIELDBASH_DAMAGE),
            node(SHIELDBASH_STUN, "Staggering Charge I", "Increases Shieldbash stun duration.",
                    Items.CLOCK, 6, 6, SHIELDBASH_DAMAGE),
            node(SHIELDBASH_STUN_II, "Staggering Charge II", "Extends Shieldbash stun by another 0.5 seconds.",
                    Items.CLOCK, 7, 6, SHIELDBASH_STUN),
            node(SHIELDBASH_AREA, "Sweeping Bash", "Slightly increases Shieldbash's impact area.",
                    Items.HEART_OF_THE_SEA, 7, 5, SHIELDBASH_DAMAGE),
            node(SHIELDBASH_RECOVERY_I, "Shieldbash Recovery I", "Reduces Shieldbash cooldown by 0.5 seconds.",
                    Items.CLOCK, 5, 7, SHIELDBASH_DAMAGE),
            node(SHIELDBASH_RECOVERY_II, "Shieldbash Recovery II", "Reduces Shieldbash cooldown by another 0.5 seconds.",
                    Items.CLOCK, 6, 8, SHIELDBASH_RECOVERY_I)
    );

    public ShieldbearerPlayerClass() {
        super(ID, "Shieldbearer", "A shield specialist who becomes either a controlling Tank or a restorative Paladin.",
                texture("shieldbearer"), Items.SHIELD, List.of("Tank", "Paladin"));
    }

    @Override
    public List<Skill> skills() {
        return SKILLS;
    }

    public Skill selectedSubclass(Set<String> skills) {
        return SKILLS.stream().filter(skill -> SUBCLASSES.contains(skill.id()) && skills.contains(skill.id()))
                .findFirst().orElse(null);
    }

    private static Skill subclass(String id, String name, String description, Item icon, int x, int y) {
        return skill(id, name, description, 2, icon, x, y, List.of(ROOT),
                SUBCLASSES.stream().filter(other -> !other.equals(id)).toList(), false, SkillEffect.CLASS_SUBCLASS);
    }

    private static Skill alt(String id, String name, String description, Item icon, int x, int y, String prerequisite) {
        return skill(id, name, "Alternate Attack: " + description, 1, icon, x, y,
                List.of(prerequisite), List.of(), false, SkillEffect.ALTERNATE_ATTACK);
    }

    private static Skill node(String id, String name, String description, Item icon, int x, int y, String prerequisite) {
        return skill(id, name, description, 1, icon, x, y, List.of(prerequisite), List.of(), false, SkillEffect.NONE);
    }

    private static Skill upgrade(String id, String name, SkillBonusType type, int amount, Item icon,
                                 int x, int y, String prerequisite) {
        return new Skill(id, name, "+" + amount + "%", "Adds " + amount + "% " + type.displayName() + ".",
                1, texture(id), SkillIcon.item(icon), x, y, List.of(prerequisite), List.of(), false,
                new SkillUpgrade(type, amount), SkillEffect.NONE);
    }

    private static Skill skill(String id, String name, String description, int cost, Item icon, int x, int y,
                               List<String> prerequisites, List<String> exclusions, boolean automatic, SkillEffect effect) {
        return new Skill(id, name, name.substring(0, 1), description, cost, texture(id), SkillIcon.item(icon),
                x, y, prerequisites, exclusions, automatic, null, effect);
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(Tierborne.MOD_ID, "textures/gui/icons/shieldbearer_" + name + ".png");
    }
}
