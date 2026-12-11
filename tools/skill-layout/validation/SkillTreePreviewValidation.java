package com.ollie.tierborne.validation;

import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.client.ClientProgress;
import com.ollie.tierborne.client.screen.SkillTreeScreen;
import com.ollie.tierborne.playerclass.GeneralSkillTree;
import com.ollie.tierborne.playerclass.PlayerClassRegistry;
import com.ollie.tierborne.playerclass.Skill;
import com.ollie.tierborne.playerclass.SkillTreeDefinition;
import com.ollie.tierborne.playerclass.SkillTreeLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = Tierborne.MOD_ID, value = Dist.CLIENT)
public final class SkillTreePreviewValidation {
    private static final List<SkillTreeDefinition> TREES = new ArrayList<>();
    private static int ticks;
    private static int view;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) throws Exception {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || minecraft.getOverlay() != null) return;
        if (minecraft.screen instanceof TitleScreen && ++ticks == 30) {
            TREES.addAll(PlayerClassRegistry.all());
            TREES.add(GeneralSkillTree.INSTANCE);
            show(minecraft);
        } else if (minecraft.screen instanceof SkillTreeScreen && ++ticks == 20) {
            String name = TREES.get(view / 2).displayName().toLowerCase();
            try (var screenshot = net.minecraft.client.Screenshot.takeScreenshot(minecraft.getMainRenderTarget())) {
                screenshot.writeToFile(Path.of(name + (view % 2 == 0 ? "-root.png" : "-branch.png")));
            }
            if (++view == TREES.size() * 2) {
                ClientProgress.clear();
                Files.writeString(Path.of("result.txt"),
                        "PASS: all seven skill trees loaded their layout and rendered root and branch views.\n");
                minecraft.stop();
            } else {
                show(minecraft);
            }
        }
    }

    private static void show(Minecraft minecraft) throws Exception {
        ticks = 0;
        SkillTreeDefinition tree = TREES.get(view / 2);
        for (Skill skill : tree.skills()) {
            if (!SkillTreeLayout.contains(skill.id())) throw new IllegalStateException("Missing layout: " + skill.id());
        }
        ClientProgress.clear();
        var selectedClass = ClientProgress.class.getDeclaredField("playerClassId");
        selectedClass.setAccessible(true);
        selectedClass.set(null, view / 2 < PlayerClassRegistry.all().size()
                ? PlayerClassRegistry.all().get(view / 2).id() : "mage");
        SkillTreeScreen screen = new SkillTreeScreen(tree == GeneralSkillTree.INSTANCE);
        minecraft.setScreen(screen);
        set(screen, "zoom", 0.6D);
        if (view % 2 == 1) {
            Skill focus = tree.skills().stream().max(Comparator.comparingDouble(
                    skill -> SkillTreeLayout.position(skill).y())).orElseThrow();
            set(screen, "horizontalOffset", -SkillTreeLayout.position(focus).x());
            set(screen, "scrollOffset", -SkillTreeLayout.position(focus).y() + 110);
        }
    }

    private static void set(SkillTreeScreen screen, String field, double value) throws Exception {
        var member = SkillTreeScreen.class.getDeclaredField(field);
        member.setAccessible(true);
        member.setDouble(screen, value);
    }
}
