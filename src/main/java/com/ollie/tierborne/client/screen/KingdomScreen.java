package com.ollie.tierborne.client.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ollie.tierborne.kingdom.KingdomBlueprint;
import com.ollie.tierborne.kingdom.KingdomOffice;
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
    private enum Page { DASHBOARD, GOVERNMENT, CONSTRUCTION, RESOURCES, PROGRESSION }

    private final BlockPos hall;
    private CompoundTag state;
    private Page page = Page.DASHBOARD;
    private boolean ongoing;
    private boolean materialsView;
    private String kingdomName = "";
    private String capitalName = "";
    private String inviteName = "";
    private String localMessage = "";
    private String blueprint = "";
    private KingdomOffice fillingOffice;
    private Boolean npcCandidates;
    private int candidatePage;
    private int selectedBuilder;
    private int rotation;
    private int statusTicks;
    private int projectPage;
    private UUID selectedProject;
    private String expansionDirection = "";
    private String expansionKey = "";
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
        if (state.contains("Territory") && update.contains("Territory")) {
            KingdomSurvey.refreshBorder(state.getCompound("Territory"), update.getCompound("Territory"));
        }
        state = update;
        if (state.contains("SurveySlot", Tag.TAG_INT)) {
            KingdomSurvey.pick(this, state.getInt("SurveySlot"));
            return;
        }
        selectedProject = state.hasUUID("Project") ? state.getUUID("Project") : null;
        expansionDirection = state.getString("ExpansionDirection");
        expansionKey = state.getString("ExpansionKey");
        if (state.contains("ExpansionPreview")) KingdomSurvey.previewBorder(state.getCompound("ExpansionPreview"));
        else if (state.getBoolean("ExpansionUsed")) KingdomSurvey.clearPreview();
        if (fillingOffice != null && !minister(fillingOffice).isEmpty()) {
            fillingOffice = null;
            npcCandidates = null;
        }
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
        boolean dashboard = page == Page.DASHBOARD;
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
            boolean citizen = state.getBoolean("Citizen");
            int tabs = citizen ? 4 : 3;
            int nav = (inner - 4 * (tabs - 1)) / tabs;
            navButton(left + 12, top + 48, nav, "Dashboard", Page.DASHBOARD);
            navButton(left + 16 + nav, top + 48, nav, "Government", Page.GOVERNMENT);
            navButton(left + 20 + nav * 2, top + 48, nav, "Construction", Page.CONSTRUCTION);
            if (citizen) navButton(left + 24 + nav * 3, top + 48, nav, "Resources", Page.RESOURCES);
            switch (page) {
                case CONSTRUCTION -> constructionWidgets(left, top, inner);
                case GOVERNMENT -> governmentWidgets(left, top, inner);
                case DASHBOARD -> dashboardWidgets(left, top, inner);
                case PROGRESSION -> progressionWidgets(left, top, inner);
                case RESOURCES -> { }
            }
        }
    }

    private void navButton(int x, int y, int width, String label, Page destination) {
        button(x, y, width, label, () -> switchPage(destination)).active = page != destination;
    }

    private void dashboardWidgets(int left, int top, int inner) {
        if (state.getBoolean("Invited")) {
            button(left + 12, top + 108, inner, "Accept citizenship", () -> send(Action.ACCEPT, "", ""));
        }
        if (state.getBoolean("Citizen")) {
            button(left + 12, top + 137, inner, "Town Progression", () -> switchPage(Page.PROGRESSION));
        }
        if (!state.getBoolean("Ruler")) return;
        primary = input(left + 12, top + 109, inner - 74, 16, "Online player's name", inviteName, value -> inviteName = value);
        button(left + 14 + inner - 74, top + 109, 72, "Invite", () -> send(Action.INVITE, inviteName, ""));
    }

    private void progressionWidgets(int left, int top, int inner) {
        if (!state.getBoolean("Ruler")) return;
        if ("Available".equals(state.getString("ExpeditionStatus"))) {
            button(left + 12, top + 103, inner, "Commission Orc Expedition", () -> send(Action.COMMISSION_EXPEDITION, "", ""));
        }
        if (state.getInt("TownHallLevel") < 2) {
            button(left + 12, top + 158, inner, "Upgrade Town Hall", () -> send(Action.UPGRADE_TOWN_HALL, "", ""))
                    .active = state.getBoolean("HasStorageHouse")
                    && state.getInt("Population") >= state.getInt("TownMinimumResidents")
                    && state.getLong("Treasury") >= state.getInt("TownUpgradeCost");
        } else if (!state.getBoolean("ExpansionUsed")) {
            String[] directions = {"north", "east", "south", "west"};
            int width = (inner - 12) / directions.length;
            for (int index = 0; index < directions.length; index++) {
                String direction = directions[index];
                String label = Character.toUpperCase(direction.charAt(0)) + direction.substring(1);
                button(left + 12 + index * (width + 4), top + 126, width, label, () -> {
                    KingdomSurvey.clearPreview();
                    send(Action.PREVIEW_EXPANSION, direction, "");
                });
            }
            button(left + 12, top + 160, inner, "Confirm Border Extension",
                    () -> send(Action.EXPAND, expansionDirection, expansionKey)).active = !expansionKey.isEmpty();
        }
    }

    private void governmentWidgets(int left, int top, int inner) {
        if (!state.getBoolean("Ruler")) return;
        if (fillingOffice == null) {
            int row = 0;
            for (KingdomOffice office : KingdomOffice.values()) {
                int y = top + 75 + 26 * row++;
                if (minister(office).isEmpty()) {
                    button(left + inner - 70, y, 82, "Fill Position", () -> chooseOffice(office));
                } else {
                    button(left + inner - 51, y, 63, "Remove", () -> send(Action.REMOVE_MINISTER, office.id(), ""));
                }
            }
            return;
        }
        button(left + 93, top + 192, 78, "Back", () -> {
            if (npcCandidates == null) fillingOffice = null;
            chooseCandidates(null);
        });
        if (npcCandidates == null) {
            int half = (inner - 4) / 2;
            button(left + 12, top + 108, half, "Player", () -> chooseCandidates(false));
            button(left + 16 + half, top + 108, half, "NPC", () -> chooseCandidates(true));
            return;
        }
        List<CompoundTag> options = candidates();
        int lastPage = Math.max(0, (options.size() - 1) / 3);
        candidatePage = Math.min(lastPage, candidatePage);
        for (int row = 0; row < 3 && candidatePage * 3 + row < options.size(); row++) {
            CompoundTag candidate = options.get(candidatePage * 3 + row);
            String name = candidate.getString("Name");
            String label = options.stream().filter(other -> other.getString("Name").equals(name)).count() > 1
                    ? name + " (#" + candidate.getUUID("Id").toString().substring(0, 6) + ")" : name;
            button(left + 12, top + 98 + row * 24, inner, font.plainSubstrByWidth(label, inner - 8),
                    () -> send(Action.APPOINT_MINISTER, fillingOffice.id(), candidate.getUUID("Id").toString()));
        }
        if (lastPage > 0) {
            button(left + 176, top + 192, 65, "Previous", () -> changeCandidatePage(-1)).active = candidatePage > 0;
            button(left + 246, top + 192, 55, "Next", () -> changeCandidatePage(1)).active = candidatePage < lastPage;
        }
    }

    private String minister(KingdomOffice office) {
        return state.getCompound("Ministers").getString(office.id());
    }

    private void chooseOffice(KingdomOffice office) {
        fillingOffice = office;
        chooseCandidates(null);
    }

    private void chooseCandidates(Boolean npc) {
        npcCandidates = npc;
        candidatePage = 0;
        rebuildWidgets();
    }

    private void changeCandidatePage(int step) {
        candidatePage += step;
        rebuildWidgets();
    }

    private List<CompoundTag> candidates() {
        return state.getList("Citizens", Tag.TAG_COMPOUND).stream().map(tag -> (CompoundTag) tag)
                .filter(member -> member.getBoolean("Npc") == npcCandidates)
                .sorted(java.util.Comparator.comparing(member -> member.getString("Name"), String.CASE_INSENSITIVE_ORDER))
                .toList();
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
            String label = KingdomBlueprint.STORAGE_HOUSE_NAME + " at " + plot + "  •  " + project.getString("Status");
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
        materialsView = false;
        localMessage = "";
        rebuildWidgets();
    }

    private void buildWidgets(int left, int top, int inner) {
        if (ongoing && selectedProject != null) {
            String id = selectedProject.toString();
            if (materialsView) {
                if (state.getBoolean("Citizen") && !state.getBoolean("Funded")) {
                    button(left + 12, top + 158, inner, "Deposit needed items", () -> send(Action.DEPOSIT, id, ""));
                }
                button(left + 93, top + 192, 86, "Project", () -> showMaterials(false));
                return;
            }
            int actionWidth = (inner - 8) / 3;
            button(left + 12, top + 158, actionWidth, "Materials", () -> showMaterials(true));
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
                    }, Component.literal("Cancel Storage House project?"),
                            Component.literal("Unused materials go to you. Completed blocks stay in place.")));
                });
            }
            button(left + 93, top + 192, 86, "Project List", () -> changeConstructionTab(true));
        } else if (state.getBoolean("CanCommission") && blueprint.isEmpty()) {
            button(left + 12, top + 103, inner, KingdomBlueprint.STORAGE_HOUSE_NAME, () -> {
                blueprint = KingdomBlueprint.STORAGE_HOUSE_ID;
                rebuildWidgets();
            });
        } else if (state.getBoolean("CanCommission")) {
            button(left + inner - 70, top + 103, 82, "Rotate " + (rotation * 90) + "°", () -> {
                rotateBlueprint();
                rebuildWidgets();
            });
            button(left + 12, top + 103, inner - 86, "Preview Storage House", () -> minecraft.setScreen(new KingdomBlueprintPreview(this)));
            int pickWidth = inner - 104;
            button(left + 12, top + 130, pickWidth, "Pick plot in world", () -> send(Action.SURVEY, blueprint, ""));
            button(left + 16 + pickWidth, top + 130, 100, "Clear Selection", () -> {
                blueprint = "";
                rotation = 0;
                rebuildWidgets();
            });
        }
    }

    private void showMaterials(boolean visible) {
        materialsView = visible;
        rebuildWidgets();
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

    int rotateBlueprint() {
        rotation = (rotation + 1) % 4;
        return rotation * 90;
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
        page = Page.CONSTRUCTION;
        ongoing = true;
        materialsView = false;
        state = update;
        selectedProject = null;
        var projects = state.getList("Projects", Tag.TAG_COMPOUND);
        projectPage = Math.max(0, (projects.size() - 1) / 3);
        minecraft.setScreen(this);
    }

    private void switchPage(Page destination) {
        page = destination;
        selectedProject = null;
        materialsView = false;
        fillingOffice = null;
        npcCandidates = null;
        expansionDirection = "";
        expansionKey = "";
        KingdomSurvey.clearPreview();
        localMessage = "";
        rebuildWidgets();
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
                    + territory.getInt("Width") + " × " + territory.getInt("Depth") + " blocks"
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
        } else if (page == Page.CONSTRUCTION) {
            renderConstruction(pose);
        } else if (page == Page.GOVERNMENT) {
            renderGovernment(pose);
        } else if (page == Page.PROGRESSION) {
            renderProgression(pose);
        } else if (page == Page.RESOURCES) {
            line(pose, "Kingdom Resources", 77, RpgUi.GOLD);
            line(pose, "Treasury: " + state.getLong("Treasury") + " coin", 96, RpgUi.TEXT);
            var reserved = state.getList("ReservedResources", Tag.TAG_COMPOUND);
            line(pose, reserved.isEmpty() ? "No materials are currently reserved." : "Reserved in project funds", 113, RpgUi.MUTED);
            for (int index = 0; index < reserved.size() && index < 5; index++) {
                var material = reserved.getCompound(index);
                line(pose, materialName(material) + " × " + material.getInt("Count"), 125 + 11 * index, RpgUi.TEXT);
            }
        } else {
            int villagers = state.getInt("Residents");
            int players = state.getInt("PlayerCitizens");
            int residents = state.contains("Population", Tag.TAG_INT) ? state.getInt("Population") : villagers + players;
            line(pose, "Residents: " + residents + "  •  Players: " + players + "  •  NPCs: " + villagers, 75, RpgUi.TEXT);
            line(pose, "Ongoing projects: " + state.getList("Projects", Tag.TAG_COMPOUND).size()
                    + "  •  Completed buildings: " + state.getInt("Buildings"), 89, RpgUi.MUTED);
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

    private void renderProgression(PoseStack pose) {
        int hallLevel = state.getInt("TownHallLevel");
        line(pose, "Town Hall Level " + hallLevel + "  •  Treasury: " + state.getLong("Treasury") + " coin", 76, RpgUi.GOLD);
        String status = state.getString("ExpeditionStatus");
        line(pose, "Orc expedition: " + status + "  •  " + state.getInt("ExpeditionReward") + " coin", 91, RpgUi.TEXT);
        if (!"Available".equals(status)) {
            String detail = switch (status) {
                case "Commissioned" -> "The ruler can launch from an Orcish Altar.";
                case "Underway" -> "Defeat the boss in the commissioned dungeon run.";
                default -> "The expedition reward is in the treasury.";
            };
            line(pose, detail, 104, RpgUi.MUTED);
        }
        if (hallLevel < 2) {
            line(pose, "Level 2: " + state.getInt("Population") + "/" + state.getInt("TownMinimumResidents")
                    + " residents  •  " + state.getInt("TownUpgradeCost") + " coin", 129, RpgUi.TEXT);
            line(pose, "Storage House: " + (state.getBoolean("HasStorageHouse") ? "Complete" : "Required"), 141, RpgUi.MUTED);
        } else if (state.getBoolean("ExpansionUsed")) {
            line(pose, "The Level 2 border extension has been used.", 135, RpgUi.TEXT);
        } else if (!expansionKey.isEmpty()) {
            var preview = state.getCompound("ExpansionPreview");
            line(pose, "Preview: " + preview.getInt("Width") + " × " + preview.getInt("Depth") + " blocks (cyan outline)", 149, RpgUi.MUTED);
        } else if (state.getBoolean("Ruler")) {
            line(pose, "Pick a direction to preview a " + state.getInt("ExpansionBlocks") + "-block extension.", 149, RpgUi.MUTED);
        }
    }

    private void renderGovernment(PoseStack pose) {
        if (fillingOffice != null) {
            line(pose, fillingOffice.title(), 78, RpgUi.GOLD);
            if (npcCandidates != null && candidates().isEmpty()) {
                line(pose, npcCandidates ? "No resident NPCs to appoint." : "No player citizens to appoint.", 104, RpgUi.MUTED);
            }
            return;
        }
        int row = 0;
        for (KingdomOffice office : KingdomOffice.values()) {
            int y = 75 + 26 * row++;
            String occupant = minister(office);
            line(pose, office.title(), y, RpgUi.TEXT);
            line(pose, occupant.isEmpty() ? "Vacant" : occupant, y + 11, RpgUi.MUTED);
        }
    }

    private void renderConstruction(PoseStack pose) {
        if (!ongoing) {
            if (!blueprint.isEmpty()) line(pose, "Storage House  •  5 × 5 plot  •  4 barrels", 157, RpgUi.MUTED);
            else if (!state.getBoolean("CanCommission")) line(pose, "Only the ruler or a player minister can open a new project.", 104, RpgUi.TEXT);
            return;
        }
        if (selectedProject == null) {
            if (state.getList("Projects", Tag.TAG_COMPOUND).isEmpty()) line(pose, "No ongoing projects.", 103, RpgUi.TEXT);
            return;
        }
        if (materialsView) {
            renderMaterials(pose);
            return;
        }
        line(pose, "Storage House  •  " + state.getString("Status") + "  •  " + state.getInt("Placed") + "/" + state.getInt("Total"), 95, RpgUi.TEXT);
        int seconds = state.getInt("RemainingSeconds");
        line(pose, "Builders: " + state.getInt("Builders") + "/" + state.getInt("CrewLimit")
                + "  •  " + (seconds < 0 ? "Assign a builder for an estimate" : formatTime(seconds) + " of build time remaining"),
                105, RpgUi.MUTED);
    }

    private void renderMaterials(PoseStack pose) {
        boolean funded = state.getBoolean("Funded");
        line(pose, "Storage House Materials", 97, RpgUi.GOLD);
        rightLine(pose, funded ? "Reserved / Total" : "Deposited / Needed", 97, RpgUi.MUTED);
        int y = 111;
        for (Tag materialTag : state.getList("Materials", Tag.TAG_COMPOUND)) {
            CompoundTag material = (CompoundTag) materialTag;
            int reserved = material.getInt("Funded");
            int total = material.getInt("Needed");
            line(pose, materialName(material), y, RpgUi.TEXT);
            rightLine(pose, reserved + " / " + total, y, funded || reserved >= total ? RpgUi.TEXT : RpgUi.GOLD);
            y += 11;
        }
    }

    private void rightLine(PoseStack pose, String text, int y, int colour) {
        drawString(pose, font, text, left() + panelWidth() - 12 - font.width(text), top() + y, colour);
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
        if (page != Page.CONSTRUCTION || !ongoing || selectedProject == null || !state.getBoolean("Started")
                || minecraft.player == null) return;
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
