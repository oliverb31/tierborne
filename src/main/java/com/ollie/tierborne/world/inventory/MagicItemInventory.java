package com.ollie.tierborne.world.inventory;

import com.ollie.tierborne.item.ModItems;
import com.mojang.datafixers.util.Pair;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.UUID;

public final class MagicItemInventory {
    public static final int SLOT_X = 152;
    public static final int SLOT_Y = 62;
    private static final String ITEM_TAG = "tierborne:magic_item";
    private static final UUID ORC_HEART_HEALTH_ID =
            UUID.fromString("32d01b95-ac24-4f3d-b1f4-bfc458257cac");

    private MagicItemInventory() {}

    public static void installSlot(Player player) {
        if (player.inventoryMenu.slots.stream().anyMatch(MagicItemSlot.class::isInstance)) return;
        player.inventoryMenu.addSlot(new MagicItemSlot(player));
    }

    public static ItemStack getItem(Player player) {
        CompoundTag persisted = persistedData(player);
        return persisted.contains(ITEM_TAG, Tag.TAG_COMPOUND)
                ? ItemStack.of(persisted.getCompound(ITEM_TAG)) : ItemStack.EMPTY;
    }

    public static ItemStack removeItem(Player player) {
        ItemStack item = getItem(player);
        saveItem(player, ItemStack.EMPTY);
        updateHealthBonus(player);
        return item;
    }

    public static void updateHealthBonus(Player player) {
        if (player.level.isClientSide) return;
        AttributeInstance maximumHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maximumHealth == null) return;

        boolean hasOrcHeart = getItem(player).is(ModItems.ORC_HEART.get());
        AttributeModifier current = maximumHealth.getModifier(ORC_HEART_HEALTH_ID);
        if (hasOrcHeart && current == null) {
            maximumHealth.addTransientModifier(new AttributeModifier(ORC_HEART_HEALTH_ID,
                    "Orc Heart magic item", 4.0D, AttributeModifier.Operation.ADDITION));
        } else if (!hasOrcHeart && current != null) {
            maximumHealth.removeModifier(current);
            player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
        }
    }

    private static CompoundTag persistedData(Player player) {
        CompoundTag forgeData = player.getPersistentData();
        CompoundTag persisted = forgeData.getCompound(Player.PERSISTED_NBT_TAG);
        forgeData.put(Player.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }

    private static void saveItem(Player player, ItemStack stack) {
        CompoundTag persisted = persistedData(player);
        if (stack.isEmpty()) {
            persisted.remove(ITEM_TAG);
        } else {
            ItemStack saved = stack.copy();
            saved.setCount(1);
            persisted.put(ITEM_TAG, saved.save(new CompoundTag()));
        }
    }

    public static final class MagicItemSlot extends Slot {
        public MagicItemSlot(Player player) {
            super(new MagicItemContainer(player), 0, SLOT_X, SLOT_Y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(ModItems.ORC_HEART.get());
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Nullable
        @Override
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            return null;
        }
    }

    private static final class MagicItemContainer implements Container {
        private final Player player;

        private MagicItemContainer(Player player) {
            this.player = player;
        }

        @Override
        public int getContainerSize() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return getItem(0).isEmpty();
        }

        @Override
        public ItemStack getItem(int slot) {
            return slot == 0 ? MagicItemInventory.getItem(player) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            if (slot != 0 || amount <= 0) return ItemStack.EMPTY;
            ItemStack stored = getItem(slot);
            ItemStack removed = stored.split(Math.min(amount, stored.getCount()));
            saveItem(player, stored);
            setChanged();
            return removed;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return slot == 0 ? MagicItemInventory.removeItem(player) : ItemStack.EMPTY;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (slot != 0 || (!stack.isEmpty() && !stack.is(ModItems.ORC_HEART.get()))) return;
            saveItem(player, stack);
            setChanged();
        }

        @Override
        public void setChanged() {
            MagicItemInventory.updateHealthBonus(player);
        }

        @Override
        public boolean stillValid(Player player) {
            return player == this.player && player.isAlive();
        }

        @Override
        public void clearContent() {
            saveItem(player, ItemStack.EMPTY);
            setChanged();
        }
    }
}
