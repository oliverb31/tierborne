package com.ollie.tierborne.client.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ollie.tierborne.kingdom.KingdomBlueprint;
import com.ollie.tierborne.network.KingdomActionPacket;
import com.ollie.tierborne.network.KingdomActionPacket.Action;
import com.ollie.tierborne.network.KingdomScreenPacket;
import com.ollie.tierborne.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.UUID;

public final class KingdomScreen extends Screen {
    private final BlockPos hall;
    private CompoundTag state;
    private boolean construction;
    private boolean resources;
    private boolean ongoing;
    private String kingdomName = "";
    private String capitalName = "";
    private String inviteName = "";
    private String localMessage = "";
    private String blueprint = "";
    private int selectedCitizen;
    private int selectedBuilder;
    private int rotation;
    private int statusTicks;
    private int projectPage;
    private UUID selectedProject;
    private EditBox primary;
    private EditBox secondary;

    private KingdomScreen(BlockPos hall, CompoundTag state) {
        super(Component.literal("Town Hall"));
        this.hall = hall;
        this.state = state;
    }

    public static void receive(KingdomScreenPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (packet.state() == null || minecraft.level == null) return;
        if (packet.open()) {
            minecraft.setScreen(new KingdomScreen(packet.hall(), packet.state()));
        } else if (packet.state().getBoolean("PlotResult")) {
            KingdomSurvey.receiveResult(packet.hall(), packet.state());
        } else if (minecraft.screen instanceof KingdomScreen screen && screen.hall.equals(packet.hall())) {
            screen.apply(packet.state());
        }
    }

    private void apply(CompoundTag update) {
        state = update;
        if (state.contains("SurveySlot", Tag.TAG_INT)) {
            KingdomSurvey.pick(this, state.getInt("SurveySlot"));
            return;
        }
        selectedProject = state.hasUUID("Project") ? state.getUUID("Project") : null;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        primary = null;
        secondary = null;
        int left = left();
        int top = top();
        int inner = panelWidth() - 24;
        button(left + 12, top + 192, 76, "Refresh", () -> send(Action.REFRESH, "", ""));
        boolean dashboard = !construction && !resources;
        if (dashboard && state.contains("Territory")) {
            CompoundTag territory = state.getCompound("Territory");
            button(left + 93, top + 192, 90, KingdomSurvey.borderShown(territory) ? "Hide Border" : "Show Border", () -> {
                KingdomSurvey.toggleBorder(territory);
                rebuildWidgets();
            });
        }
        if (dashboard && state.getBoolean("Ruler")) {
            button(left + 188, top + 192, 115, "Reclaim Ruler's Staff", () -> send(Action.CLAIM_STAFF, "", ""));
        }
        if (state.getBoolean("Recover")) {
            button(left + 12, top + 76, inner, "Restore Town Hall here", () -> send(Action.REBIND, "", ""));
        } else if (!state.getBoolean("Founded")) {
            primary = input(left + 12, top + 108, inner, 32, "Kingdom name", kingdomName, value -> kingdomName = value);
            secondary = input(left + 12, top + 132, inner, 32, "Capital name", capitalName, value -> capitalName = value);
            button(left + 12, top + 157, inner, "Found Kingdom",
                    () -> send(Action.FOUND, kingdomName, capitalName)).active = state.getString("Blocker").isEmpty();
        } else {
            int nav = (inner - 8) / 3;
            button(left + 12, top + 48, nav, "Dashboard", () -> switchPage(false, false)).active = !dashboard;
            button(left + 16 + nav, top + 48, nav, "Construction", () -> switchPage(true, false)).active = !construction;
            if (dashboard && state.getBoolean("Citizen")) {
                button(left + 20 + nav * 2, top + 48, nav, "Resources", () -> switchPage(false, true));
            }
            if (construction) constructionWidgets(left, top, inner);
            else if (dashboard) councilWidgets(left, top, inner);
        }
    }

    private void councilWidgets(int left, int top, int inner) {
        if (state.getBoolean("Invited")) {
            button(left + 12, top + 108, inner, "Accept citizenship", () -> send(Action.ACCEPT, "", ""));
        }
        if (!state.getBoolean("Ruler")) return;
        primary = input(left + 12, top + 109, inner - 74, 16, "Online player's name", inviteName, value -> inviteName = value);
        button(left + 14 + inner - 74, top + 109, 72, "Invite", () -> send(Action.INVITE, inviteName, ""));
        List<CompoundTag> citizens = citizens();
        if (!citizens.isEmpty()) {
            int selection = Math.floorMod(selectedCitizen, citizens.size());
            CompoundTag candidate = citizens.get(selection);
            button(left + 12, top + 135, inner - 74, font.plainSubstrByWidth(candidate.getString("Name"), inner - 82),
                    () -> {
                        selectedCitizen++;
                        rebuildWidgets();
                    });
            button(left + 14 + inner - 74, top + 135, 72, "Appoint",
                    () -> send(Action.APPOINT_CONSTRUCTION_MINISTER, candidate.getUUID("Id").toString(), ""));
        }
        if (state.contains("Minister")) {
            button(left + 12, top + 159, 115, "Remove Minister", () -> send(Action.REMOVE_CONSTRUCTION_MINISTER, "", ""));
        }
    }

