package com.ollie.tierborne.playerclass;

import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Set;

public final class MagePlayerClass extends PlayerClass {
    public static final String ID = "mage";
    public static final String ROOT = "mage_root";
    public static final String ARCANE_POWER = "mage_arcane_power";
    public static final String ARCANE_POWER_II = "mage_arcane_power_2";
    public static final String ARCANE_POWER_III = "mage_arcane_power_3";
    public static final String ARCANE_POWER_IV = "mage_arcane_power_4";
    public static final String QUICK_FOCUS = "mage_quick_focus";
    public static final String QUICK_FOCUS_II = "mage_quick_focus_2";
    public static final String QUICK_FOCUS_III = "mage_quick_focus_3";
    public static final String QUICK_FOCUS_IV = "mage_quick_focus_4";
    public static final String ARCANE_REACH = "mage_arcane_reach";
    public static final String ARCANE_REACH_II = "mage_arcane_reach_2";
    public static final String ARCANE_REACH_III = "mage_arcane_reach_3";
    public static final String ARCANE_REACH_IV = "mage_arcane_reach_4";
    public static final String FIRE_PATH = "mage_path_fire";
    public static final String ICE_PATH = "mage_path_ice";
    public static final String POISON_PATH = "mage_path_poison";
    public static final String LIGHTNING_PATH = "mage_path_lightning";
    public static final String DOCTOR_PATH = "mage_path_doctor";

    public static final String FIRE_MAGE = "mage_subclass_fire";
    public static final String ARCANE_BURN_I = "fire_mage_arcane_burn_1";
    public static final String ARCANE_BURN_II = "fire_mage_arcane_burn_2";
    public static final String FIREBALL_VOLLEY = "fire_mage_fireball_volley";
    public static final String VOLLEY_MASTERY = "fire_mage_volley_mastery";
    public static final String FLAME_RING = "fire_mage_flame_ring";
    public static final String INFERNO_CORE = "fire_mage_inferno_core";
    public static final String VOLLEY_DAMAGE_I = "fire_mage_volley_damage_1";
    public static final String VOLLEY_DAMAGE_II = "fire_mage_volley_damage_2";
    public static final String VOLLEY_RECOVERY_I = "fire_mage_volley_recovery_1";
    public static final String VOLLEY_RECOVERY_II = "fire_mage_volley_recovery_2";
    public static final String METEOR_DAMAGE_I = "fire_mage_meteor_damage_1";
    public static final String METEOR_DAMAGE_II = "fire_mage_meteor_damage_2";
    public static final String METEOR_RECOVERY_I = "fire_mage_meteor_recovery_1";
    public static final String METEOR_RECOVERY_II = "fire_mage_meteor_recovery_2";

    public static final String ICE_MAGE = "mage_subclass_ice";
    public static final String ICE_LANCE = "ice_mage_ice_lance";
    public static final String PIERCING_LANCE = "ice_mage_piercing_lance";
    public static final String HAIL_SIZE_II = "ice_mage_hail_size_2";
    public static final String HAIL_SLOW_I = "ice_mage_hail_slow_1";
    public static final String HAIL_SLOW_II = "ice_mage_hail_slow_2";
    public static final String HAIL_STORM = "ice_mage_hail_storm";
    public static final String FROST_NOVA = "ice_mage_frost_nova";
    public static final String CRYO_DURATION_I = "ice_mage_cryo_duration_1";
    public static final String CRYO_DURATION_II = "ice_mage_cryo_duration_2";
    public static final String CRYO_DURATION_III = "ice_mage_cryo_duration_3";
    public static final String CRYO_SHARDS = "ice_mage_cryo_shards";
    public static final String CRYO_SHARD_DAMAGE_I = "ice_mage_cryo_shard_damage_1";
    public static final String CRYO_SHARD_DAMAGE_II = "ice_mage_cryo_shard_damage_2";
    public static final String SHATTER = "ice_mage_shatter";

