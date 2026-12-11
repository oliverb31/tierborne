package com.ollie.tierborne.dungeon;

import com.ollie.tierborne.network.ModNetwork;
import com.ollie.tierborne.network.SyncPartyPacket;
import com.ollie.tierborne.data.PlayerProgress;
import com.ollie.tierborne.data.PlayerProgressSavedData;
import com.ollie.tierborne.playerclass.GeneralSkillTree;
import com.ollie.tierborne.playerclass.PlayerClass;
import com.ollie.tierborne.playerclass.PlayerClassRegistry;
import com.ollie.tierborne.playerclass.SkillEffect;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class DungeonPartyManager {
    private DungeonPartyManager() {}

    public static void onLogin(ServerPlayer player) {
        PartySavedData data = PartySavedData.get(player.getServer());
        data.remember(player.getUUID(), player.getGameProfile().getName());
        PartySavedData.PendingDungeon pending = data.pendingFor(player.getUUID());
        if (pending != null && !pending.initiator.equals(player.getUUID())
                && !pending.accepted.contains(player.getUUID())) {
            DungeonManager.captureReturnPoint(player);
        }
        sync(player);
    }

    public static void invite(ServerPlayer inviter, ServerPlayer invited) {
        PartySavedData data = PartySavedData.get(inviter.getServer());
        UUID partyRoot = data.partyOf(inviter.getUUID());
        if (inviter.getUUID().equals(invited.getUUID()) || data.partyOf(invited.getUUID()) != null) {
            message(inviter, "That player is already in a party."); return;
        }
        if (partyRoot == null) partyRoot = inviter.getUUID();
        LinkedHashSet<UUID> party = data.parties.computeIfAbsent(partyRoot, ignored -> new LinkedHashSet<>());
        party.add(inviter.getUUID());
        data.memberParties.put(inviter.getUUID(), partyRoot);
        data.invites.put(invited.getUUID(), inviter.getUUID());
        data.remember(inviter.getUUID(), inviter.getGameProfile().getName());
        data.remember(invited.getUUID(), invited.getGameProfile().getName());
        data.setDirty();
        message(inviter, "Invited " + invited.getGameProfile().getName() + " to the party.");
        message(invited, inviter.getGameProfile().getName() + " invited you to a party. Accept in the Party tab or use /tierborne party accept " + inviter.getGameProfile().getName() + ".");
        sync(inviter); sync(invited);
    }

    public static void accept(ServerPlayer player, ServerPlayer inviter) {
        PartySavedData data = PartySavedData.get(player.getServer());
        if (!inviter.getUUID().equals(data.invites.get(player.getUUID()))) {
            message(player, "You do not have an invitation from that player.");
            return;
        }
        accept(player, inviter.getUUID());
    }

    public static void acceptLatest(ServerPlayer player) {
        UUID inviter = PartySavedData.get(player.getServer()).invites.get(player.getUUID());
        if (inviter == null) { message(player, "You do not have a party invitation."); return; }
        accept(player, inviter);
    }

    public static void declineLatest(ServerPlayer player) {
        PartySavedData data = PartySavedData.get(player.getServer());
        UUID inviterId = data.invites.remove(player.getUUID());
        if (inviterId == null) {
            message(player, "You do not have a party invitation.");
            return;
        }
        data.setDirty();
        message(player, "Party invitation declined.");
        ServerPlayer inviter = player.getServer().getPlayerList().getPlayer(inviterId);
        if (inviter != null) {
            message(inviter, player.getGameProfile().getName() + " declined your party invitation.");
            sync(inviter);
        }
        sync(player);
    }

    private static void accept(ServerPlayer player, UUID inviter) {
        PartySavedData data = PartySavedData.get(player.getServer());
        if (data.partyOf(player.getUUID()) != null) {
            message(player, "Leave your current party before accepting another invitation.");
            return;
        }
        if (!inviter.equals(data.invites.get(player.getUUID()))) {
            message(player, "You do not have an invitation from that player."); return;
        }
        UUID partyRoot = data.partyOf(inviter);
        if (partyRoot == null) partyRoot = inviter;
        LinkedHashSet<UUID> party = data.parties.get(partyRoot);
        if (party == null) {
            data.invites.remove(player.getUUID()); data.setDirty();
            message(player, "That party no longer exists."); sync(player); return;
        }
        party.add(player.getUUID());
        data.memberParties.put(player.getUUID(), partyRoot);
        data.invites.remove(player.getUUID());
        data.remember(player.getUUID(), player.getGameProfile().getName());
        data.setDirty();
        PartySavedData.PendingDungeon pending = data.pendingDungeons.get(partyRoot);
        if (pending != null) DungeonManager.captureReturnPoint(player);
        notifyParty(player.getServer(), party, player.getGameProfile().getName() + " joined the party.");
        syncParty(player.getServer(), party);
    }

    public static void leave(ServerPlayer player) {
        PartySavedData data = PartySavedData.get(player.getServer());
        UUID partyRoot = data.partyOf(player.getUUID());
        if (partyRoot == null) { message(player, "You are not in a party."); return; }
        LinkedHashSet<UUID> party = data.parties.get(partyRoot);
        if (party == null) return;
        PartySavedData.PendingDungeon pending = data.pendingDungeons.get(partyRoot);
        if (pending != null && pending.initiator.equals(player.getUUID())) {
            data.pendingDungeons.remove(partyRoot);
            party.forEach(id -> DungeonManager.discardReturnPoint(player.getServer(), id));
            notifyParty(player.getServer(), party, "The pending dungeon invitation was cancelled because its initiator left the party.");
        } else if (pending != null) {
            pending.accepted.remove(player.getUUID());
        }
        party.remove(player.getUUID());
        data.memberParties.remove(player.getUUID());
        data.invites.entrySet().removeIf(entry -> entry.getValue().equals(player.getUUID()));
        DungeonManager.discardReturnPoint(player.getServer(), player.getUUID());
        message(player, "You left the party.");
        notifyParty(player.getServer(), party, player.getGameProfile().getName() + " left the party.");
        if (party.isEmpty()) {
            data.parties.remove(partyRoot);
            data.pendingDungeons.remove(partyRoot);
        } else if (partyRoot.equals(player.getUUID())) {
            UUID newRoot = party.iterator().next();
            data.parties.remove(partyRoot);
            data.parties.put(newRoot, party);
            party.forEach(id -> data.memberParties.put(id, newRoot));
            PartySavedData.PendingDungeon movedPending = data.pendingDungeons.remove(partyRoot);
            if (movedPending != null) data.pendingDungeons.put(newRoot, movedPending);
        }
        data.setDirty(); syncParty(player.getServer(), party); sync(player);
    }

    public static Set<UUID> members(ServerPlayer player) {
        return PartySavedData.get(player.getServer()).membersOf(player.getUUID());
    }

    public static boolean offerDungeon(ServerPlayer initiator, String dungeon) {
        if (!DungeonManager.validateStart(initiator, dungeon)) return false;
        if (DungeonManager.isParticipant(initiator)) {
            message(initiator, "Leave your current dungeon before opening another dungeon invitation.");
            return false;
        }
        PartySavedData data = PartySavedData.get(initiator.getServer());
        UUID partyRoot = data.partyOf(initiator.getUUID());
        if (partyRoot == null) partyRoot = initiator.getUUID();
        if (data.pendingDungeons.containsKey(partyRoot)) {
            message(initiator, "Your party already has a dungeon invitation open."); return false;
        }
        PartySavedData.PendingDungeon pending = new PartySavedData.PendingDungeon(initiator.getUUID(), dungeon);
        data.pendingDungeons.put(partyRoot, pending);
        data.setDirty();
        Set<UUID> party = data.membersOf(initiator.getUUID());
        for (UUID id : party) {
            ServerPlayer member = initiator.getServer().getPlayerList().getPlayer(id);
            if (member == null) continue;
            DungeonManager.captureReturnPoint(member);
            message(member, id.equals(initiator.getUUID())
                    ? "Dungeon " + dungeon + " initialised. Start whenever ready in the Party tab or with /tierborne dungeon begin."
                    : "Party dungeon invitation: " + dungeon + ". Join now in the Party tab or with /tierborne dungeon join. You cannot join after it starts.");
        }
        syncParty(initiator.getServer(), party); return true;
    }

    public static void joinDungeon(ServerPlayer player) {
        if (DungeonManager.isParticipant(player)) {
            message(player, "Leave your current dungeon before accepting another dungeon invitation.");
            return;
        }
        PartySavedData data = PartySavedData.get(player.getServer());
        PartySavedData.PendingDungeon pending = data.pendingFor(player.getUUID());
        if (pending == null || pending.initiator.equals(player.getUUID())) {
            message(player, "You do not have a dungeon invitation to join."); return;
        }
        if (!pending.accepted.add(player.getUUID())) {
            message(player, "You have already accepted this dungeon invitation."); return;
        }
        DungeonManager.captureReturnPoint(player); data.setDirty();
        notifyParty(player.getServer(), data.membersOf(player.getUUID()), player.getGameProfile().getName() + " accepted the dungeon invitation.");
        syncParty(player.getServer(), data.membersOf(player.getUUID()));
    }

    public static void beginDungeon(ServerPlayer initiator) {
        PartySavedData data = PartySavedData.get(initiator.getServer());
        PartySavedData.PendingDungeon pending = data.pendingFor(initiator.getUUID());
        if (pending == null || !pending.initiator.equals(initiator.getUUID())) {
            message(initiator, "You have not initialised a party dungeon."); return;
        }
        List<ServerPlayer> accepted = new ArrayList<>();
        Set<UUID> members = data.membersOf(initiator.getUUID());
        for (UUID id : pending.accepted) {
            if (!members.contains(id)) continue;
            ServerPlayer player = initiator.getServer().getPlayerList().getPlayer(id);
            if (player != null) accepted.add(player);
        }
        if (DungeonManager.startAccepted(initiator, pending.dungeon, accepted)) {
            Set<UUID> entering = accepted.stream().map(ServerPlayer::getUUID).collect(java.util.stream.Collectors.toSet());
            data.membersOf(initiator.getUUID()).stream()
                    .filter(id -> !entering.contains(id))
                    .forEach(id -> DungeonManager.discardReturnPoint(initiator.getServer(), id));
            UUID partyRoot = data.partyOf(initiator.getUUID());
            data.pendingDungeons.remove(partyRoot == null ? initiator.getUUID() : partyRoot); data.setDirty();
            syncParty(initiator.getServer(), data.membersOf(initiator.getUUID()));
        }
    }

    public static void cancelDungeon(ServerPlayer initiator) {
        PartySavedData data = PartySavedData.get(initiator.getServer());
        PartySavedData.PendingDungeon pending = data.pendingFor(initiator.getUUID());
        if (pending == null || !pending.initiator.equals(initiator.getUUID())) {
            message(initiator, "You have no pending dungeon to cancel."); return;
        }
        UUID partyRoot = data.partyOf(initiator.getUUID());
        data.pendingDungeons.remove(partyRoot == null ? initiator.getUUID() : partyRoot);
        data.membersOf(initiator.getUUID()).forEach(id ->
                DungeonManager.discardReturnPoint(initiator.getServer(), id));
        data.setDirty();
        notifyParty(initiator.getServer(), data.membersOf(initiator.getUUID()), "The pending dungeon invitation was cancelled.");
        syncParty(initiator.getServer(), data.membersOf(initiator.getUUID()));
    }

    public static SyncPartyPacket snapshot(ServerPlayer player) {
        PartySavedData data = PartySavedData.get(player.getServer());
        List<String> names = data.membersOf(player.getUUID()).stream().map(id -> name(data, player.getServer(), id)).toList();
        List<String> details = data.membersOf(player.getUUID()).stream()
                .map(id -> memberDetail(data, player.getServer(), id)).toList();
        UUID invitedBy = data.invites.get(player.getUUID());
        PartySavedData.PendingDungeon pending = data.pendingFor(player.getUUID());
        boolean isInitiator = pending != null && pending.initiator.equals(player.getUUID());
        List<String> joined = isInitiator
                ? pending.accepted.stream().map(id -> name(data, player.getServer(), id)).toList()
                : List.of();
        return new SyncPartyPacket(names, details, invitedBy == null ? "" : name(data, player.getServer(), invitedBy),
                pending == null ? "" : pending.dungeon,
                pending == null ? "" : name(data, player.getServer(), pending.initiator), joined,
                pending != null && !isInitiator && !pending.accepted.contains(player.getUUID()), isInitiator);
    }

    public static void sync(ServerPlayer player) { ModNetwork.syncParty(player); }

    private static String name(PartySavedData data, MinecraftServer server, UUID id) {
        ServerPlayer online = server.getPlayerList().getPlayer(id);
        return online == null ? data.names.getOrDefault(id, id.toString()) : online.getGameProfile().getName();
    }

    private static String memberDetail(PartySavedData partyData, MinecraftServer server, UUID id) {
        PlayerProgress progress = PlayerProgressSavedData.get(server).get(id);
        List<String> subclasses = new ArrayList<>();
        PlayerClass playerClass = PlayerClassRegistry.get(progress.playerClassId());
        if (playerClass != null) {
            playerClass.skills().stream()
                    .filter(skill -> skill.effect() == SkillEffect.CLASS_SUBCLASS && progress.hasSkill(skill.id()))
                    .map(skill -> skill.displayName()).findFirst().ifPresent(subclasses::add);
        }
        GeneralSkillTree.INSTANCE.skills().stream()
                .filter(skill -> skill.effect() == SkillEffect.GENERAL_SUBCLASS && progress.hasSkill(skill.id()))
                .map(skill -> skill.displayName()).findFirst().ifPresent(subclasses::add);
        return name(partyData, server, id) + ": Level " + progress.level()
                + (subclasses.isEmpty() ? "" : " " + String.join(" ", subclasses));
    }

    private static void syncParty(MinecraftServer server, Set<UUID> party) {
        party.forEach(id -> { ServerPlayer player = server.getPlayerList().getPlayer(id); if (player != null) sync(player); });
    }

    private static void notifyParty(MinecraftServer server, Set<UUID> party, String text) {
        party.forEach(id -> { ServerPlayer player = server.getPlayerList().getPlayer(id); if (player != null) message(player, text); });
    }

    private static void message(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }
}