    private void constructionWidgets(int left, int top, int inner) {
        int half = (inner - 4) / 2;
        button(left + 12, top + 72, half, "New Project", () -> changeConstructionTab(false)).active = ongoing;
        button(left + 16 + half, top + 72, half, "Ongoing Projects", () -> changeConstructionTab(true)).active = !ongoing;
        if (!ongoing || selectedProject != null) buildWidgets(left, top, inner);
        else projectListWidgets(left, top, inner);
    }

    private void projectListWidgets(int left, int top, int inner) {
        var projects = state.getList("Projects", Tag.TAG_COMPOUND);
        int lastPage = Math.max(0, (projects.size() - 1) / 3);
        projectPage = Math.min(projectPage, lastPage);
        for (int row = 0; row < 3 && projectPage * 3 + row < projects.size(); row++) {
            CompoundTag project = projects.getCompound(projectPage * 3 + row);
            String plot = NbtUtils.readBlockPos(project.getCompound("Origin")).toShortString();
            String label = "Granary at " + plot + "  •  " + project.getString("Status");
            button(left + 12, top + 94 + row * 22, inner, font.plainSubstrByWidth(label, inner - 8),
                    () -> send(Action.OPEN_PROJECT, project.getUUID("Id").toString(), ""));
        }
        if (lastPage > 0) {
            button(left + 12, top + 159, 70, "Previous", () -> changeProjectPage(-1)).active = projectPage > 0;
            button(left + 87, top + 159, 70, "Next", () -> changeProjectPage(1)).active = projectPage < lastPage;
        }
    }

    private void changeProjectPage(int step) {
        projectPage += step;
        rebuildWidgets();
    }

    private void changeConstructionTab(boolean showOngoing) {
        ongoing = showOngoing;
        selectedProject = null;
        localMessage = "";
        rebuildWidgets();
    }

    private void buildWidgets(int left, int top, int inner) {
        if (ongoing && selectedProject != null) {
            String id = selectedProject.toString();
            int actionWidth = (inner - 8) / 3;
            if (state.getBoolean("Citizen") && !state.getBoolean("Funded")) {
                button(left + 12, top + 158, actionWidth, "Deposit items", () -> send(Action.DEPOSIT, id, ""));
            }
            if (state.getBoolean("CanCommission")) {
                crewWidgets(left, top, inner, id);
                if (!state.getBoolean("Started")) {
                    button(left + 16 + actionWidth, top + 158, actionWidth,
                            actionWidth >= 106 ? "Start Construction" : "Start Build", () -> send(Action.START, id, ""))
                            .active = state.getBoolean("Funded") && state.getInt("Builders") > 0;
                }
                button(left + inner + 12 - actionWidth, top + 158, actionWidth, "Cancel project", () -> {
                    minecraft.setScreen(new net.minecraft.client.gui.screens.ConfirmScreen(confirmed -> {
                        minecraft.setScreen(this);
                        if (confirmed) send(Action.CANCEL, id, "");
                    }, Component.literal("Cancel granary project?"),
                            Component.literal("Unused materials go to you. Completed blocks stay in place.")));
                });
            }
            button(left + 93, top + 192, 86, "Project List", () -> changeConstructionTab(true));
        } else if (state.getBoolean("CanCommission") && blueprint.isEmpty()) {
            button(left + 12, top + 103, inner, "Select Granary", () -> {
                blueprint = KingdomBlueprint.GRANARY_ID;
                rebuildWidgets();
            });
        } else if (state.getBoolean("CanCommission")) {
            button(left + inner - 70, top + 103, 82, "Rotate " + (rotation * 90) + "°", () -> {
                rotation = (rotation + 1) % 4;
                rebuildWidgets();
            });
            button(left + 12, top + 103, inner - 86, "Preview Granary", () -> minecraft.setScreen(new KingdomBlueprintPreview(this)));
            button(left + 12, top + 130, inner, "Pick plot in world", () -> send(Action.SURVEY, blueprint, ""));
        }
    }