    public static final String POISON_MAGE = "mage_subclass_poison";
    public static final String VENOM_BOLT = "poison_mage_venom_bolt";
    public static final String VIRULENT_VENOM = "poison_mage_virulent_venom";
    public static final String TOXIC_CLOUD = "poison_mage_toxic_cloud";
    public static final String PLAGUE_CLOUD = "poison_mage_plague_cloud";
    public static final String VENOM_DAMAGE_I = "poison_mage_venom_damage_1";
    public static final String VENOM_DAMAGE_II = "poison_mage_venom_damage_2";
    public static final String VENOM_RANGE_I = "poison_mage_venom_range_1";
    public static final String VENOM_RECOVERY_I = "poison_mage_venom_recovery_1";
    public static final String VENOM_RECOVERY_II = "poison_mage_venom_recovery_2";
    public static final String CLOUD_DAMAGE_I = "poison_mage_cloud_damage_1";
    public static final String CLOUD_DAMAGE_II = "poison_mage_cloud_damage_2";
    public static final String CLOUD_RECOVERY_I = "poison_mage_cloud_recovery_1";
    public static final String CLOUD_RECOVERY_II = "poison_mage_cloud_recovery_2";

    public static final String LIGHTNING_MAGE = "mage_subclass_lightning";
    public static final String CHAIN_LIGHTNING = "lightning_mage_chain_lightning";
    public static final String CONDUCTIVITY = "lightning_mage_conductivity";
    public static final String THUNDERSTEP = "lightning_mage_thunderstep";
    public static final String OVERCHARGE = "lightning_mage_overcharge";
    public static final String CHAIN_DAMAGE_I = "lightning_mage_chain_damage_1";
    public static final String CHAIN_DAMAGE_II = "lightning_mage_chain_damage_2";
    public static final String CHAIN_RECOVERY_I = "lightning_mage_chain_recovery_1";
    public static final String CHAIN_RECOVERY_II = "lightning_mage_chain_recovery_2";
    public static final String THUNDERSTEP_DAMAGE_I = "lightning_mage_thunderstep_damage_1";
    public static final String THUNDERSTEP_DAMAGE_II = "lightning_mage_thunderstep_damage_2";
    public static final String THUNDERSTEP_RECOVERY_I = "lightning_mage_thunderstep_recovery_1";
    public static final String THUNDERSTEP_RECOVERY_II = "lightning_mage_thunderstep_recovery_2";

    public static final String DOCTOR = "mage_subclass_doctor";
    public static final String HEALING_PULSE = "doctor_healing_pulse";
    public static final String TRIAGE = "doctor_triage";
    public static final String PURGE = "doctor_purge";
    public static final String ADRENALINE = "doctor_adrenaline";
    public static final String FIELD_MEDIC = "doctor_field_medic";
    public static final String PULSE_POWER_I = "doctor_pulse_power_1";
    public static final String PULSE_POWER_II = "doctor_pulse_power_2";
    public static final String PULSE_RECOVERY_I = "doctor_pulse_recovery_1";
    public static final String PULSE_RECOVERY_II = "doctor_pulse_recovery_2";
    public static final String PURGE_RECOVERY_I = "doctor_purge_recovery_1";
    public static final String PURGE_RECOVERY_II = "doctor_purge_recovery_2";
    public static final String ADRENALINE_DURATION_I = "doctor_adrenaline_duration_1";
    public static final String ADRENALINE_DURATION_II = "doctor_adrenaline_duration_2";
    public static final String ADRENALINE_RECOVERY_I = "doctor_adrenaline_recovery_1";
    public static final String ADRENALINE_RECOVERY_II = "doctor_adrenaline_recovery_2";

    private static final List<String> SUBCLASSES = List.of(
            FIRE_MAGE, ICE_MAGE, POISON_MAGE, LIGHTNING_MAGE, DOCTOR);
    private static final List<String> PATHS = List.of(
            FIRE_PATH, ICE_PATH, POISON_PATH, LIGHTNING_PATH, DOCTOR_PATH);

