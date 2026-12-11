package com.ollie.tierborne.network;
import com.ollie.tierborne.data.*; import net.minecraft.network.FriendlyByteBuf; import net.minecraft.server.level.ServerPlayer; import net.minecraftforge.network.NetworkEvent; import java.util.function.Supplier;
public record SelectAlternateAttackPacket(int slot,String attackId){
 public SelectAlternateAttackPacket(String attackId){this(0,attackId);}
 public static void encode(SelectAlternateAttackPacket p,FriendlyByteBuf b){b.writeByte(p.slot);b.writeUtf(p.attackId,64);} public static SelectAlternateAttackPacket decode(FriendlyByteBuf b){return new SelectAlternateAttackPacket(b.readByte(),b.readUtf(64));}
 public static void handle(SelectAlternateAttackPacket p,Supplier<NetworkEvent.Context> s){NetworkEvent.Context c=s.get();c.enqueueWork(()->{ServerPlayer player=c.getSender();if(player==null)return;PlayerProgressSavedData d=PlayerProgressSavedData.get(player.getServer());if(d.get(player.getUUID()).selectAlternateAttack(p.slot,p.attackId)){com.ollie.tierborne.combat.AbilityRuntime.cancelFireball(player);d.changed();ModNetwork.sync(player);ModNetwork.syncAbilities(player);}});c.setPacketHandled(true);}
}