    private void crewWidgets(int left, int top, int inner, String project) {
        var workers = state.getList("Crew", Tag.TAG_COMPOUND);
        if (workers.isEmpty()) return;
        CompoundTag worker = workers.getCompound(Math.floorMod(selectedBuilder, workers.size()));
        boolean assigned = worker.getBoolean("Assigned");
        boolean busy = worker.getBoolean("Busy");
        String name = (assigned ? "Assigned: " : busy ? "Busy: " : "Available: ") + worker.getString("Name");
        button(left + 12, top + 128, inner - 83, font.plainSubstrByWidth(name + "  >", inner - 92), () -> {
            selectedBuilder++;
            rebuildWidgets();
        });
        button(left + inner - 68, top + 128, 80, assigned ? "Remove" : "Assign",
                () -> send(assigned ? Action.REMOVE_BUILDER : Action.ASSIGN_BUILDER, project, worker.getUUID("Id").toString()))
                .active = !busy;
    }

    int surveyRotation() {
        return rotation;
    }

    CompoundTag surveyTerritory() {
        return state.getCompound("Territory");
    }

    void endSurvey() {
        send(Action.CLEAR_SURVEY, "", "");
    }

    void pickPlot(BlockPos position) {
        ModNetwork.CHANNEL.sendToServer(new KingdomActionPacket(hall, Action.COMMISSION, blueprint, "", position, rotation));
    }

    BlockPos surveyHall() {
        return hall;
    }

    void plotConfirmed(CompoundTag update) {
        construction = true;
        resources = false;
        ongoing = true;
        state = update;
        selectedProject = null;
        var projects = state.getList("Projects", Tag.TAG_COMPOUND);
        projectPage = Math.max(0, (projects.size() - 1) / 3);
        minecraft.setScreen(this);
    }

    private void switchPage(boolean build, boolean stockpile) {
        construction = build;
        resources = stockpile;
        selectedProject = null;
        localMessage = "";
        rebuildWidgets();
    }

    private List<CompoundTag> citizens() {
        return state.getList("Citizens", Tag.TAG_COMPOUND).stream().map(tag -> (CompoundTag) tag).toList();
    }

    private EditBox input(int x, int y, int width, int length, String hint, String value,
                          java.util.function.Consumer<String> change) {
        EditBox box = new EditBox(font, x, y, width, 20, Component.literal(hint));
        box.setMaxLength(length);
        box.setSuggestion(value.isEmpty() ? hint : "");
        box.setValue(value);
        box.setResponder(text -> {
            box.setSuggestion(text.isEmpty() ? hint : "");
            change.accept(text);
        });
        return addRenderableWidget(box);
    }

    private Button button(int x, int y, int width, String label, Runnable action) {
        return addRenderableWidget(new Button(x, y, width, 20, Component.literal(label), button -> action.run()));
    }

    private void send(Action action, String first, String second) {
        localMessage = "";
        if (action == Action.REFRESH && selectedProject != null) first = selectedProject.toString();
        ModNetwork.CHANNEL.sendToServer(new KingdomActionPacket(hall, action, first, second, BlockPos.ZERO, 0));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        int left = left();
        int top = top();
        RpgUi.panel(pose, left, top, left + panelWidth(), top + 218);
        String name = state.getBoolean("Founded") ? state.getString("Kingdom") : "Town Hall";
        line(pose, name, 11, RpgUi.GOLD);
        if (state.contains("Territory")) {
            var territory = state.getCompound("Territory");
            line(pose, (state.getBoolean("Founded") ? state.getString("Capital") + "  •  " : "")
                    + territory.getInt("Side") + " × " + territory.getInt("Side") + " blocks"
                    + "  •  NW " + territory.getInt("X") + ", " + territory.getInt("Z"), 26, RpgUi.TEXT);
        }
        if (state.getBoolean("Recover")) {
            line(pose, "Replace the missing hall for " + state.getString("Capital") + ".", 49, RpgUi.TEXT);
        } else if (!state.getBoolean("Founded")) {
            paragraph(pose, state.getString("Blocker"), 48);
            if (state.getString("Blocker").isEmpty()) {
                line(pose, "Founding citizens with claimed beds: " + state.getInt("Residents"), 49, RpgUi.TEXT);
                line(pose, "Confirming makes this village your capital.", 66, RpgUi.MUTED);
            }
        } else if (construction) {
            renderConstruction(pose);
        } else if (resources) {
            line(pose, "Kingdom Resources", 77, RpgUi.GOLD);
            line(pose, "Shared stockpile deposits are planned.", 96, RpgUi.TEXT);
            var reserved = state.getList("ReservedResources", Tag.TAG_COMPOUND);
            line(pose, reserved.isEmpty() ? "No materials are currently reserved." : "Reserved in project funds", 113, RpgUi.MUTED);
            for (int index = 0; index < reserved.size() && index < 5; index++) {
                var material = reserved.getCompound(index);
                line(pose, materialName(material) + " × " + material.getInt("Count"), 125 + 11 * index, RpgUi.TEXT);
            }
        } else {
            line(pose, "Residents: " + state.getInt("Residents") + "  •  Players: " + state.getInt("PlayerCitizens"), 75, RpgUi.TEXT);
            line(pose, "Minister of Construction and Housing: "
                    + (state.contains("Minister") ? state.getString("Minister") : "Vacant"), 89, RpgUi.MUTED);
        }
        String message = localMessage.isEmpty() ? state.getString("Message") : localMessage;
        if (!message.isEmpty()) {
            line(pose, message, 182, RpgUi.GOLD);
            if (mouseY >= top + 180 && mouseY <= top + 191) {
                renderTooltip(pose, font.split(Component.literal(message), 220), mouseX, mouseY);
            }
        }
        super.render(pose, mouseX, mouseY, partialTick);
    }