    private static final List<Skill> RAW_SKILLS = List.of(
            skill(ROOT, "Mage", "Wield a Mage Staff and cast a ranged Arcane Bolt with right click.", 0,
                    Items.BLAZE_ROD, 0, 0, List.of(), List.of(), true, null, SkillEffect.NONE),
            upgrade("mage_minor_power_1", "Arcane Study I", SkillBonusType.MAGIC_DAMAGE, 5,
                    Items.AMETHYST_SHARD, 8, -2, ROOT),
            upgrade("mage_minor_power_2", "Arcane Study II", SkillBonusType.MAGIC_DAMAGE, 5,
                    Items.AMETHYST_SHARD, 9, -2, "mage_minor_power_1"),
            upgrade("mage_minor_movement", "Casting Footwork", SkillBonusType.MOVEMENT_SPEED, 5,
                    Items.LEATHER_BOOTS, 8, 1, ROOT),
            upgrade("mage_minor_movement_2", "Casting Footwork II", SkillBonusType.MOVEMENT_SPEED, 5,
                    Items.LEATHER_BOOTS, 9, 1, "mage_minor_movement"),
            node(ARCANE_POWER, "Arcane Bolt Damage I", "Adds 1 Arcane Bolt damage.",
                    Items.AMETHYST_SHARD, -3, 0, ROOT),
            node(ARCANE_POWER_II, "Arcane Bolt Damage II", "Adds 1 Arcane Bolt damage.",
                    Items.AMETHYST_SHARD, -4, 0, ARCANE_POWER),
            node(ARCANE_POWER_III, "Arcane Bolt Damage III", "Adds 1 Arcane Bolt damage.",
                    Items.AMETHYST_SHARD, -5, 0, ARCANE_POWER_II),
            node(ARCANE_POWER_IV, "Arcane Bolt Damage IV", "Adds 1 Arcane Bolt damage.",
                    Items.AMETHYST_SHARD, -6, 0, ARCANE_POWER_III),
            node(QUICK_FOCUS, "Quick Focus I", "Reduces Arcane Bolt's cooldown by 0.1 seconds.",
                    Items.CLOCK, 0, 1, ROOT),
            node(QUICK_FOCUS_II, "Quick Focus II", "Reduces Arcane Bolt's cooldown by 0.1 seconds.",
                    Items.CLOCK, 0, 2, QUICK_FOCUS),
            node(QUICK_FOCUS_III, "Quick Focus III", "Reduces Arcane Bolt's cooldown by 0.1 seconds.",
                    Items.CLOCK, 0, 3, QUICK_FOCUS_II),
            node(QUICK_FOCUS_IV, "Quick Focus IV", "Reduces Arcane Bolt's cooldown by 0.1 seconds.",
                    Items.CLOCK, 0, 4, QUICK_FOCUS_III),
            node(ARCANE_REACH, "Arcane Reach I", "Adds 2 blocks of Arcane Bolt range.",
                    Items.SPYGLASS, 3, 0, ROOT),
            node(ARCANE_REACH_II, "Arcane Reach II", "Adds 2 blocks of Arcane Bolt range.",
                    Items.SPYGLASS, 4, 0, ARCANE_REACH),
            node(ARCANE_REACH_III, "Arcane Reach III", "Adds 2 blocks of Arcane Bolt range.",
                    Items.SPYGLASS, 5, 0, ARCANE_REACH_II),
            node(ARCANE_REACH_IV, "Arcane Reach IV", "Adds 2 blocks of Arcane Bolt range.",
                    Items.SPYGLASS, 6, 0, ARCANE_REACH_III),

            path(FIRE_PATH, "Fire Attunement", "Adds 1 Arcane Bolt damage and begins the Fire Mage path.",
                    Items.BLAZE_POWDER, 0, -1),
            subclass(FIRE_MAGE, "Fire Mage", "Gain 15% magic damage and ignite targets struck by Arcane Bolt.",
                    Items.FIRE_CHARGE, -1, -2, FIRE_PATH),
            node(ARCANE_BURN_I, "Arcane Burn I", "Extends Arcane Bolt ignition by 0.5 seconds.",
                    Items.BLAZE_POWDER, 0, -2, FIRE_MAGE),
            node(ARCANE_BURN_II, "Arcane Burn II", "Extends Arcane Bolt ignition by another 0.5 seconds.",
                    Items.BLAZE_POWDER, 1, -2, ARCANE_BURN_I),
            alt(FIREBALL_VOLLEY, "Blazing Barrage", "Conjure fire circles and launch animated explosive fireballs.",
                    Items.FIRE_CHARGE, -2, -3, FIRE_MAGE),
            major(VOLLEY_MASTERY, "Volley Mastery", "Adds two fireballs to Blazing Barrage.",
                    Items.BLAZE_POWDER, -2, -4, List.of(FIREBALL_VOLLEY)),
            node(VOLLEY_DAMAGE_I, "Barrage Power I", "Adds 5% Blazing Barrage damage.",
                    Items.BLAZE_POWDER, -3, -4, FIREBALL_VOLLEY),
            node(VOLLEY_DAMAGE_II, "Barrage Power II", "Adds another 5% Blazing Barrage damage.",
                    Items.BLAZE_POWDER, -4, -4, VOLLEY_DAMAGE_I),
            node(VOLLEY_RECOVERY_I, "Barrage Recovery I", "Reduces Blazing Barrage cooldown by 0.5 seconds.",
                    Items.CLOCK, -3, -3, FIREBALL_VOLLEY),
            node(VOLLEY_RECOVERY_II, "Barrage Recovery II", "Reduces Blazing Barrage cooldown by another 0.5 seconds.",
                    Items.CLOCK, -4, -3, VOLLEY_RECOVERY_I),
            alt(FLAME_RING, "Meteor of Doom", "Mark the crosshair location, then detonate a meteor there after its charge.",
                    Items.MAGMA_CREAM, -1, -3, FIRE_MAGE),
            major(INFERNO_CORE, "Inferno Core", "Increases Meteor of Doom's radius and burn duration.",
                    Items.LAVA_BUCKET, -1, -4, List.of(FLAME_RING)),
            node(METEOR_DAMAGE_I, "Meteor Power I", "Adds 5% Meteor of Doom damage.",
                    Items.MAGMA_CREAM, -2, -5, FLAME_RING),
            node(METEOR_DAMAGE_II, "Meteor Power II", "Adds another 5% Meteor of Doom damage.",
                    Items.MAGMA_CREAM, -3, -6, METEOR_DAMAGE_I),
            node(METEOR_RECOVERY_I, "Meteor Recovery I", "Reduces Meteor of Doom cooldown by 0.5 seconds.",
                    Items.CLOCK, 0, -3, FLAME_RING),
            node(METEOR_RECOVERY_II, "Meteor Recovery II", "Reduces Meteor of Doom cooldown by another 0.5 seconds.",
                    Items.CLOCK, 1, -3, METEOR_RECOVERY_I),

            path(ICE_PATH, "Ice Attunement", "Adds 1 Arcane Bolt damage and begins the Ice Mage path.",
                    Items.SNOWBALL, 0, -1),
            subclass(ICE_MAGE, "Ice Mage", "Gain 10% magic damage; Arcane Bolt slows enemies and you resist freezing.",
                    Items.PACKED_ICE, 1, -2, ICE_PATH),
            alt(ICE_LANCE, "Hailpiercer", "Fire an ice shot that creates a triangular slowing field.",
                    Items.BLUE_ICE, 1, -3, ICE_MAGE),
            node(PIERCING_LANCE, "Expanding Hail I", "Increases Hailpiercer's triangle size by 12.5%.",
                    Items.SPECTRAL_ARROW, 0, -4, ICE_LANCE),
            node(HAIL_SIZE_II, "Expanding Hail II", "Increases Hailpiercer's triangle size by another 12.5%.",
                    Items.SPECTRAL_ARROW, -1, -5, PIERCING_LANCE),
            node(HAIL_SLOW_I, "Deep Chill I", "Raises Hailpiercer's Slowness strength by one level.",
                    Items.PACKED_ICE, 1, -4, ICE_LANCE),
            node(HAIL_SLOW_II, "Deep Chill II", "Raises Hailpiercer's Slowness strength by one level.",
                    Items.BLUE_ICE, 1, -5, HAIL_SLOW_I),
            major(HAIL_STORM, "Hailstorm", "Snow falls throughout Hailpiercer's triangle and repeatedly damages enemies inside.",
                    Items.SNOW_BLOCK, 0, -6, List.of(HAIL_SIZE_II, HAIL_SLOW_II)),
            alt(FROST_NOVA, "Cryo Prison", "Launch a zero-knockback ice shot that cages one enemy for 2 seconds.",
                    Items.SNOWBALL, 3, -3, ICE_MAGE),
            node(CRYO_DURATION_I, "Lingering Prison I", "Extends Cryo Prison by 0.5 seconds.",
                    Items.CLOCK, 3, -4, FROST_NOVA),
            node(CRYO_DURATION_II, "Lingering Prison II", "Extends Cryo Prison by another 0.5 seconds.",
                    Items.CLOCK, 3, -5, CRYO_DURATION_I),
            node(CRYO_DURATION_III, "Lingering Prison III", "Extends Cryo Prison by another 0.5 seconds.",
                    Items.CLOCK, 3, -6, CRYO_DURATION_II),
            major(CRYO_SHARDS, "Fracturing Prison", "Cryo Prison releases radial ice shards when it breaks.",
                    Items.PRISMARINE_SHARD, 4, -4, List.of(FROST_NOVA)),
            node(CRYO_SHARD_DAMAGE_I, "Sharper Shards I", "Adds 1 damage to Cryo Prison shards.",
                    Items.PRISMARINE_CRYSTALS, 4, -5, CRYO_SHARDS),
            node(CRYO_SHARD_DAMAGE_II, "Sharper Shards II", "Adds another 1 damage to Cryo Prison shards.",
                    Items.PRISMARINE_CRYSTALS, 4, -6, CRYO_SHARD_DAMAGE_I),
            node(SHATTER, "Shatter", "Frost spells deal bonus damage to already slowed targets.",
                    Items.PRISMARINE_CRYSTALS, 2, -4, FROST_NOVA),

            path(POISON_PATH, "Poison Attunement", "Reduces Arcane Bolt cooldown and begins the Poison Mage path.",
                    Items.SPIDER_EYE, 1, 1),
            subclass(POISON_MAGE, "Poison Mage", "Arcane Bolt poisons enemies struck by it.",
                    Items.SPIDER_EYE, 2, 2, POISON_PATH),
            alt(VENOM_BOLT, "Venom Bolt", "Strike a distant target with concentrated venom.",
                    Items.FERMENTED_SPIDER_EYE, 2, 3, POISON_MAGE),
            node(VIRULENT_VENOM, "Virulent Venom", "Raises Venom Bolt's poison potency and duration.",
                    Items.POISONOUS_POTATO, 2, 4, VENOM_BOLT),
            node(VENOM_DAMAGE_I, "Venom Power I", "Adds 5% Venom Bolt damage.", Items.SPIDER_EYE, 1, 4, VENOM_BOLT),
            node(VENOM_DAMAGE_II, "Venom Power II", "Adds another 5% Venom Bolt damage.", Items.SPIDER_EYE, 0, 5, VENOM_DAMAGE_I),
            node(VENOM_RANGE_I, "Venom Reach", "Adds 5% Venom Bolt range.", Items.SPYGLASS, 1, 5, VENOM_BOLT),
            node(VENOM_RECOVERY_I, "Venom Recovery I", "Reduces Venom Bolt cooldown by 0.5 seconds.", Items.CLOCK, 2, 5, VENOM_BOLT),
            node(VENOM_RECOVERY_II, "Venom Recovery II", "Reduces Venom Bolt cooldown by another 0.5 seconds.", Items.CLOCK, 3, 5, VENOM_RECOVERY_I),
            alt(TOXIC_CLOUD, "Toxic Cloud", "Create a lingering poisonous cloud at the targeted location.",
                    Items.SLIME_BALL, 3, 3, POISON_MAGE),
            major(PLAGUE_CLOUD, "Plague Cloud", "Increases Toxic Cloud radius and duration.",
                    Items.MOSS_BLOCK, 3, 4, List.of(TOXIC_CLOUD)),
            node(CLOUD_DAMAGE_I, "Toxic Cloud Power I", "Adds 5% Toxic Cloud damage.", Items.SLIME_BALL, 4, 4, TOXIC_CLOUD),
            node(CLOUD_DAMAGE_II, "Toxic Cloud Power II", "Adds another 5% Toxic Cloud damage.", Items.SLIME_BALL, 5, 4, CLOUD_DAMAGE_I),
            node(CLOUD_RECOVERY_I, "Toxic Recovery I", "Reduces Toxic Cloud cooldown by 0.5 seconds.", Items.CLOCK, 4, 3, TOXIC_CLOUD),
            node(CLOUD_RECOVERY_II, "Toxic Recovery II", "Reduces Toxic Cloud cooldown by another 0.5 seconds.", Items.CLOCK, 5, 3, CLOUD_RECOVERY_I),

            path(LIGHTNING_PATH, "Lightning Attunement", "Reduces Arcane Bolt cooldown and begins the Lightning Mage path.",
                    Items.COPPER_INGOT, 0, 5),
            subclass(LIGHTNING_MAGE, "Lightning Mage", "Gain 20% magic damage and Arcane Bolt jumps to a nearby enemy.",
                    Items.LIGHTNING_ROD, 0, 7, LIGHTNING_PATH),
            alt(CHAIN_LIGHTNING, "Chain Lightning", "Electrocute a target, then leap between nearby enemies.",
                    Items.COPPER_INGOT, -1, 8, LIGHTNING_MAGE),
            major(CONDUCTIVITY, "Conductivity", "Adds two Chain Lightning jumps and increases its search range.",
                    Items.COPPER_BLOCK, -2, 9, List.of(CHAIN_LIGHTNING)),
            node(CHAIN_DAMAGE_I, "Chain Power I", "Adds 5% Chain Lightning damage.", Items.COPPER_INGOT, -1, 10, CHAIN_LIGHTNING),
            node(CHAIN_DAMAGE_II, "Chain Power II", "Adds another 5% Chain Lightning damage.", Items.COPPER_INGOT, -2, 10, CHAIN_DAMAGE_I),
            node(CHAIN_RECOVERY_I, "Chain Recovery I", "Reduces Chain Lightning cooldown by 0.5 seconds.", Items.CLOCK, -1, 11, CHAIN_LIGHTNING),
            node(CHAIN_RECOVERY_II, "Chain Recovery II", "Reduces Chain Lightning cooldown by another 0.5 seconds.", Items.CLOCK, -2, 11, CHAIN_RECOVERY_I),
            alt(THUNDERSTEP, "Thunderstep", "Teleport toward the crosshair and shock enemies at both ends.",
                    Items.ENDER_PEARL, 1, 8, LIGHTNING_MAGE),
            major(OVERCHARGE, "Overcharge", "Increases Thunderstep range and impact damage.",
                    Items.GLOWSTONE_DUST, 0, 9, List.of(THUNDERSTEP)),
            node(THUNDERSTEP_DAMAGE_I, "Thunderstep Power I", "Adds 5% Thunderstep damage.", Items.GLOWSTONE_DUST, 1, 9, THUNDERSTEP),
            node(THUNDERSTEP_DAMAGE_II, "Thunderstep Power II", "Adds another 5% Thunderstep damage.", Items.GLOWSTONE_DUST, 2, 9, THUNDERSTEP_DAMAGE_I),
            node(THUNDERSTEP_RECOVERY_I, "Thunderstep Recovery I", "Reduces Thunderstep cooldown by 0.5 seconds.", Items.CLOCK, 1, 10, THUNDERSTEP),
            node(THUNDERSTEP_RECOVERY_II, "Thunderstep Recovery II", "Reduces Thunderstep cooldown by another 0.5 seconds.", Items.CLOCK, 2, 10, THUNDERSTEP_RECOVERY_I),

            path(DOCTOR_PATH, "Medical Training", "Reduces Arcane Bolt cooldown and begins the Healer path.",
                    Items.GOLDEN_CARROT, -1, 1),
            subclass(DOCTOR, "Healer", "Arcane Bolt becomes a healing ray; Healer healing spells restore 25% more health.",
                    Items.GOLDEN_CARROT, -1, 2, DOCTOR_PATH),
            alt(HEALING_PULSE, "Healing Pulse", "Instantly heal yourself and nearby players.",
                    Items.GLISTERING_MELON_SLICE, -2, 3, DOCTOR),
            node(TRIAGE, "Triage", "Healing Pulse heals more and prioritises badly wounded allies.",
                    Items.GOLDEN_APPLE, -3, 4, HEALING_PULSE),
            node(PULSE_POWER_I, "Healing Pulse I", "Adds 5% Healing Pulse healing.", Items.GLISTERING_MELON_SLICE, -4, 4, HEALING_PULSE),
            node(PULSE_POWER_II, "Healing Pulse II", "Adds another 5% Healing Pulse healing.", Items.GLISTERING_MELON_SLICE, -5, 4, PULSE_POWER_I),
            node(PULSE_RECOVERY_I, "Pulse Recovery I", "Reduces Healing Pulse cooldown by 0.5 seconds.", Items.CLOCK, -4, 3, HEALING_PULSE),
            node(PULSE_RECOVERY_II, "Pulse Recovery II", "Reduces Healing Pulse cooldown by another 0.5 seconds.", Items.CLOCK, -5, 3, PULSE_RECOVERY_I),
            alt(PURGE, "Purge", "Cleanse harmful effects from nearby players and damage nearby undead.",
                    Items.MILK_BUCKET, -2, 2, DOCTOR),
            node(PURGE_RECOVERY_I, "Purge Recovery I", "Reduces Purge cooldown by 0.5 seconds.", Items.CLOCK, -4, 2, PURGE),
            node(PURGE_RECOVERY_II, "Purge Recovery II", "Reduces Purge cooldown by another 0.5 seconds.", Items.CLOCK, -5, 2, PURGE_RECOVERY_I),
            alt(ADRENALINE, "Adrenaline", "Grant nearby players regeneration, speed, and damage resistance.",
                    Items.SUGAR, -2, 1, DOCTOR),
            node(ADRENALINE_DURATION_I, "Adrenaline Duration I", "Extends Adrenaline by 0.5 seconds.", Items.CLOCK, -4, 1, ADRENALINE),
            node(ADRENALINE_DURATION_II, "Adrenaline Duration II", "Extends Adrenaline by another 0.5 seconds.", Items.CLOCK, -5, 1, ADRENALINE_DURATION_I),
            node(ADRENALINE_RECOVERY_I, "Adrenaline Recovery I", "Reduces Adrenaline cooldown by 0.5 seconds.", Items.CLOCK, -4, -1, ADRENALINE),
            node(ADRENALINE_RECOVERY_II, "Adrenaline Recovery II", "Reduces Adrenaline cooldown by another 0.5 seconds.", Items.CLOCK, -5, -1, ADRENALINE_RECOVERY_I),
            major(FIELD_MEDIC, "Field Medic", "Increases Healer spell radius and reduces all Healer cooldowns.",
                    Items.TOTEM_OF_UNDYING, -3, 2, List.of(PURGE, ADRENALINE))
    );

