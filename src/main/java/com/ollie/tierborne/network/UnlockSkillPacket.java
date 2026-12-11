package com.ollie.tierborne.network;

import com.ollie.tierborne.TierborneEvents;
import com.ollie.tierborne.data.PlayerProgressSavedData;
import com.ollie.tierborne.playerclass.ArcherPlayerClass;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UnlockSkillPacket(String skillId) {
    public static void encode(UnlockSkillPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.skillId, 64);
    }

    public static UnlockSkillPacket decode(FriendlyByteBuf buffer) {
        return new UnlockSkillPacket(buffer.readUtf(64));
    }

    public static void handle(UnlockSkillPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            PlayerProgressSavedData data = PlayerProgressSavedData.get(player.getServer());
            if (data.get(player.getUUID()).unlock(packet.skillId)) {
                data.changed();
                TierborneEvents.applySkillEffects(player, data.get(player.getUUID()));
                if (ArcherPlayerClass.CROSSBOWMAN.equals(packet.skillId)) {
                    ItemStack crossbow = new ItemStack(Items.CROSSBOW);
                    if (!player.getInventory().add(crossbow)) player.drop(crossbow, false);
                    player.displayClientMessage(Component.literal("Crossbowman unlocked: you received a Crossbow."), true);
                }
            }
            ModNetwork.sync(player);
        });
        context.setPacketHandled(true);
    }
}
