package com.ollie.tierborne.network;

import com.ollie.tierborne.Tierborne;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
 private static final String VERSION="12"; public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(Tierborne.MOD_ID,"main"),()->VERSION,VERSION::equals,VERSION::equals);
    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, ChoosePlayerClassPacket.class,
                ChoosePlayerClassPacket::encode, ChoosePlayerClassPacket::decode, ChoosePlayerClassPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, UnlockSkillPacket.class,
                UnlockSkillPacket::encode, UnlockSkillPacket::decode, UnlockSkillPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, SyncProgressPacket.class,
                SyncProgressPacket::encode, SyncProgressPacket::decode, SyncProgressPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, SelectAlternateAttackPacket.class,
                SelectAlternateAttackPacket::encode, SelectAlternateAttackPacket::decode, SelectAlternateAttackPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, AbilityActionPacket.class,
                AbilityActionPacket::encode, AbilityActionPacket::decode, AbilityActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, SyncAbilityStatePacket.class,
                SyncAbilityStatePacket::encode, SyncAbilityStatePacket::decode, SyncAbilityStatePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, SyncCloakStatePacket.class,
                SyncCloakStatePacket::encode, SyncCloakStatePacket::decode, SyncCloakStatePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, SetMovementSpeedLimitPacket.class,
                SetMovementSpeedLimitPacket::encode, SetMovementSpeedLimitPacket::decode, SetMovementSpeedLimitPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, SyncBlockStatePacket.class,
                SyncBlockStatePacket::encode, SyncBlockStatePacket::decode, SyncBlockStatePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, SyncUppercutPacket.class,
                SyncUppercutPacket::encode, SyncUppercutPacket::decode, SyncUppercutPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, SyncMageCastPacket.class,
                SyncMageCastPacket::encode, SyncMageCastPacket::decode, SyncMageCastPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ToggleMovementSpeedPacket.class,
                ToggleMovementSpeedPacket::encode, ToggleMovementSpeedPacket::decode, ToggleMovementSpeedPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, SyncPartyPacket.class,
                SyncPartyPacket::encode, SyncPartyPacket::decode, SyncPartyPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, PartyActionPacket.class,
                PartyActionPacket::encode, PartyActionPacket::decode, PartyActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, AltarDungeonActionPacket.class,
                AltarDungeonActionPacket::encode, AltarDungeonActionPacket::decode, AltarDungeonActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, OpenOrcishAltarScreenPacket.class,
                OpenOrcishAltarScreenPacket::encode, OpenOrcishAltarScreenPacket::decode, OpenOrcishAltarScreenPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, DungeonMarkerActionPacket.class,
                DungeonMarkerActionPacket::encode, DungeonMarkerActionPacket::decode, DungeonMarkerActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, OpenDungeonMarkerScreenPacket.class,
                OpenDungeonMarkerScreenPacket::encode, OpenDungeonMarkerScreenPacket::decode, OpenDungeonMarkerScreenPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, OpenDungeonWorkstationPacket.class,
                OpenDungeonWorkstationPacket::encode, OpenDungeonWorkstationPacket::decode, OpenDungeonWorkstationPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, KingdomActionPacket.class,
                KingdomActionPacket::encode, KingdomActionPacket::decode, KingdomActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id, KingdomScreenPacket.class,
                KingdomScreenPacket::encode, KingdomScreenPacket::decode, KingdomScreenPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

 public static void sync(ServerPlayer p){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),SyncProgressPacket.from(p));}
 public static void syncParty(ServerPlayer p){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),com.ollie.tierborne.dungeon.DungeonPartyManager.snapshot(p));}
 public static void syncAbilities(ServerPlayer p){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new SyncAbilityStatePacket(com.ollie.tierborne.combat.AbilityRuntime.statuses(p),com.ollie.tierborne.combat.AbilityRuntime.mainHandCharge(p),com.ollie.tierborne.combat.AbilityRuntime.offhandCharge(p),com.ollie.tierborne.combat.AbilityRuntime.isDualWielding(p),com.ollie.tierborne.combat.AbilityRuntime.isMultislashActive(p),com.ollie.tierborne.combat.FighterCombat.comboBonus(p)));}
 public static void syncCloak(ServerPlayer p,boolean active){CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new SyncCloakStatePacket(p.getId(),active));}
 public static void syncCloak(ServerPlayer viewer,ServerPlayer target,boolean active){CHANNEL.send(PacketDistributor.PLAYER.with(()->viewer),new SyncCloakStatePacket(target.getId(),active));}
 public static void syncBlock(ServerPlayer p,boolean active){CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new SyncBlockStatePacket(p.getId(),active));}
 public static void syncBlock(ServerPlayer viewer,ServerPlayer target,boolean active){CHANNEL.send(PacketDistributor.PLAYER.with(()->viewer),new SyncBlockStatePacket(target.getId(),active));}
 public static void syncUppercut(ServerPlayer p,int durationTicks){CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new SyncUppercutPacket(p.getId(),durationTicks));}
 public static void syncMageCast(ServerPlayer p,int durationTicks,int style){CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new SyncMageCastPacket(p.getId(),durationTicks,style));}
}