    private static final List<Skill> SKILLS = RAW_SKILLS.stream()
            .map(MagePlayerClass::layoutBranch)
            .toList();

    public MagePlayerClass() {
        super(ID, "Mage", "A spellcaster who specialises in fire, ice, poison, lightning, or medicine.",
                texture("mage"), ModItems.MAGE_STAFF.get(),
                List.of("Fire Mage", "Ice Mage", "Poison Mage", "Lightning Mage", "Healer"));
    }

    @Override
    public List<Skill> skills() {
        return SKILLS;
    }

    public Skill selectedSubclass(Set<String> skills) {
        return SKILLS.stream().filter(skill -> skill.effect() == SkillEffect.CLASS_SUBCLASS
                && SUBCLASSES.contains(skill.id()) && skills.contains(skill.id())).findFirst().orElse(null);
    }

    private static Skill layoutBranch(Skill skill) {
        int xOffset = 0;
        int yOffset = 0;
        String id = skill.id();
        if (id.equals(FIRE_PATH) || id.equals(FIRE_MAGE) || id.startsWith("fire_mage_")) {
            xOffset = -8;
            yOffset = -3;
        } else if (id.equals(ICE_PATH) || id.equals(ICE_MAGE) || id.startsWith("ice_mage_")) {
            xOffset = 8;
            yOffset = -3;
        } else if (id.equals(POISON_PATH) || id.equals(POISON_MAGE) || id.startsWith("poison_mage_")) {
            xOffset = 8;
            yOffset = 4;
        } else if (id.equals(DOCTOR_PATH) || id.equals(DOCTOR) || id.startsWith("doctor_")) {
            xOffset = -8;
            yOffset = 4;
        } else if (id.equals(LIGHTNING_PATH) || id.equals(LIGHTNING_MAGE)
                || id.startsWith("lightning_mage_")) {
            yOffset = 7;
        }
        if (xOffset == 0 && yOffset == 0) return skill;
        return new Skill(skill.id(), skill.displayName(), skill.nodeLabel(), skill.description(),
                skill.cost(), skill.icon(), skill.nodeIcon(), skill.treeColumn() + xOffset,
                skill.treeRow() + yOffset, skill.prerequisites(), skill.mutuallyExclusiveWith(),
                skill.automaticallyUnlocked(), skill.upgrade(), skill.effect());
    }