    private void renderConstruction(PoseStack pose) {
        if (!ongoing) {
            if (!blueprint.isEmpty()) line(pose, "Granary  •  5 × 5 plot  •  communal barrel storage", 157, RpgUi.MUTED);
            else if (!state.getBoolean("CanCommission")) line(pose, "Only the ruler or a player minister can open a new project.", 104, RpgUi.TEXT);
            return;
        }
        if (selectedProject == null) {
            if (state.getList("Projects", Tag.TAG_COMPOUND).isEmpty()) line(pose, "No ongoing projects.", 103, RpgUi.TEXT);
            return;
        }
        line(pose, "Granary  •  " + state.getString("Status") + "  •  " + state.getInt("Placed") + "/" + state.getInt("Total"), 95, RpgUi.TEXT);
        int seconds = state.getInt("RemainingSeconds");
        line(pose, "Builders: " + state.getInt("Builders") + "/" + state.getInt("CrewLimit")
                + "  •  " + (seconds < 0 ? "Assign a builder for an estimate" : formatTime(seconds) + " of build time remaining"),
                105, RpgUi.MUTED);
        if (state.getBoolean("Funded")) return;
        int index = 0;
        for (Tag tag : state.getList("Materials", Tag.TAG_COMPOUND)) {
            CompoundTag material = (CompoundTag) tag;
            String label = materialName(material);
            int column = (panelWidth() - 24) / 4;
            String count = " " + material.getInt("Funded") + "/" + material.getInt("Needed");
            String labelWithCount = font.plainSubstrByWidth(label, Math.max(0, column - 4 - font.width(count))) + count;
            drawString(pose, font, labelWithCount,
                    left() + 12 + column * index, top() + 116, RpgUi.TEXT);
            index++;
        }
    }

    private static String materialName(CompoundTag material) {
        String resource = material.getString("Item");
        ResourceLocation key = ResourceLocation.tryParse(resource);
        var item = key == null ? null : ForgeRegistries.ITEMS.getValue(key);
        return item == null ? resource : item.getDescription().getString();
    }

    private static String formatTime(int seconds) {
        return seconds < 60 ? seconds + "s" : seconds / 60 + "m " + seconds % 60 + "s";
    }

    @Override
    public void tick() {
        if (primary != null) primary.tick();
        if (secondary != null) secondary.tick();
        if (!construction || !ongoing || selectedProject == null || !state.getBoolean("Started") || minecraft.player == null) return;
        if (++statusTicks % 40 == 0 && (nearby(hall)
                || (state.contains("ProjectOrigin") && nearby(NbtUtils.readBlockPos(state.getCompound("ProjectOrigin")))))) {
            send(Action.REFRESH, "", "");
        }
    }

    private boolean nearby(BlockPos position) {
        return minecraft.player.distanceToSqr(position.getX() + 0.5, position.getY() + 0.5, position.getZ() + 0.5) <= 64;
    }

    private void paragraph(PoseStack pose, String text, int y) {
        for (var part : font.split(Component.literal(text), panelWidth() - 24)) {
            font.draw(pose, part, left() + 12, top() + y, RpgUi.MUTED);
            y += 11;
        }
    }

    private void line(PoseStack pose, String text, int y, int colour) {
        drawString(pose, font, font.plainSubstrByWidth(text, panelWidth() - 24), left() + 12, top() + y, colour);
    }

    private int panelWidth() {
        return Math.min(360, width - 12);
    }

    private int left() {
        return (width - panelWidth()) / 2;
    }

    private int top() {
        return Math.max(0, (height - 218) / 2);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
