package com.ollie.tierborne.dungeon;

import com.ollie.tierborne.item.MageStaffItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class DungeonDurabilityGuard {
    private static final Map<UUID, Snapshot> SNAPSHOTS = new HashMap<>();

    private DungeonDurabilityGuard() {
    }

    public static void tick(ServerPlayer player) {
        if (!DungeonManager.isInsideActiveDungeon(player)) {
            SNAPSHOTS.remove(player.getUUID());
            return;
        }
        Snapshot previous = SNAPSHOTS.get(player.getUUID());
        if (previous != null) {
            restore(player, InteractionHand.MAIN_HAND, previous.mainHand);
            restore(player, InteractionHand.OFF_HAND, previous.offHand);
            for (int slot = 0; slot < previous.armor.size(); slot++) {
                restoreArmor(player, slot, previous.armor.get(slot));
            }
        }
        SNAPSHOTS.put(player.getUUID(), new Snapshot(
                new EquipmentSnapshot(player.getMainHandItem()),
                new EquipmentSnapshot(player.getOffhandItem()),
                player.getInventory().armor.stream().map(EquipmentSnapshot::new).toList()));
    }

    public static void clear(ServerPlayer player) {
        SNAPSHOTS.remove(player.getUUID());
    }

    private static void restore(ServerPlayer player, InteractionHand hand, EquipmentSnapshot previous) {
        if (!isProtectedEquipment(previous.stack)) return;
        previous.restore(player.getItemInHand(hand));
    }

    private static void restoreArmor(ServerPlayer player, int slot, EquipmentSnapshot previous) {
        if (!(previous.stack.getItem() instanceof ArmorItem)) return;
        previous.restore(player.getInventory().armor.get(slot));
    }

    private static boolean isProtectedEquipment(ItemStack stack) {
        return stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem
                || stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem
                || stack.getItem() instanceof TridentItem || stack.getItem() instanceof MageStaffItem
                || stack.getItem() instanceof ShieldItem;
    }

    private record EquipmentSnapshot(ItemStack stack, int damage) {
        private EquipmentSnapshot(ItemStack stack) {
            this(stack, stack.getDamageValue());
        }

        private void restore(ItemStack current) {
            // An empty slot can mean dropped or moved equipment, not just a broken item.
            // Only restore wear on the exact stack that was originally equipped.
            if (current == stack && !current.isEmpty() && current.isDamageableItem()
                    && current.getDamageValue() > damage) {
                current.setDamageValue(damage);
            }
        }
    }

    private record Snapshot(EquipmentSnapshot mainHand, EquipmentSnapshot offHand,
                            java.util.List<EquipmentSnapshot> armor) {
    }
}