    private static Skill subclass(String id, String name, String description, Item icon,
                                  int x, int y, String prerequisite) {
        return skill(id, name, description + " Choosing it permanently excludes the other Mage subclasses.",
                2, icon, x, y, List.of(prerequisite),
                SUBCLASSES.stream().filter(other -> !other.equals(id)).toList(), false, null,
                SkillEffect.CLASS_SUBCLASS);
    }

    private static Skill path(String id, String name, String description, Item icon, int x, int y) {
        return skill(id, name, description, 1, icon, x, y, List.of(ROOT),
                PATHS.stream().filter(other -> !other.equals(id)).toList(), false, null,
                SkillEffect.NONE);
    }

    private static Skill alt(String id, String name, String description, Item icon,
                             int x, int y, String prerequisite) {
        return skill(id, name, "Alternate Attack: " + description, 1, icon, x, y,
                List.of(prerequisite), List.of(), false, null, SkillEffect.ALTERNATE_ATTACK);
    }

    private static Skill node(String id, String name, String description, Item icon,
                              int x, int y, String prerequisite) {
        return node(id, name, description, icon, x, y, List.of(prerequisite));
    }

    private static Skill node(String id, String name, String description, Item icon,
                              int x, int y, List<String> prerequisites) {
        return skill(id, name, description, 1, icon, x, y, prerequisites, List.of(),
                false, null, SkillEffect.NONE);
    }

    private static Skill major(String id, String name, String description, Item icon,
                               int x, int y, List<String> prerequisites) {
        return skill(id, name, description, 2, icon, x, y, prerequisites, List.of(),
                false, null, SkillEffect.NONE);
    }

    private static Skill upgrade(String id, String name, SkillBonusType type, int amount,
                                 Item icon, int x, int y, String prerequisite) {
        return skill(id, name, "Adds " + amount + "% " + type.displayName() + ".", 1,
                icon, x, y, List.of(prerequisite), List.of(), false,
                new SkillUpgrade(type, amount), SkillEffect.NONE);
    }

    private static Skill skill(String id, String name, String description, int cost, Item item,
                               int x, int y, List<String> prerequisites, List<String> exclusions,
                               boolean automatic, SkillUpgrade upgrade, SkillEffect effect) {
        return new Skill(id, name, name.substring(0, 1), description, cost, texture(id),
                SkillIcon.item(item), x, y, prerequisites, exclusions, automatic, upgrade, effect);
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(Tierborne.MOD_ID, "textures/gui/icons/mage_" + name + ".png");
    }
}
