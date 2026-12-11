package com.ollie.tierborne.client;

import com.ollie.tierborne.client.screen.DungeonInvitationScreen;
import com.ollie.tierborne.network.SyncPartyPacket;
import net.minecraft.client.Minecraft;

import java.util.List;

public final class ClientPartyState {
    private static List<String> members = List.of();
    private static List<String> memberDetails = List.of();
    private static String invitedBy = "";
    private static String pendingDungeon = "";
    private static String dungeonInitiator = "";
    private static List<String> joinedMembers = List.of();
    private static boolean canJoin;
    private static boolean canBegin;
    private static boolean invitationPromptShown;

    private ClientPartyState() {}

    public static void receive(SyncPartyPacket packet) {
        boolean newInvitation = packet.canJoin()
                && (!canJoin || !packet.pendingDungeon().equals(pendingDungeon));
        members = List.copyOf(packet.members());
        memberDetails = List.copyOf(packet.memberDetails());
        invitedBy = packet.invitedBy();
        pendingDungeon = packet.pendingDungeon();
        dungeonInitiator = packet.dungeonInitiator();
        joinedMembers = List.copyOf(packet.joinedMembers());
        canJoin = packet.canJoin();
        canBegin = packet.canBegin();
        if (newInvitation || !canJoin) invitationPromptShown = false;
    }

    public static List<String> members() { return members; }
    public static List<String> memberDetails() { return memberDetails; }
    public static String invitedBy() { return invitedBy; }
    public static String pendingDungeon() { return pendingDungeon; }
    public static String dungeonInitiator() { return dungeonInitiator; }
    public static List<String> joinedMembers() { return joinedMembers; }
    public static boolean canJoin() { return canJoin; }
    public static boolean canBegin() { return canBegin; }

    public static void tryOpenDungeonInvitation() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!canJoin || invitationPromptShown || minecraft.player == null || minecraft.screen != null) return;
        invitationPromptShown = true;
        minecraft.setScreen(new DungeonInvitationScreen());
    }

    public static void clear() {
        members = List.of();
        memberDetails = List.of();
        invitedBy = "";
        pendingDungeon = "";
        dungeonInitiator = "";
        joinedMembers = List.of();
        canJoin = false;
        canBegin = false;
        invitationPromptShown = false;
    }
}
