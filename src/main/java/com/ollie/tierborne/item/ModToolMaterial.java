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
    COPPER(3, () -> Items.COPPER_INGOT),
    SILVER(5, () -> ModItems.SILVER_INGOT.get()),
    URU(5, () -> ModItems.URU_INGOT.get()),
    STEEL(5, () -> ModItems.STEEL_INGOT.get()),
    TUNGSTEN(5, () -> ModItems.TUNGSTEN_INGOT.get()),
    MITHRIL(6, () -> ModItems.MITHRIL_INGOT.get()),
    RUNIC(6, () -> ModItems.RUNIC_INGOT.get()),
    ORICHALCUM(6, () -> ModItems.ORICHALCUM_INGOT.get()),
    ADAMANTITE(6, () -> ModItems.ADAMANTITE_INGOT.get());

    static {
        for (ModToolMaterial material : values()) {
            List<Object> after = switch (material.progressionTier()) {
                case 3 -> List.of(Tiers.STONE);
                case 5 -> List.of(Tiers.DIAMOND);
                default -> List.of(Tiers.NETHERITE);
            };
            List<Object> before = switch (material.progressionTier()) {
                case 3 -> List.of(Tiers.IRON);
                case 5 -> List.of(Tiers.NETHERITE);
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

    private RpgBalanceConfig.ToolStats stats() {
        return switch (progressionTier()) {
            case 3 -> RpgBalanceConfig.COPPER_TOOL_STATS;
            case 5 -> RpgBalanceConfig.TIER_5_TOOL_STATS;
            case 6 -> RpgBalanceConfig.TIER_6_TOOL_STATS;
            default -> throw new IllegalStateException("Unsupported tool tier: " + progressionTier());
        };
    }

    @Override
    public int getUses() {
        return stats().durability();
    }

    @Override
    public float getSpeed() {
        return stats().miningSpeed();
    }

    @Override
    public float getAttackDamageBonus() {
        return stats().attackDamageBonus();
    }

    @Override
    public int getLevel() {
        return switch (progressionTier()) {
            case 3 -> 1;
            case 5 -> 3;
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
