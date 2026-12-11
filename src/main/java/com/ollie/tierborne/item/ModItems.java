package com.ollie.tierborne.item;

import com.ollie.tierborne.Tierborne;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.common.ForgeSpawnEggItem;
import com.ollie.tierborne.entity.ModEntities;
import com.ollie.tierborne.registry.ModBlocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModItems {
    public static final CreativeModeTab TIERBORNE_TAB = new CreativeModeTab("tierborne") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Items.IRON_CHESTPLATE);
        }
    };

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Tierborne.MOD_ID);

    private static final List<RegistryObject<Item>> ARMOR_ITEMS = new ArrayList<>();
    private static final List<RegistryObject<Item>> PROGRESSION_WEAPONS = new ArrayList<>();

    public static final RegistryObject<Item> SILVER_INGOT = registerBasicItem("silver_ingot");
    public static final RegistryObject<Item> RUNIC_INGOT = registerBasicItem("runic_ingot");
    public static final RegistryObject<Item> STEEL_INGOT = registerBasicItem("steel_ingot");
    public static final RegistryObject<Item> TUNGSTEN_INGOT = registerBasicItem("tungsten_ingot");
    public static final RegistryObject<Item> MITHRIL_INGOT = registerBasicItem("mithril_ingot");
    public static final RegistryObject<Item> URU_INGOT = registerBasicItem("uru_ingot");
    public static final RegistryObject<Item> ORICHALCUM_INGOT = registerBasicItem("orichalcum_ingot");
    public static final RegistryObject<Item> ADAMANTITE_INGOT = registerBasicItem("adamantite_ingot");
    public static final RegistryObject<Item> RAW_SILVER = registerBasicItem("raw_silver");
    public static final RegistryObject<Item> RAW_URU = registerBasicItem("raw_uru");
    public static final RegistryObject<Item> RAW_STEEL = registerBasicItem("raw_steel");
    public static final RegistryObject<Item> RAW_TUNGSTEN = registerBasicItem("raw_tungsten");
    public static final RegistryObject<Item> RAW_MITHRIL = registerBasicItem("raw_mithril");
    public static final RegistryObject<Item> RAW_RUNIC = registerBasicItem("raw_runic");
    public static final RegistryObject<Item> RAW_ORICHALCUM = registerBasicItem("raw_orichalcum");
    public static final RegistryObject<Item> RAW_ADAMANTITE = registerBasicItem("raw_adamantite");

    public static final RegistryObject<Item> ORC_ELITE_AXE = ITEMS.register("orc_elite_axe",
            () -> new AxeItem(Tiers.IRON, 6.5F, -3.1F,
                    new Item.Properties().tab(TIERBORNE_TAB)));
    public static final RegistryObject<Item> ORC_AXE = ITEMS.register("orc_axe",
            () -> new AxeItem(Tiers.STONE, 5.0F, -3.1F,
                    new Item.Properties().tab(TIERBORNE_TAB)));
    public static final RegistryObject<Item> ORC_LORD_HAMMER = ITEMS.register("orc_lord_hammer",
            () -> new AxeItem(Tiers.DIAMOND, 10.0F, -3.6F,
                    new Item.Properties().tab(TIERBORNE_TAB).stacksTo(1)));
    public static final RegistryObject<Item> ORC_BOW = ITEMS.register("orc_bow",
            () -> new OrcBowItem(new Item.Properties().tab(TIERBORNE_TAB).durability(512)));
    public static final RegistryObject<Item> SHAMANIC_ROBE = ITEMS.register("shamanic_robe",
            () -> new ShamanicRobeItem(new Item.Properties().tab(TIERBORNE_TAB)));
    public static final RegistryObject<Item> ORC_HEART = ITEMS.register("orc_heart",
            () -> new OrcHeartItem(new Item.Properties().tab(TIERBORNE_TAB).rarity(net.minecraft.world.item.Rarity.RARE)
                    .stacksTo(1)));
    public static final RegistryObject<Item> ORCISH_ALTAR_CORE = ITEMS.register("orcish_altar_core",
            () -> new BlockItem(ModBlocks.ORCISH_ALTAR_CORE.get(),
                    new Item.Properties().tab(TIERBORNE_TAB)));
    public static final RegistryObject<Item> TOWN_HALL = ITEMS.register("town_hall",
            () -> new BlockItem(ModBlocks.TOWN_HALL.get(), new Item.Properties().tab(TIERBORNE_TAB)));
    public static final RegistryObject<Item> RULERS_STAFF = ITEMS.register("rulers_staff",
            () -> new Item(new Item.Properties().stacksTo(1)) {
                @Override
                public boolean isFoil(ItemStack stack) {
                    return true;
                }
            });
    public static final RegistryObject<Item> KINGDOM_PLOT_TOOL = ITEMS.register("kingdom_plot_tool",
            () -> new KingdomPlotToolItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DUNGEON_MARKER_WAND = ITEMS.register("dungeon_marker_wand",
            () -> new DungeonMarkerWandItem(new Item.Properties().tab(TIERBORNE_TAB).stacksTo(1)));
    public static final RegistryObject<Item> MAGE_STAFF = ITEMS.register("mage_staff",
            () -> new MageStaffItem(new Item.Properties().tab(TIERBORNE_TAB).stacksTo(1).durability(768)));

    public static final RegistryObject<Item> DUNE_REVENANT_SPAWN_EGG = registerSpawnEgg(
            "dune_revenant_spawn_egg", () -> ModEntities.DUNE_REVENANT.get(), 0x75634A, 0x8CC6A3);
    public static final RegistryObject<Item> FROSTBOUND_ARCHER_SPAWN_EGG = registerSpawnEgg(
            "frostbound_archer_spawn_egg", () -> ModEntities.FROSTBOUND_ARCHER.get(), 0xA6BEC8, 0x354A56);
    public static final RegistryObject<Item> RUNEBOUND_COLOSSUS_SPAWN_EGG = registerSpawnEgg(
            "runebound_colossus_spawn_egg", () -> ModEntities.RUNEBOUND_COLOSSUS.get(), 0x292B2F, 0xB33C2E);
    public static final RegistryObject<Item> ABYSSAL_WATCHER_SPAWN_EGG = registerSpawnEgg(
            "abyssal_watcher_spawn_egg", () -> ModEntities.ABYSSAL_WATCHER.get(), 0x87957F, 0x266B70);
    public static final RegistryObject<Item> GOOFY_GOBLIN_SPAWN_EGG = registerSpawnEgg(
            "goofy_goblin_spawn_egg", () -> ModEntities.GOOFY_GOBLIN.get(), 0x4D9991, 0x302936);
    public static final RegistryObject<Item> FROSTMITE_SPAWN_EGG = registerSpawnEgg(
            "frostmite_spawn_egg", () -> ModEntities.FROSTMITE.get(), 0x8EBFD1, 0xD8F5FF);
    public static final RegistryObject<Item> FROZEN_BLAZE_SPAWN_EGG = registerSpawnEgg(
            "frozen_blaze_spawn_egg", () -> ModEntities.FROZEN_BLAZE.get(), 0x8DD7F2, 0xE9FFFF);
    public static final RegistryObject<Item> GNUT_SPAWN_EGG = registerSpawnEgg(
            "gnut_spawn_egg", () -> ModEntities.GNUT.get(), 0xB8DDE5, 0x6D91A5);
    public static final RegistryObject<Item> ICE_WITCH_SPAWN_EGG = registerSpawnEgg(
            "ice_witch_spawn_egg", () -> ModEntities.ICE_WITCH.get(), 0x395A82, 0xBDEBFF);
    public static final RegistryObject<Item> ICEOLOGER_SPAWN_EGG = registerSpawnEgg(
            "iceologer_spawn_egg", () -> ModEntities.ICEOLOGER.get(), 0x789DB8, 0xD8F4FF);
    public static final RegistryObject<Item> SNOWBALL_SPIRIT_SPAWN_EGG = registerSpawnEgg(
            "snowball_spirit_spawn_egg", () -> ModEntities.SNOWBALL_SPIRIT.get(), 0xEAFBFF, 0x81C9EA);
    public static final RegistryObject<Item> UNDEAD_ICE_WARRIOR_SPAWN_EGG = registerSpawnEgg(
            "undead_ice_warrior_spawn_egg", () -> ModEntities.UNDEAD_ICE_WARRIOR.get(), 0x344B62, 0xA7DCEB);
    public static final RegistryObject<Item> TARTARUS_YETI_SPAWN_EGG = registerSpawnEgg(
            "tartarus_yeti_spawn_egg", () -> ModEntities.TARTARUS_YETI.get(), 0xDDEFF2, 0x5B83A0);
    public static final RegistryObject<Item> ICE_KNIGHT_MINION_SHIELD_SPAWN_EGG = registerSpawnEgg(
            "ice_knight_minion_shield_spawn_egg", () -> ModEntities.ICE_KNIGHT_MINION_SHIELD.get(), 0x8BBAD2, 0x314D77);
    public static final RegistryObject<Item> ICE_KNIGHT_MINION_SPEAR_SPAWN_EGG = registerSpawnEgg(
            "ice_knight_minion_spear_spawn_egg", () -> ModEntities.ICE_KNIGHT_MINION_SPEAR.get(), 0x8BBAD2, 0x567C9E);
    public static final RegistryObject<Item> ICE_KNIGHT_MINION_SWORD_SPAWN_EGG = registerSpawnEgg(
            "ice_knight_minion_sword_spawn_egg", () -> ModEntities.ICE_KNIGHT_MINION_SWORD.get(), 0x8BBAD2, 0xB7E9F7);
    public static final RegistryObject<Item> ICE_KNIGHT_SPAWN_EGG = registerSpawnEgg(
            "ice_knight_spawn_egg", () -> ModEntities.ICE_KNIGHT.get(), 0x25436A, 0xB9EFFF);

    public static final RegistryObject<Item> COPPER_UPGRADE_TEMPLATE = registerBasicItem("copper_upgrade_template");
    /** Retained only so existing worlds can load old stacks; Chainmail is no longer a progression tier. */
    public static final RegistryObject<Item> CHAINMAIL_UPGRADE_TEMPLATE = ITEMS.register("chainmail_upgrade_template",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> IRON_UPGRADE_TEMPLATE = registerBasicItem("iron_upgrade_template");
    public static final RegistryObject<Item> SILVER_UPGRADE_TEMPLATE = registerBasicItem("silver_upgrade_template");
    public static final RegistryObject<Item> RUNIC_UPGRADE_TEMPLATE = registerBasicItem("runic_upgrade_template");
    public static final RegistryObject<Item> STEEL_UPGRADE_TEMPLATE = registerBasicItem("steel_upgrade_template");
    public static final RegistryObject<Item> TUNGSTEN_UPGRADE_TEMPLATE = registerBasicItem("tungsten_upgrade_template");
    public static final RegistryObject<Item> MITHRIL_UPGRADE_TEMPLATE = registerBasicItem("mithril_upgrade_template");
    public static final RegistryObject<Item> URU_UPGRADE_TEMPLATE = registerBasicItem("uru_upgrade_template");
    public static final RegistryObject<Item> ORICHALCUM_UPGRADE_TEMPLATE = registerBasicItem("orichalcum_upgrade_template");
    public static final RegistryObject<Item> ADAMANTITE_UPGRADE_TEMPLATE = registerBasicItem("adamantite_upgrade_template");

    public static final RegistryObject<Item> SILVER_ORE = registerBlockItem("silver_ore", ModBlocks.SILVER_ORE);
    public static final RegistryObject<Item> DEEPSLATE_SILVER_ORE = registerBlockItem("deepslate_silver_ore", ModBlocks.DEEPSLATE_SILVER_ORE);
    public static final RegistryObject<Item> RUNIC_ORE = registerBlockItem("runic_ore", ModBlocks.RUNIC_ORE);
    public static final RegistryObject<Item> DEEPSLATE_RUNIC_ORE = registerBlockItem("deepslate_runic_ore", ModBlocks.DEEPSLATE_RUNIC_ORE);
    public static final RegistryObject<Item> STEEL_ORE = registerBlockItem("steel_ore", ModBlocks.STEEL_ORE);
    public static final RegistryObject<Item> DEEPSLATE_STEEL_ORE = registerBlockItem("deepslate_steel_ore", ModBlocks.DEEPSLATE_STEEL_ORE);
    public static final RegistryObject<Item> TUNGSTEN_ORE = registerBlockItem("tungsten_ore", ModBlocks.TUNGSTEN_ORE);
    public static final RegistryObject<Item> DEEPSLATE_TUNGSTEN_ORE = registerBlockItem("deepslate_tungsten_ore", ModBlocks.DEEPSLATE_TUNGSTEN_ORE);
    public static final RegistryObject<Item> MITHRIL_ORE = registerBlockItem("mithril_ore", ModBlocks.MITHRIL_ORE);
    public static final RegistryObject<Item> DEEPSLATE_MITHRIL_ORE = registerBlockItem("deepslate_mithril_ore", ModBlocks.DEEPSLATE_MITHRIL_ORE);
    public static final RegistryObject<Item> URU_ORE = registerBlockItem("uru_ore", ModBlocks.URU_ORE);
    public static final RegistryObject<Item> DEEPSLATE_URU_ORE = registerBlockItem("deepslate_uru_ore", ModBlocks.DEEPSLATE_URU_ORE);
    public static final RegistryObject<Item> ORICHALCUM_ORE = registerBlockItem("orichalcum_ore", ModBlocks.ORICHALCUM_ORE);
    public static final RegistryObject<Item> DEEPSLATE_ORICHALCUM_ORE = registerBlockItem("deepslate_orichalcum_ore", ModBlocks.DEEPSLATE_ORICHALCUM_ORE);
    public static final RegistryObject<Item> ADAMANTITE_ORE = registerBlockItem("adamantite_ore", ModBlocks.ADAMANTITE_ORE);
    public static final RegistryObject<Item> DEEPSLATE_ADAMANTITE_ORE = registerBlockItem("deepslate_adamantite_ore", ModBlocks.DEEPSLATE_ADAMANTITE_ORE);

    static {
        for (ModToolMaterial material : ModToolMaterial.values()) {
            registerToolSet(material);
        }
        for (WeaponUpgradeMaterial material : WeaponUpgradeMaterial.values()) {
            registerProgressionWeapons(material);
        }

        registerArmorSet("copper", ModArmorMaterial.COPPER);

        registerArmorSet("silver", ModArmorMaterial.SILVER);
        registerArmorSet("uru", ModArmorMaterial.URU);
        registerArmorSet("steel", ModArmorMaterial.STEEL);
        registerArmorSet("tungsten", ModArmorMaterial.TUNGSTEN);

        registerArmorSet("mithril", ModArmorMaterial.MITHRIL);
        registerArmorSet("runic", ModArmorMaterial.RUNIC);
        registerArmorSet("orichalcum", ModArmorMaterial.ORICHALCUM);
        registerArmorSet("adamantite", ModArmorMaterial.ADAMANTITE);
    }

    private ModItems() {}

    public static List<RegistryObject<Item>> armorItems() {
        return Collections.unmodifiableList(ARMOR_ITEMS);
    }

    public static List<RegistryObject<Item>> progressionWeapons() {
        return Collections.unmodifiableList(PROGRESSION_WEAPONS);
    }

    private static void registerProgressionWeapons(WeaponUpgradeMaterial material) {
        String name = material.materialName();
        PROGRESSION_WEAPONS.add(ITEMS.register(name + "_bow", () -> new TierborneBowItem(material,
                new Item.Properties().tab(TIERBORNE_TAB).durability(material.durability()))));
        PROGRESSION_WEAPONS.add(ITEMS.register(name + "_mage_staff", () -> new MageStaffItem(material,
                new Item.Properties().tab(TIERBORNE_TAB).stacksTo(1).durability(material.durability()))));
    }

    private static void registerToolSet(ModToolMaterial material) {
        String name = material.materialName();
        ITEMS.register(name + "_sword", () -> new TierborneSwordItem(material, toolProperties()));
        ITEMS.register(name + "_pickaxe", () -> new PickaxeItem(material, 1, -2.8F, toolProperties()));
        ITEMS.register(name + "_axe", () -> new AxeItem(material,
                material == ModToolMaterial.COPPER ? 6.5F : 6.0F, -3.1F, toolProperties()));
        ITEMS.register(name + "_shovel", () -> new ShovelItem(material, 1.5F, -3.0F, toolProperties()));
        ITEMS.register(name + "_hoe", () -> new HoeItem(material, -1, -1.0F, toolProperties()));
    }

    private static Item.Properties toolProperties() {
        return new Item.Properties().tab(TIERBORNE_TAB);
    }

    private static void registerArmorSet(String materialName, ModArmorMaterial material) {
        registerArmorPiece(materialName + "_helmet", material, EquipmentSlot.HEAD);
        registerArmorPiece(materialName + "_chestplate", material, EquipmentSlot.CHEST);
        registerArmorPiece(materialName + "_leggings", material, EquipmentSlot.LEGS);
        registerArmorPiece(materialName + "_boots", material, EquipmentSlot.FEET);
    }

    private static void registerArmorPiece(String name, ModArmorMaterial material, EquipmentSlot slot) {
        ARMOR_ITEMS.add(ITEMS.register(name, () -> new TierborneArmorItem(material, slot,
                new Item.Properties().tab(TIERBORNE_TAB))));
    }

    private static RegistryObject<Item> registerBlockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().tab(TIERBORNE_TAB)));
    }

    private static RegistryObject<Item> registerBasicItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().tab(TIERBORNE_TAB)));
    }

    private static RegistryObject<Item> registerSpawnEgg(String name,
            java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> entityType,
            int primaryColor, int secondaryColor) {
        return ITEMS.register(name, () -> new ForgeSpawnEggItem(entityType, primaryColor, secondaryColor,
                new Item.Properties().tab(TIERBORNE_TAB)));
    }
}
