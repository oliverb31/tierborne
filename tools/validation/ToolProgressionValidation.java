package com.ollie.tierborne.validation;

import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.data.PlayerProgress;
import com.ollie.tierborne.item.ModToolMaterial;
import com.ollie.tierborne.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.List;
import java.util.Set;

/** Only compiled by tools.init.gradle; never included in the released mod. */
@Mod.EventBusSubscriber(modid = Tierborne.MOD_ID)
public final class ToolProgressionValidation {
    private static final Map<String, String[]> PATTERNS = Map.of(
            "sword", new String[]{"M", "M", "S"},
            "pickaxe", new String[]{"MMM", " S ", " S "},
            "axe", new String[]{"MM", "MS", " S"},
            "shovel", new String[]{"M", "S", "S"},
            "hoe", new String[]{"MM", " S", " S"});

    private ToolProgressionValidation() {
    }

    @SubscribeEvent
    public static void validate(ServerStartedEvent event) throws IOException {
        ServerLevel level = event.getServer().overworld();
        int checked = 0;
        for (ModToolMaterial material : ModToolMaterial.values()) {
            String metal = material.materialName();
            Item ingot = item((material == ModToolMaterial.COPPER ? "minecraft:" : "tierborne:") + metal + "_ingot");
            for (Map.Entry<String, String[]> entry : PATTERNS.entrySet()) {
                String id = "tierborne:" + metal + "_" + entry.getKey();
                Item tool = item(id);
                require(tool instanceof TieredItem, id + " is not a tool");
                ItemStack stack = new ItemStack(tool);
                require(stack.getMaxDamage() == material.getUses(), id + " durability");
                require(tool.isValidRepairItem(stack, new ItemStack(ingot)), id + " repair ingredient");
                require(tool.getEnchantmentValue() == 0, id + " enchantability");
                require(tool.getDefaultAttributeModifiers(EquipmentSlot.MAINHAND).keySet().equals(
                        Set.of(Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED)), id + " unexpected buff");
                require(tool.getDefaultAttributeModifiers(EquipmentSlot.OFFHAND).isEmpty(), id + " offhand buff");
                CraftingContainer crafting = new CraftingContainer(new AbstractContainerMenu(null, 0) {
                    @Override
                    public ItemStack quickMoveStack(Player player, int slot) {
                        return ItemStack.EMPTY;
                    }

                    @Override
                    public boolean stillValid(Player player) {
                        return true;
                    }
                }, 3, 3);
                String[] pattern = entry.getValue();
                for (int row = 0; row < pattern.length; row++) {
                    for (int column = 0; column < pattern[row].length(); column++) {
                        char symbol = pattern[row].charAt(column);
                        if (symbol != ' ') {
                            crafting.setItem(row * 3 + column,
                                    new ItemStack(symbol == 'M' ? ingot : Items.STICK));
                        }
                    }
                }
                var craftingRecipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, crafting, level);
                require(craftingRecipe.isEmpty() || !craftingRecipe.get().assemble(crafting).is(tool),
                        id + " must not be craftable from ingots");
                validateToolUpgrade(level, material, entry.getKey(), tool, ingot);
                if (entry.getKey().equals("pickaxe")) {
                    boolean advanced = material.progressionTier() >= 5;
                    require(stack.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()) == advanced,
                            id + " obsidian harvest tier");
                    require(stack.getDestroySpeed(Blocks.STONE.defaultBlockState()) == material.getSpeed(),
                            id + " mining speed");
                    for (String ore : new String[]{"uru", "runic"}) {
                        for (String prefix : new String[]{"", "deepslate_"}) {
                            var block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(
                                    "tierborne:" + prefix + ore + "_ore"));
                            require(block != null && stack.isCorrectToolForDrops(block.defaultBlockState())
                                    == (material.progressionTier() >= (ore.equals("uru") ? 4 : 5)),
                                    id + " ore harvest: " + prefix + ore);
                        }
                    }
                }
                checked++;
            }
        }
        require(new ItemStack(Items.IRON_PICKAXE).isCorrectToolForDrops(ForgeRegistries.BLOCKS.getValue(
                new ResourceLocation("tierborne:deepslate_uru_ore")).defaultBlockState()), "Uru must be tier 4");
        require(!new ItemStack(Items.IRON_PICKAXE).isCorrectToolForDrops(ForgeRegistries.BLOCKS.getValue(
                new ResourceLocation("tierborne:deepslate_runic_ore")).defaultBlockState()), "Runic must be tier 5");
        validateVanillaToolCrafting(level);
        validateIronToolUpgrades(level);
        validateEarlyArmor(level);
        validateRawOres(level);
        validateProgression();
        String result = "PASS: " + checked + " custom tools and 50 strict smithing upgrades; 8 early armor recipes and 4 tier-3 armor upgrades; "
                + "16 ore drops and Silk Touch drops; 8 raw materials with smelting and blasting; progression XP values, "
                + "formula, save compatibility, and levels beyond 30.";
        Files.writeString(Path.of("tool-validation.txt"), result + System.lineSeparator());
        Tierborne.LOGGER.info(result);
        event.getServer().halt(false);
    }

    private static void validateToolUpgrade(ServerLevel level, ModToolMaterial material, String kind, Item output, Item ingot) {
        String previous = switch (material) {
            case COPPER -> "stone";
            case SILVER, URU, STEEL, TUNGSTEN -> "iron";
            case MITHRIL -> "silver";
            case RUNIC -> "uru";
            case ORICHALCUM -> "steel";
            case ADAMANTITE -> "tungsten";
            default -> throw new IllegalArgumentException("Not an upgrade: " + material);
        };
        boolean vanillaBase = previous.equals("stone") || previous.equals("iron");
        ItemStack base = new ItemStack(item((vanillaBase ? "minecraft:" : "tierborne:") + previous + "_" + kind));
        base.setDamageValue(base.getMaxDamage() / 2);
        base.getOrCreateTag().putString("ValidationMarker", "retained");
        ItemStack template = new ItemStack(item("tierborne:" + material.materialName() + "_upgrade_template"));
        SimpleContainer input = new SimpleContainer(template, base, new ItemStack(ingot));
        var type = ModRecipes.ARMOR_UPGRADE_TYPE.get();
        var recipe = level.getRecipeManager().getRecipeFor(type, input, level).orElseThrow();
        ItemStack result = recipe.assemble(input);
        require(result.is(output) && result.getCount() == 1, material + " upgrade output");
        require(result.getTag() != null && "retained".equals(result.getTag().getString("ValidationMarker")),
                material + " must preserve item data");
        int expectedWear = (int) Math.round((double) base.getDamageValue() / base.getMaxDamage() * result.getMaxDamage());
        require(result.getDamageValue() == expectedWear, material + " must preserve proportional wear");
        for (ModToolMaterial wrong : ModToolMaterial.values()) {
            if (wrong.materialName().equals(previous)) continue;
            input.setItem(1, new ItemStack(item("tierborne:" + wrong.materialName() + "_" + kind)));
            require(level.getRecipeManager().getRecipeFor(type, input, level).isEmpty(), material + " wrong path accepted");
        }
        input.setItem(1, new ItemStack(item((vanillaBase ? "minecraft:" : "tierborne:") + previous + "_" + (kind.equals("sword") ? "pickaxe" : "sword"))));
        require(!recipe.matches(input, level), material + " wrong tool kind accepted for this output");
        input.setItem(1, base);
        input.setItem(0, ItemStack.EMPTY);
        require(level.getRecipeManager().getRecipeFor(type, input, level).isEmpty(), material + " missing template accepted");
        input.setItem(0, new ItemStack(item("tierborne:" + (material == ModToolMaterial.COPPER
                ? "chainmail" : "copper") + "_upgrade_template")));
        require(level.getRecipeManager().getRecipeFor(type, input, level).isEmpty(), material + " wrong template accepted");
        input.setItem(0, template);
        input.setItem(2, new ItemStack(material == ModToolMaterial.COPPER ? Items.IRON_INGOT : Items.COPPER_INGOT));
        require(level.getRecipeManager().getRecipeFor(type, input, level).isEmpty(), material + " wrong ingot accepted");
    }

    private static void validateVanillaToolCrafting(ServerLevel level) {
        for (String material : new String[]{"wooden", "stone"}) {
            Item ingredient = switch (material) {
                case "wooden" -> Items.OAK_PLANKS;
                case "stone" -> Items.COBBLESTONE;
                default -> throw new IllegalArgumentException("Unexpected early tool material: " + material);
            };
            for (var entry : PATTERNS.entrySet()) {
                CraftingContainer crafting = new CraftingContainer(new AbstractContainerMenu(null, 0) {
                    @Override
                    public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }

                    @Override
                    public boolean stillValid(Player player) { return true; }
                }, 3, 3);
                for (int row = 0; row < entry.getValue().length; row++) {
                    for (int column = 0; column < entry.getValue()[row].length(); column++) {
                        char symbol = entry.getValue()[row].charAt(column);
                        if (symbol != ' ') {
                            crafting.setItem(row * 3 + column, new ItemStack(symbol == 'M' ? ingredient : Items.STICK));
                        }
                    }
                }
                var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, crafting, level).orElseThrow();
                require(recipe.assemble(crafting).is(item("minecraft:" + material + "_" + entry.getKey())),
                        material + " vanilla tool recipe");
            }
        }
    }

    private static void validateEarlyArmor(ServerLevel level) {
        Map<String, String[]> patterns = Map.of(
                "helmet", new String[]{"MMM", "M M"},
                "chestplate", new String[]{"M M", "MMM", "MMM"},
                "leggings", new String[]{"MMM", "M M", "M M"},
                "boots", new String[]{"M M", "M M"});
        for (String material : new String[]{"leather", "copper"}) {
            Item ingredient = switch (material) {
                case "leather" -> Items.LEATHER;
                case "copper" -> Items.COPPER_INGOT;
                default -> throw new IllegalArgumentException("Unexpected early armor material: " + material);
            };
            for (var entry : patterns.entrySet()) {
                CraftingContainer crafting = new CraftingContainer(new AbstractContainerMenu(null, 0) {
                    @Override
                    public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }

                    @Override
                    public boolean stillValid(Player player) { return true; }
                }, 3, 3);
                for (int row = 0; row < entry.getValue().length; row++) {
                    for (int column = 0; column < entry.getValue()[row].length(); column++) {
                        if (entry.getValue()[row].charAt(column) == 'M') {
                            crafting.setItem(row * 3 + column, new ItemStack(ingredient));
                        }
                    }
                }
                String id = (material.equals("copper") ? "tierborne:" : "minecraft:")
                        + material + "_" + entry.getKey();
                ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, crafting, level)
                        .orElseThrow(() -> new IllegalStateException("Missing armor recipe: " + id)).assemble(crafting);
                require(result.is(item(id)) && result.getCount() == 1, id + " armor crafting output");
            }
        }
        for (String piece : patterns.keySet()) {
            SimpleContainer input = new SimpleContainer(
                    new ItemStack(item("tierborne:chainmail_upgrade_template")),
                    new ItemStack(item("tierborne:copper_" + piece)),
                    new ItemStack(Items.IRON_INGOT));
            ItemStack result = level.getRecipeManager().getRecipeFor(
                            ModRecipes.ARMOR_UPGRADE_TYPE.get(), input, level)
                    .orElseThrow(() -> new IllegalStateException("Missing Chainmail upgrade: " + piece))
                    .assemble(input);
            require(result.is(item("minecraft:chainmail_" + piece)),
                    "Chainmail " + piece + " must upgrade from Copper");
        }
    }

    private static void validateIronToolUpgrades(ServerLevel level) {
        for (String kind : PATTERNS.keySet()) {
            CraftingContainer crafting = new CraftingContainer(new AbstractContainerMenu(null, 0) {
                @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
                @Override public boolean stillValid(Player player) { return true; }
            }, 3, 3);
            String[] pattern = PATTERNS.get(kind);
            for (int row = 0; row < pattern.length; row++) {
                for (int column = 0; column < pattern[row].length(); column++) {
                    char symbol = pattern[row].charAt(column);
                    if (symbol != ' ') crafting.setItem(row * 3 + column,
                            new ItemStack(symbol == 'M' ? Items.IRON_INGOT : Items.STICK));
                }
            }
            require(level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, crafting, level).isEmpty(),
                    "Iron " + kind + " must not have a crafting-table recipe");
            SimpleContainer smithing = new SimpleContainer(
                    new ItemStack(item("tierborne:iron_upgrade_template")),
                    new ItemStack(item("tierborne:copper_" + kind)), new ItemStack(Items.IRON_INGOT));
            ItemStack result = level.getRecipeManager().getRecipeFor(
                    ModRecipes.ARMOR_UPGRADE_TYPE.get(), smithing, level).orElseThrow().assemble(smithing);
            require(result.is(item("minecraft:iron_" + kind)),
                    "Iron " + kind + " must upgrade from Copper");
        }
    }

    private static void validateRawOres(ServerLevel level) {
        ItemStack pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        ItemStack silkTouch = pickaxe.copy();
        silkTouch.enchant(Enchantments.SILK_TOUCH, 1);
        for (ModToolMaterial material : ModToolMaterial.values()) {
            if (material == ModToolMaterial.COPPER) continue;
            String metal = material.materialName();
            Item raw = item("tierborne:raw_" + metal);
            Item ingot = item("tierborne:" + metal + "_ingot");
            for (String prefix : new String[]{"", "deepslate_"}) {
                Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("tierborne:" + prefix + metal + "_ore"));
                require(block != null, "Missing ore: " + metal);
                List<ItemStack> drops = Block.getDrops(block.defaultBlockState(), level, BlockPos.ZERO, null, null, pickaxe);
                require(drops.size() == 1 && drops.get(0).is(raw) && drops.get(0).getCount() == 1,
                        prefix + metal + " raw drop");
                List<ItemStack> silkDrops = Block.getDrops(block.defaultBlockState(), level, BlockPos.ZERO, null, null, silkTouch);
                require(silkDrops.size() == 1 && silkDrops.get(0).is(block.asItem()) && silkDrops.get(0).getCount() == 1,
                        prefix + metal + " Silk Touch drop");
            }
            SimpleContainer input = new SimpleContainer(new ItemStack(raw));
            var smelting = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level).orElseThrow();
            var blasting = level.getRecipeManager().getRecipeFor(RecipeType.BLASTING, input, level).orElseThrow();
            require(smelting.assemble(input).is(ingot) && smelting.assemble(input).getCount() == 1, metal + " smelting");
            require(blasting.assemble(input).is(ingot) && blasting.assemble(input).getCount() == 1, metal + " blasting");
            require(smelting.getCookingTime() == 200 && blasting.getCookingTime() == 100, metal + " cooking time");
        }
    }

    private static void validateProgression() {
        require(RpgBalanceConfig.BIOME_DISCOVERY_EXPERIENCE.get() == 20, "biome XP default");
        require(RpgBalanceConfig.VANILLA_MOB_EXPERIENCE.get() == 5, "vanilla mob XP default");
        for (int level = 1; level <= 10; level++) {
            require(PlayerProgress.experienceRequired(level) == 100L * level,
                    "linear XP requirement at level " + level);
        }
        require(PlayerProgress.experienceRequired(11) == 1150L, "level 11 XP requirement");
        require(PlayerProgress.experienceRequired(12) == 1323L, "level 12 XP requirement");

        PlayerProgress progress = new PlayerProgress();
        progress.addProgressionExperience(10_000_000);
        require(progress.level() > 30, "progression stopped at the former level cap");

        net.minecraft.nbt.CompoundTag legacySave = new net.minecraft.nbt.CompoundTag();
        legacySave.putInt("Level", 31);
        legacySave.putInt("ProgressionExperience", 123);
        PlayerProgress loaded = PlayerProgress.load(legacySave);
        require(loaded.level() == 31 && loaded.progressionExperience() == 123L,
                "legacy integer XP save compatibility");
    }

    private static Item item(String id) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        require(item != null && item != Items.AIR, "Missing item: " + id);
        return item;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("Tool validation failed: " + message);
        }
    }
}
