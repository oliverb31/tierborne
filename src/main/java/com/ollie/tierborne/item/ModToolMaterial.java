package com.ollie.tierborne.item;

import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.config.RpgBalanceConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.TierSortingRegistry;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public enum ModToolMaterial implements Tier {
    COPPER(2, () -> Items.COPPER_INGOT),
    SILVER(4, () -> ModItems.SILVER_INGOT.get()),
    URU(4, () -> ModItems.URU_INGOT.get()),
    STEEL(4, () -> ModItems.STEEL_INGOT.get()),
    TUNGSTEN(4, () -> ModItems.TUNGSTEN_INGOT.get()),
    MITHRIL(5, () -> ModItems.MITHRIL_INGOT.get()),
    RUNIC(5, () -> ModItems.RUNIC_INGOT.get()),
    ORICHALCUM(5, () -> ModItems.ORICHALCUM_INGOT.get()),
    ADAMANTITE(5, () -> ModItems.ADAMANTITE_INGOT.get());

    static {
        for (ModToolMaterial material : values()) {
            List<Object> after = switch (material.progressionTier()) {
                case 2 -> List.of(Tiers.STONE);
                case 4 -> List.of(Tiers.IRON);
                default -> List.of(SILVER, URU, STEEL, TUNGSTEN);
            };
            List<Object> before = switch (material.progressionTier()) {
                case 2 -> List.of(Tiers.IRON);
                default -> List.of();
            };
            TierSortingRegistry.registerTier(material,
                    new ResourceLocation(Tierborne.MOD_ID, material.materialName()), after, before);
        }
    }

    private final int progressionTier;
    private final Supplier<Item> repairItem;

    ModToolMaterial(int progressionTier, Supplier<Item> repairItem) {
        this.progressionTier = progressionTier;
        this.repairItem = repairItem;
    }

    public String materialName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public int progressionTier() {
        return progressionTier;
    }

    public static int progressionTier(Tier tier) {
        if (tier instanceof ModToolMaterial material) return material.progressionTier();
        if (tier == Tiers.WOOD || tier == Tiers.STONE) return 1;
        if (tier == Tiers.IRON) return 3;
        return 0;
    }

    private RpgBalanceConfig.ToolStats stats() {
        return switch (progressionTier()) {
            case 2 -> RpgBalanceConfig.COPPER_TOOL_STATS;
            case 4 -> RpgBalanceConfig.TIER_4_TOOL_STATS;
            case 5 -> RpgBalanceConfig.TIER_5_TOOL_STATS;
            default -> throw new IllegalStateException("Unsupported tool tier: " + progressionTier());
        };
    }

    @Override
    public int getUses() {
        return switch (this) {
            case TUNGSTEN -> (int) Math.round(stats().durability() * 1.5D);
            case ADAMANTITE -> stats().durability() * 2;
            default -> stats().durability();
        };
    }

    @Override
    public float getSpeed() {
        return switch (this) {
            case SILVER -> stats().miningSpeed() * 1.15F;
            case MITHRIL -> stats().miningSpeed() * 1.30F;
            default -> stats().miningSpeed();
        };
    }

    @Override
    public float getAttackDamageBonus() {
        return switch (this) {
            case STEEL -> stats().attackDamageBonus() + 1.0F;
            case ORICHALCUM -> stats().attackDamageBonus() + 2.0F;
            default -> stats().attackDamageBonus();
        };
    }

    public int innateLootingLevel() {
        return this == RUNIC ? 2 : this == URU ? 1 : 0;
    }

    @Override
    public int getLevel() {
        return switch (progressionTier()) {
            case 2 -> 1;
            case 4 -> 3;
            default -> 4;
        };
    }

    @Override
    public int getEnchantmentValue() {
        return 0;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(repairItem.get());
    }
}
