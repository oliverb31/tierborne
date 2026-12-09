package com.ollie.tierborne.client.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class KingdomBlueprintPreview extends Screen {
    private final KingdomScreen parent;

    KingdomBlueprintPreview(KingdomScreen parent) {
        super(Component.literal("Storage House Preview"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(new Button(width / 2 - 50, height - 35, 100, 20,
                Component.literal("Back"), button -> onClose()));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        drawCenteredString(pose, font, title, width / 2, 20, RpgUi.GOLD);
        int halfWidth = Math.min(130, width / 2 - 12);
        RpgUi.panel(pose, width / 2 - halfWidth, 39, width / 2 + halfWidth, height - 47);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
