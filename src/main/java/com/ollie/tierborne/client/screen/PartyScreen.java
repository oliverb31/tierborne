package com.ollie.tierborne.client.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ollie.tierborne.client.ClientPartyState;
import com.ollie.tierborne.network.ModNetwork;
import com.ollie.tierborne.network.PartyActionPacket;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;

public final class PartyScreen extends Screen {
    private EditBox inviteName;
    private Button inviteButton;
    private Button acceptButton;
    private Button declineButton;
    private Button leaveButton;
    private Button joinButton;
    private Button beginButton;
    private Button cancelButton;

    public PartyScreen() {
        super(Component.literal("Party"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int contentWidth = Math.min(420, width - 40);
        int left = center - contentWidth / 2;
        int inputWidth = Math.max(120, contentWidth - 94);

        inviteName = new EditBox(font, left, 68, inputWidth, 20, Component.literal("Player name"));
        inviteName.setMaxLength(64);
        inviteName.setResponder(value -> refreshButtons());
        addRenderableWidget(inviteName);
        inviteButton = addRenderableWidget(new Button(left + inputWidth + 6, 68, 88, 20,
                Component.literal("Invite"), button -> invite()));
        addOnlinePlayerShortcuts(left, contentWidth);

        acceptButton = addRenderableWidget(new Button(center - 103, 126, 98, 20,
                Component.literal("Accept"), button -> send("accept", "")));
        declineButton = addRenderableWidget(new Button(center + 5, 126, 98, 20,
                Component.literal("Decline"), button -> send("decline", "")));
        leaveButton = addRenderableWidget(new Button(left, height - 42, 100, 20,
                Component.literal("Leave Party"), button -> send("leave", "")));
        joinButton = addRenderableWidget(new Button(center - 50, height - 42, 100, 20,
                Component.literal("Join Dungeon"), button -> send("join", "")));
        beginButton = addRenderableWidget(new Button(left + contentWidth - 100, height - 42, 100, 20,
                Component.literal("Start Dungeon"), button -> send("begin", "")));
        cancelButton = addRenderableWidget(new Button(left + contentWidth - 100, height - 66, 100, 20,
                Component.literal("Cancel"), button -> send("cancel", "")));
        refreshButtons();
    }

    private void addOnlinePlayerShortcuts(int left, int contentWidth) {
        if (minecraft == null || minecraft.getConnection() == null || minecraft.player == null) return;
        List<String> candidates = minecraft.getConnection().getOnlinePlayers().stream()
                .map(PlayerInfo::getProfile)
                .map(profile -> profile.getName())
                .filter(name -> !name.equalsIgnoreCase(minecraft.player.getGameProfile().getName()))
                .filter(name -> ClientPartyState.members().stream().noneMatch(name::equalsIgnoreCase))
                .sorted(Comparator.comparing(String::toLowerCase))
                .limit(4)
                .toList();
        if (candidates.isEmpty()) return;
        int gap = 4;
        int buttonWidth = Math.max(60, (contentWidth - gap * (candidates.size() - 1)) / candidates.size());
        for (int index = 0; index < candidates.size(); index++) {
            String name = candidates.get(index);
            addRenderableWidget(new Button(left + index * (buttonWidth + gap), 94, buttonWidth, 18,
                    Component.literal(name), button -> inviteName.setValue(name)));
        }
    }

    @Override
    public void tick() {
        inviteName.tick();
        refreshButtons();
    }

    private void refreshButtons() {
        if (inviteButton == null) return;
        boolean hasInvite = !ClientPartyState.invitedBy().isEmpty();
        inviteButton.active = !inviteName.getValue().trim().isEmpty();
        acceptButton.visible = hasInvite;
        acceptButton.active = hasInvite;
        declineButton.visible = hasInvite;
        declineButton.active = hasInvite;
        leaveButton.active = ClientPartyState.members().size() > 1;
        joinButton.visible = ClientPartyState.canJoin();
        joinButton.active = ClientPartyState.canJoin();
        beginButton.visible = ClientPartyState.canBegin();
        beginButton.active = ClientPartyState.canBegin();
        cancelButton.visible = ClientPartyState.canBegin();
        cancelButton.active = ClientPartyState.canBegin();
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        renderBackground(poseStack);
        GuiComponent.fill(poseStack, 0, 0, width, height, RpgUi.BACKDROP);
        RpgUi.panel(poseStack, 10, 10, width - 10, height - 10);
        RpgTabBar.render(poseStack, font, width, 15, RpgTab.PARTY, mouseX, mouseY);
        GuiComponent.fill(poseStack, 20, 44, width - 20, 45, RpgUi.GOLD_DARK);

        int center = width / 2;
        int contentWidth = Math.min(420, width - 40);
        int left = center - contentWidth / 2;
        drawString(poseStack, font, Component.literal("INVITE A PLAYER"), left, 55, RpgUi.GOLD);

        int memberTop = ClientPartyState.invitedBy().isEmpty() ? 124 : 158;
        if (!ClientPartyState.invitedBy().isEmpty()) {
            RpgUi.panel(poseStack, center - 150, 116, center + 150, 151);
            drawCenteredString(poseStack, font,
                    Component.literal("Invite from " + ClientPartyState.invitedBy()),
                    center, 120, RpgUi.GOLD);
        }

        int columnWidth = ClientPartyState.canBegin() ? contentWidth / 2 - 6 : contentWidth;
        RpgUi.panel(poseStack, left, memberTop, left + columnWidth, height - 72);
        drawCenteredString(poseStack, font, Component.literal("PARTY MEMBERS"),
                left + columnWidth / 2, memberTop + 9, RpgUi.GOLD);
        int y = memberTop + 27;
        for (String member : ClientPartyState.memberDetails()) {
            drawCenteredString(poseStack, font, Component.literal("• " + member),
                    left + columnWidth / 2, y, RpgUi.TEXT);
            y += 13;
        }

        if (ClientPartyState.canBegin()) {
            int joinedLeft = left + columnWidth + 12;
            RpgUi.panel(poseStack, joinedLeft, memberTop, left + contentWidth, height - 72);
            drawCenteredString(poseStack, font, Component.literal("DUNGEON READY"),
                    joinedLeft + columnWidth / 2, memberTop + 9, RpgUi.GOLD);
            int joinedY = memberTop + 27;
            for (String member : ClientPartyState.joinedMembers()) {
                drawCenteredString(poseStack, font, Component.literal("✓ " + member),
                        joinedLeft + columnWidth / 2, joinedY, RpgUi.UNLOCKED);
                joinedY += 13;
            }
        }

        if (!ClientPartyState.pendingDungeon().isEmpty()) {
            drawCenteredString(poseStack, font,
                    Component.literal("Pending: " + ClientPartyState.pendingDungeon()),
                    center, height - 64, RpgUi.MUTED);
        }
        super.render(poseStack, mouseX, mouseY, partialTick);
        if (inviteName.getValue().isEmpty() && !inviteName.isFocused()) {
            drawString(poseStack, font, Component.literal("Online player name"),
                    left + 5, 74, RpgUi.MUTED);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == 257 || keyCode == 335) && inviteName.isFocused()
                && !inviteName.getValue().trim().isEmpty()) {
            invite();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && RpgTabBar.mouseClicked(mouseX, mouseY, width, 15, RpgTab.PARTY)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void invite() {
        String name = inviteName.getValue().trim();
        if (name.isEmpty()) return;
        send("invite", name);
        inviteName.setValue("");
    }

    private static void send(String action, String value) {
        ModNetwork.CHANNEL.sendToServer(new PartyActionPacket(action, value));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
