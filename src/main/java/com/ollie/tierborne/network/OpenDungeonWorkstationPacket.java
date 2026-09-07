package com.ollie.tierborne.network;

import com.ollie.tierborne.dungeon.DungeonManager;
import com.ollie.tierborne.dungeon.DungeonSavedData;
import com.ollie.tierborne.world.inventory.ArmorUpgradeMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;

import java.util.Optional;
import java.util.function.Supplier;

public record OpenDungeonWorkstationPacket(String workstation) {
    public static void encode(OpenDungeonWorkstationPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.workstation, 16);
    }

    public static OpenDungeonWorkstationPacket decode(FriendlyByteBuf buffer) {
        return new OpenDungeonWorkstationPacket(buffer.readUtf(16));
    }

    public static void handle(OpenDungeonWorkstationPacket packet,
                              Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> open(context.getSender(), packet.workstation));
        context.setPacketHandled(true);
    }

    private static void open(ServerPlayer player, String workstationName) {
        if (player == null || !DungeonManager.isInsideActiveDungeon(player)) return;
        Workstation workstation;
        try {
            workstation = Workstation.valueOf(workstationName);
        } catch (IllegalArgumentException ignored) {
            return;
        }

        Optional<DungeonSavedData.Instance> found = DungeonManager.instanceAt(
                player.getServer(), player.getX(), player.getZ());
        if (found.isEmpty()) return;
        BlockPos position = findNearest(player, found.get(), workstation.block);
        if (position == null) {
            player.displayClientMessage(Component.literal(
                    "This dungeon does not contain a " + workstation.displayName + "."), true);
            return;
        }

        if (workstation == Workstation.SMITHING) {
            NetworkHooks.openScreen(player, new SimpleMenuProvider(
                    (containerId, inventory, ignored) -> new ArmorUpgradeMenu(containerId, inventory,
                            ContainerLevelAccess.create(player.level, position)),
                    Component.translatable("container.tierborne.armor_upgrade")), position);
            return;
        }

        player.level.getBlockState(position).use(player.level, player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(position), Direction.UP, position, false));
    }

    private static BlockPos findNearest(ServerPlayer player, DungeonSavedData.Instance instance, Block block) {
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = instance.originX; x < instance.originX + instance.width; x++) {
            for (int y = instance.originY; y < instance.originY + instance.height; y++) {
                for (int z = instance.originZ; z < instance.originZ + instance.length; z++) {
                    cursor.set(x, y, z);
                    if (!player.level.getBlockState(cursor).is(block)) continue;
                    double distance = cursor.distToCenterSqr(player.getX(), player.getY(), player.getZ());
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = cursor.immutable();
                    }
                }
            }
        }
        return nearest;
    }

    private enum Workstation {
        CRAFTING(Blocks.CRAFTING_TABLE, "crafting table"),
        SMITHING(Blocks.SMITHING_TABLE, "smithing table"),
        FURNACE(Blocks.FURNACE, "furnace");

        final Block block;
        final String displayName;

        Workstation(Block block, String displayName) {
            this.block = block;
            this.displayName = displayName;
        }
    }
}
