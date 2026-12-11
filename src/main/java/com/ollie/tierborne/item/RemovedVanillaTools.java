package com.ollie.tierborne.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;

/** Vanilla tool sets that are intentionally absent from Tierborne's tool progression. */
public final class RemovedVanillaTools {
    private static final Set<Item> ITEMS = Set.of(
            Items.GOLDEN_SWORD, Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE,
            Items.GOLDEN_SHOVEL, Items.GOLDEN_HOE,
            Items.DIAMOND_SWORD, Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE,
            Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE,
            Items.NETHERITE_SWORD, Items.NETHERITE_PICKAXE, Items.NETHERITE_AXE,
            Items.NETHERITE_SHOVEL, Items.NETHERITE_HOE
    );

    private RemovedVanillaTools() {
    }

    public static boolean contains(ItemStack stack) {
        return !stack.isEmpty() && ITEMS.contains(stack.getItem());
    }

    public static void hideFromCreativeTabs() {
        ITEMS.forEach(item -> item.category = null);
    }
}
