package com.ollie.tierborne.validation;

import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.client.ClientProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Checks client startup and shuts down without opening a saved world. */
@Mod.EventBusSubscriber(modid = Tierborne.MOD_ID, value = Dist.CLIENT)
public final class ClientAuditValidation {
    private static int titleTicks;
    private static int previewTicks;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) throws IOException {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase == TickEvent.Phase.END && minecraft.screen instanceof IceSpikePreviewScreen) {
            if (++previewTicks == 30) {
                try (var screenshot = net.minecraft.client.Screenshot.takeScreenshot(minecraft.getMainRenderTarget())) {
                    screenshot.writeToFile(Path.of("single-ice-spike-preview.png"));
                }
                Files.writeString(Path.of("client-audit-validation.txt"),
                        "PASS: client startup, progression reset, and single ice spike mesh preview rendered.\n");
                minecraft.stop();
            }
            return;
        }
        if (event.phase != TickEvent.Phase.END || !(minecraft.screen instanceof TitleScreen)
                || minecraft.getOverlay() != null || ++titleTicks != 40) return;
        ClientProgress.clear();
        if (!ClientProgress.playerClassId().isEmpty() || !ClientProgress.unlockedSkills().isEmpty()
                || ClientProgress.level() != 1 || ClientProgress.progressionExperience() != 0) {
            throw new IllegalStateException("Client progression reset failed");
        }
        String result = "PASS: client reached the title screen after resource loading; client progress reset checked. "
                + "Gameplay visuals were not exercised.";
        Files.writeString(Path.of("client-audit-validation.txt"), result + System.lineSeparator());
        Tierborne.LOGGER.info(result);
        minecraft.setScreen(new IceSpikePreviewScreen());
    }
}
