package com.ollie.tierborne.network;

import com.ollie.tierborne.kingdom.KingdomService;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record KingdomActionPacket(BlockPos hall, Action action, String first, String second, BlockPos plot, int rotation) {
    public enum Action {
        REFRESH, FOUND, REBIND, INVITE, ACCEPT, APPOINT_MINISTER, REMOVE_MINISTER, COMMISSION, DEPOSIT, CANCEL,
        CLAIM_STAFF, SURVEY, CLEAR_SURVEY, ASSIGN_BUILDER, REMOVE_BUILDER, START, OPEN_PROJECT,
        COMMISSION_EXPEDITION, UPGRADE_TOWN_HALL, PREVIEW_EXPANSION, EXPAND
    }

    public static void encode(KingdomActionPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.hall);
        buffer.writeEnum(packet.action);
        buffer.writeUtf(packet.first, 48);
        buffer.writeUtf(packet.second, 48);
        buffer.writeBlockPos(packet.plot);
        buffer.writeByte(packet.rotation);
    }

    public static KingdomActionPacket decode(FriendlyByteBuf buffer) {
        return new KingdomActionPacket(buffer.readBlockPos(), buffer.readEnum(Action.class),
                buffer.readUtf(48), buffer.readUtf(48), buffer.readBlockPos(), buffer.readUnsignedByte());
    }

    public static void handle(KingdomActionPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (context.getSender() != null) KingdomService.handle(context.getSender(), packet);
        });
        context.setPacketHandled(true);
    }
}
