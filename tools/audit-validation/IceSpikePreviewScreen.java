package com.ollie.tierborne.validation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.ollie.tierborne.client.OrcModel;
import com.ollie.tierborne.entity.IceMob;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Isolated render preview of the projectile's selected mesh, without a world. */
public final class IceSpikePreviewScreen extends Screen {
    private static final String BASE = "vfx/awakened_mage/sorcery_combo/glacial_spike/glacial_spike";
    private final OrcModel<IceMob> model = new OrcModel<>(
            new ResourceLocation("tierborne", "models/" + BASE + ".bbmodel"));

    public IceSpikePreviewScreen() {
        super(Component.literal("Single ice projectile visual check"));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        fill(pose, 0, 0, width, height, 0xFF172131);
        drawCenteredString(pose, font, "Witch / Iceologer: one static spike mesh", width / 2, 22, 0xFFFFFF);
        drawSpike(pose, width / 3, height / 2, 55.0F);
        drawSpike(pose, width * 2 / 3, height / 2, 125.0F);
        drawCenteredString(pose, font, "View A", width / 3, height - 40, 0xFFFFFF);
        drawCenteredString(pose, font, "View B", width * 2 / 3, height - 40, 0xFFFFFF);
        drawCenteredString(pose, font, "Same central spike; no fan animation or extra spike bones", width / 2,
                height - 22, 0xBBDDEE);
    }

    private void drawSpike(PoseStack pose, int x, int y, float yaw) {
        pose.pushPose();
        pose.translate(x, y, 150);
        float scale = Math.min(width / 5.0F, height / 3.0F);
        pose.scale(scale, scale, scale);
        pose.mulPose(Vector3f.XP.rotationDegrees(-20));
        pose.mulPose(Vector3f.YP.rotationDegrees(yaw));
        pose.scale(-0.65F, -0.65F, 0.65F);
        pose.translate(0, -1.501, 0);
        model.setupManualAnimation("", 0, "h_bone3");
        var buffer = minecraft.renderBuffers().bufferSource();
        model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(
                        new ResourceLocation("tierborne", "textures/" + BASE + ".png"))),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        buffer.endBatch();
        pose.popPose();
    }
}
