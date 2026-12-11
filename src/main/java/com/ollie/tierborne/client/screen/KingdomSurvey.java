package com.ollie.tierborne.client.screen;

import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.item.ModItems;
import com.ollie.tierborne.kingdom.KingdomBlueprint;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = Tierborne.MOD_ID, value = Dist.CLIENT)
public final class KingdomSurvey {
    private static final int BORDER_RADIUS = 80;
    private static final int BORDER_SEGMENT = 4;
    private static ClientLevel world;
    private static KingdomScreen picker;
    private static CompoundTag toggledBorder;
    private static CompoundTag expansionPreview;
    private static int expansionPreviewTicks;
    private static int pickTicks;
    private static int previousSlot;
    private static int toolSlot;
    private static int responseTicks;

    static void pick(KingdomScreen screen, int slot) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || slot < 0 || slot > 8) return;
        world = minecraft.level;
        picker = screen;
        previousSlot = minecraft.player.getInventory().selected;
        toolSlot = slot;
        minecraft.player.getInventory().selected = slot;
        pickTicks = 2400;
        responseTicks = 0;
        minecraft.setScreen(null);
        minecraft.player.displayClientMessage(
                Component.literal("R: Rotate  •  Right-click: Select plot  •  Sneak + right-click: Cancel"), true);
    }

    static boolean borderShown(CompoundTag territory) {
        return world == Minecraft.getInstance().level && territory.equals(toggledBorder);
    }

    static void toggleBorder(CompoundTag territory) {
        Minecraft minecraft = Minecraft.getInstance();
        if (borderShown(territory)) {
            toggledBorder = null;
            return;
        }
        world = minecraft.level;
        toggledBorder = territory.copy();
        if (minecraft.player != null) {
            minecraft.player.displayClientMessage(Component.literal("Kingdom border shown. Walk toward the gold outline."), true);
        }
    }

    static void refreshBorder(CompoundTag previous, CompoundTag current) {
        if (borderShown(previous)) toggledBorder = current.copy();
    }

    static void previewBorder(CompoundTag territory) {
        world = Minecraft.getInstance().level;
        expansionPreview = territory.copy();
        expansionPreviewTicks = 300;
    }

    static void clearPreview() {
        expansionPreview = null;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKey(InputEvent.Key event) {
        if (event.getKey() != GLFW.GLFW_KEY_R || event.getAction() != GLFW.GLFW_PRESS) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (picker == null || world != minecraft.level || minecraft.screen != null || !holdingPlotTool(minecraft)) return;
        int degrees = picker.rotateBlueprint();
        minecraft.player.displayClientMessage(
                Component.literal("Rotation: " + degrees + "°  •  R: Rotate  •  Right-click: Select plot"), true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (picker == null || world != minecraft.level || !holdingPlotTool(minecraft) || !event.isUseItem()) return;
        event.setSwingHand(false);
        event.setCanceled(true);
        if (minecraft.player.isShiftKeyDown()) {
            if (responseTicks == 0) {
                KingdomScreen screen = picker;
                finishPick(minecraft);
                screen.endSurvey();
                minecraft.setScreen(screen);
            }
            return;
        }
        if (responseTicks > 0) return;
        BlockPos target = target(minecraft);
        if (target == null) {
            minecraft.player.displayClientMessage(Component.literal("Choose the top face of a ground block."), true);
            return;
        }
        responseTicks = 100;
        picker.pickPlot(target);
    }

    static void receiveResult(BlockPos hall, CompoundTag state) {
        Minecraft minecraft = Minecraft.getInstance();
        if (picker == null || minecraft.player == null || world != minecraft.level || !picker.surveyHall().equals(hall)) return;
        responseTicks = 0;
        if (state.getBoolean("PlotConfirmed")) {
            KingdomScreen screen = picker;
            finishPick(minecraft);
            screen.plotConfirmed(state);
        } else {
            minecraft.player.displayClientMessage(Component.literal(state.getString("Message")), true);
        }
    }

    private static void finishPick(Minecraft minecraft) {
        picker = null;
        responseTicks = 0;
        if (minecraft.player.getInventory().selected == toolSlot) minecraft.player.getInventory().selected = previousSlot;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (world != minecraft.level || minecraft.player == null) {
            world = minecraft.level;
            picker = null;
            toggledBorder = null;
            expansionPreview = null;
            responseTicks = 0;
            return;
        }
        if (picker != null && --pickTicks <= 0) {
            picker.endSurvey();
            finishPick(minecraft);
            minecraft.player.displayClientMessage(Component.literal("Plot survey expired. Start a new survey at the Town Hall."), true);
        }
        if (responseTicks > 0) responseTicks--;
        if (expansionPreview != null && --expansionPreviewTicks <= 0) expansionPreview = null;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) return;
        CompoundTag staffBorder = staffBorder(minecraft);
        CompoundTag manualBorder = world == minecraft.level ? toggledBorder : null;
        CompoundTag proposedBorder = world == minecraft.level ? expansionPreview : null;
        BlockPos livePlot = picker != null && holdingPlotTool(minecraft) ? target(minecraft) : null;
        if (manualBorder == null && staffBorder == null && livePlot == null && proposedBorder == null) return;
        PoseStack pose = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        var buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        if (manualBorder != null) drawBorder(minecraft.level, pose, lines, camera, manualBorder, false);
        if (staffBorder != null && !staffBorder.equals(manualBorder)) {
            drawBorder(minecraft.level, pose, lines, camera, staffBorder, false);
        }
        if (proposedBorder != null) drawBorder(minecraft.level, pose, lines, camera, proposedBorder, true);
        if (livePlot != null) {
            drawPlot(pose, lines, livePlot, picker.surveyRotation(), picker.surveyTerritory());
        }
        pose.popPose();
        buffers.endBatch(RenderType.lines());
    }

    private static CompoundTag staffBorder(Minecraft minecraft) {
        var stack = minecraft.player.getMainHandItem();
        if (!stack.is(ModItems.RULERS_STAFF.get())) stack = minecraft.player.getOffhandItem();
        CompoundTag tag = stack.getTag();
        if (!stack.is(ModItems.RULERS_STAFF.get()) || tag == null || !tag.hasUUID("Ruler")
                || !tag.getUUID("Ruler").equals(minecraft.player.getUUID())
                || !tag.getString("Dimension").equals(minecraft.level.dimension().location().toString())) return null;
        return tag.getCompound("Territory");
    }

    private static boolean holdingPlotTool(Minecraft minecraft) {
        return minecraft.player != null && minecraft.player.getMainHandItem().is(ModItems.KINGDOM_PLOT_TOOL.get());
    }

    private static BlockPos target(Minecraft minecraft) {
        return minecraft.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && hit.getDirection() == Direction.UP ? hit.getBlockPos().above() : null;
    }

    private static void drawBorder(ClientLevel level, PoseStack pose, VertexConsumer lines, Vec3 camera,
                                   CompoundTag area, boolean preview) {
        int x = area.getInt("X");
        int z = area.getInt("Z");
        int width = area.contains("Width") ? area.getInt("Width") : area.getInt("Side");
        int depth = area.contains("Depth") ? area.getInt("Depth") : area.getInt("Side");
        if (width <= 0 || depth <= 0) return;
        drawEdge(level, pose, lines, camera, true, z, x, x + width, preview);
        drawEdge(level, pose, lines, camera, true, z + depth, x, x + width, preview);
        drawEdge(level, pose, lines, camera, false, x, z, z + depth, preview);
        drawEdge(level, pose, lines, camera, false, x + width, z, z + depth, preview);
    }

    private static void drawEdge(ClientLevel level, PoseStack pose, VertexConsumer lines, Vec3 camera,
                                 boolean xAxis, int fixed, int from, int to, boolean preview) {
        if (Math.abs((xAxis ? camera.z : camera.x) - fixed) > BORDER_RADIUS) return;
        double along = xAxis ? camera.x : camera.z;
        int start = Math.max(from, (int) Math.floor(along) - BORDER_RADIUS);
        int end = Math.min(to, (int) Math.ceil(along) + BORDER_RADIUS);
        float red = preview ? 0.19F : 1F;
        float green = preview ? 0.88F : 0.72F;
        float blue = preview ? 1F : 0.19F;
        for (int a = start; a < end; a += BORDER_SEGMENT) {
            int b = Math.min(end, a + BORDER_SEGMENT);
            int x = xAxis ? (a + b) / 2 : fixed;
            int z = xAxis ? fixed : (a + b) / 2;
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue;
            int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            double bottom = Math.min(surface - 4, camera.y - 4);
            double top = Math.max(surface + 16, camera.y + 10);
            LevelRenderer.renderLineBox(pose, lines, xAxis ? a : fixed - 0.015, bottom, xAxis ? fixed - 0.015 : a,
                    xAxis ? b : fixed + 0.015, top, xAxis ? fixed + 0.015 : b, red, green, blue, 0.86F);
            LevelRenderer.renderLineBox(pose, lines, xAxis ? a : fixed - 0.015, surface + 1, xAxis ? fixed - 0.015 : a,
                    xAxis ? b : fixed + 0.015, surface + 1.04, xAxis ? fixed + 0.015 : b, red, green, blue, 1F);
        }
    }

    private static void drawPlot(PoseStack pose, VertexConsumer lines, BlockPos plot, int rotation, CompoundTag area) {
        int x = plot.getX();
        int y = plot.getY();
        int z = plot.getZ();
        int width = KingdomBlueprint.WIDTH;
        boolean inside = area == null || (x >= area.getInt("X") && z >= area.getInt("Z")
                && x + width <= area.getInt("X") + area.getInt("Width")
                && z + width <= area.getInt("Z") + area.getInt("Depth"));
        LevelRenderer.renderLineBox(pose, lines, x, y + 0.02, z, x + width, y + KingdomBlueprint.HEIGHT, z + width,
                inside ? 0.2F : 1F, inside ? 0.95F : 0.25F, 0.28F, 1F);
        double doorX = x + (rotation == 1 ? width : rotation == 3 ? 0 : width / 2.0);
        double doorZ = z + (rotation == 2 ? width : rotation == 0 ? 0 : width / 2.0);
        double halfX = rotation % 2 == 0 ? 0.5 : 0.03;
        double halfZ = rotation % 2 == 0 ? 0.03 : 0.5;
        LevelRenderer.renderLineBox(pose, lines, doorX - halfX, y + 1, doorZ - halfZ,
                doorX + halfX, y + 3, doorZ + halfZ, 0.35F, 0.75F, 1F, 1F);
    }

    private KingdomSurvey() {
    }
}
