package com.ollie.tierborne.network;

import com.ollie.tierborne.client.screen.KingdomScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record KingdomScreenPacket(BlockPos hall, CompoundTag state, boolean open) {
    public static void encode(KingdomScreenPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.hall);
        buffer.writeNbt(packet.state);
        buffer.writeBoolean(packet.open);
    }

    public static KingdomScreenPacket decode(FriendlyByteBuf buffer) {
        return new KingdomScreenPacket(buffer.readBlockPos(), buffer.readNbt(), buffer.readBoolean());
    }

    public static void handle(KingdomScreenPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> KingdomScreen.receive(packet)));
        context.setPacketHandled(true);
    }
}
