package com.ollie.tierborne.kingdom;

import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.data.PlayerProgressSavedData;
import com.ollie.tierborne.item.ModItems;
import com.ollie.tierborne.kingdom.KingdomSavedData.Kingdom;
import com.ollie.tierborne.kingdom.KingdomSavedData.Project;
import com.ollie.tierborne.kingdom.KingdomSavedData.Settlement;
import com.ollie.tierborne.kingdom.KingdomSavedData.VillagerTask;
import com.ollie.tierborne.network.KingdomActionPacket;
import com.ollie.tierborne.network.KingdomScreenPacket;
import com.ollie.tierborne.network.ModNetwork;
import com.ollie.tierborne.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;
import java.util.TreeMap;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Tierborne.MOD_ID)
public final class KingdomService {
    private static final int RANGE_SQUARED = 64;

    public static void open(ServerPlayer player, BlockPos hall) {
        if (validHall(player, hall)) send(player, hall, snapshot(player, hall, ""), true);
    }

    public static void hallRemoved(ServerLevel level, BlockPos hall) {
        KingdomSavedData data = KingdomSavedData.get(level.getServer());
        Settlement settlement = atHall(data, level, hall);
        if (settlement == null) return;
        settlement.hallActive = false;
        data.setDirty();
        Kingdom kingdom = data.kingdoms.get(settlement.kingdom);
        ServerPlayer ruler = level.getServer().getPlayerList().getPlayer(kingdom.ruler);
        if (ruler != null) {
            ruler.sendSystemMessage(Component.literal("Your Town Hall was removed. Place and restore a Town Hall inside "
                    + settlement.name + " to resume construction."));
        }
    }

    public static void handle(ServerPlayer player, KingdomActionPacket packet) {
        BlockPos hall = packet.hall();
        if (packet.action() == KingdomActionPacket.Action.CLEAR_SURVEY) {
            clearSurveyTool(player);
            return;
        }
        ServerLevel level = player.getLevel();
        KingdomSavedData data = KingdomSavedData.get(level.getServer());
        Settlement settlement = atHall(data, level, hall);
        if (packet.action() == KingdomActionPacket.Action.COMMISSION) {
            confirmPlot(player, packet, data, settlement);
            return;
        }
        if (!intactHall(level, hall)) {
            player.sendSystemMessage(Component.literal("An intact Town Hall is required."));
            return;
        }
        UUID selectedProject = switch (packet.action()) {
            case REFRESH, OPEN_PROJECT, DEPOSIT, CANCEL, ASSIGN_BUILDER, REMOVE_BUILDER, START -> parseId(packet.first());
            default -> null;
        };
        boolean atProject = settlement != null && projectAccess(player, packet, settlement, selectedProject);
        if (!nearby(player, hall) && !atProject) {
            player.sendSystemMessage(Component.literal("Move closer to the Town Hall or project site."));
            return;
        }
        if (packet.action() == KingdomActionPacket.Action.SURVEY) {
            beginSurvey(player, packet, data, settlement);
            return;
        }
        String message = "";
        if (packet.action() != KingdomActionPacket.Action.REFRESH && packet.action() != KingdomActionPacket.Action.OPEN_PROJECT) {
            message = settlement == null ? unboundAction(player, packet, data) : councilAction(player, packet, data, settlement);
            if (!message.isEmpty()) player.sendSystemMessage(Component.literal(message));
        }
        CompoundTag state = snapshot(player, hall, message, selectedProject);
        if (packet.action() == KingdomActionPacket.Action.PREVIEW_EXPANSION && settlement != null && message.isEmpty()) {
            var proposed = proposedExpansion(settlement, packet.first());
            state.put("ExpansionPreview", proposed.save());
            state.putString("ExpansionDirection", packet.first());
            state.putString("ExpansionKey", expansionKey(proposed));
        }
        send(player, hall, state, false);
    }

    private static boolean projectAccess(ServerPlayer player, KingdomActionPacket packet, Settlement settlement, UUID selected) {
        return switch (packet.action()) {
            case REFRESH, OPEN_PROJECT -> settlement.projects.values().stream().anyMatch(project -> nearby(player, project.origin))
                    || settlement.buildings.stream().anyMatch(building -> nearby(player, building.origin));
            case DEPOSIT, CANCEL, ASSIGN_BUILDER, REMOVE_BUILDER, START -> {
                Project project = settlement.projects.get(selected);
                yield project != null && nearby(player, project.origin);
            }
            default -> false;
        };
    }

    private static void beginSurvey(ServerPlayer player, KingdomActionPacket packet, KingdomSavedData data, Settlement settlement) {
        String message;
        int slot = -1;
        if (settlement == null || !data.kingdoms.get(settlement.kingdom).canCommission(player.getUUID())) {
            message = "Only the ruler or a player Minister of Construction and Housing can survey a plot.";
        } else if (!KingdomBlueprint.STORAGE_HOUSE_ID.equals(packet.first())) {
            message = "Select an available building before surveying a plot.";
        } else {
            clearSurveyTool(player);
            for (int candidate = 0; candidate < 9; candidate++) {
                if (player.getInventory().getItem(candidate).isEmpty()) {
                    slot = candidate;
                    break;
                }
            }
            message = slot < 0 ? "Free one hotbar slot for the temporary Plot Survey Tool." : "";
        }
        CompoundTag state = snapshot(player, packet.hall(), message);
        if (slot >= 0) {
            ItemStack tool = new ItemStack(ModItems.KINGDOM_PLOT_TOOL.get());
            var tag = tool.getOrCreateTag();
            tag.putUUID("Surveyor", player.getUUID());
            tag.putString("Dimension", dimension(player.getLevel()));
            tag.put("Hall", NbtUtils.writeBlockPos(packet.hall()));
            tag.putString("Blueprint", packet.first());
            tag.putLong("Expires", player.getLevel().getServer().overworld().getGameTime() + 2400);
            player.getInventory().setItem(slot, tool);
            player.inventoryMenu.broadcastChanges();
            state.putInt("SurveySlot", slot);
        }
        send(player, packet.hall(), state, false);
    }

    private static void confirmPlot(ServerPlayer player, KingdomActionPacket packet, KingdomSavedData data, Settlement settlement) {
        ServerLevel level = player.getLevel();
        String message;
        boolean confirmed = false;
        var stack = player.getMainHandItem();
        var tool = stack.getTag();
        if (settlement == null || !intactHall(level, packet.hall())
                || !data.kingdoms.get(settlement.kingdom).canCommission(player.getUUID())) {
            message = "An intact Town Hall and permission to commission are required.";
        } else if (!stack.is(ModItems.KINGDOM_PLOT_TOOL.get()) || tool == null || !tool.hasUUID("Surveyor")
                || !tool.getUUID("Surveyor").equals(player.getUUID())
                || !tool.getString("Dimension").equals(dimension(level))
                || tool.getLong("Expires") <= level.getServer().overworld().getGameTime()
                || !packet.hall().equals(NbtUtils.readBlockPos(tool.getCompound("Hall")))
                || !packet.first().equals(tool.getString("Blueprint"))) {
            message = "Hold the matching Plot Survey Tool to select a plot.";
        } else if (!nearby(player, packet.plot()) || packet.rotation() > 3 || !KingdomBlueprint.STORAGE_HOUSE_ID.equals(packet.first())) {
            message = "Choose a nearby plot for the selected building.";
        } else {
            message = KingdomConstruction.checkPlot(level, settlement, packet.plot());
            if (message.isEmpty()) {
                Project project = new Project(UUID.randomUUID(), packet.first(), KingdomBlueprint.VERSION, packet.plot(), packet.rotation());
                settlement.projects.put(project.id, project);
                data.setDirty();
                clearSurveyTool(player);
                confirmed = true;
                message = "Storage House plot confirmed. Open it under Ongoing Projects to assign builders and fund construction.";
            }
        }
        CompoundTag state = confirmed ? snapshot(player, packet.hall(), message) : new CompoundTag();
        state.putString("Message", message);
        state.putBoolean("PlotResult", true);
        state.putBoolean("PlotConfirmed", confirmed);
        send(player, packet.hall(), state, false);
    }

    private static void clearSurveyTool(ServerPlayer player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(ModItems.KINGDOM_PLOT_TOOL.get())) {
                player.getInventory().setItem(slot, ItemStack.EMPTY);
            }
        }
        player.inventoryMenu.broadcastChanges();
    }

    private static String unboundAction(ServerPlayer player, KingdomActionPacket packet, KingdomSavedData data) {
        ServerLevel level = player.getLevel();
        if (packet.action() == KingdomActionPacket.Action.REBIND) {
            Settlement replacement = recoverable(data, player, packet.hall());
            if (replacement == null) return "You can only replace a missing Town Hall inside your own capital.";
            replacement.hall = packet.hall();
            replacement.hallActive = true;
            data.setDirty();
            return "Town Hall restored for " + replacement.name + ".";
        }
        if (packet.action() != KingdomActionPacket.Action.FOUND) return "Found the kingdom before using the council.";
        String kingdomName = packet.first().strip();
        String settlementName = packet.second().strip();
        if (!validName(kingdomName) || !validName(settlementName)) {
            return "Enter a kingdom and capital name between 1 and 32 characters.";
        }
        var village = KingdomVillage.find(level, packet.hall()).orElse(null);
        String blocker = foundingBlocker(data, player, village);
        if (!blocker.isEmpty()) return blocker;
        var residents = village.residents(level);
        if (residents.isEmpty()) return "Founding requires a villager with a claimed bed inside the border.";
        UUID kingdomId = UUID.randomUUID();
        UUID settlementId = UUID.randomUUID();
        Kingdom kingdom = new Kingdom(kingdomId, kingdomName, player.getUUID(), settlementId);
        Settlement settlement = new Settlement(settlementId, kingdomId, settlementName, dimension(level),
                village.id(), village.territory(), packet.hall());
        kingdom.citizens.add(player.getUUID());
        for (Villager villager : residents) {
            UUID resident = villager.getUUID();
            if (data.settlements.values().stream().noneMatch(existing -> existing.residents.contains(resident))) {
                settlement.residents.add(resident);
                KingdomCitizenNames.name(villager);
            }
        }
        if (settlement.residents.isEmpty()) return "The eligible villagers already belong to another settlement.";
        data.kingdoms.put(kingdomId, kingdom);
        data.settlements.put(settlementId, settlement);
        data.setDirty();
        return kingdomName + " founded. " + settlementName + " is its capital. " + claimStaff(player, settlement, kingdom);
    }

    private static String councilAction(ServerPlayer player, KingdomActionPacket packet,
                                        KingdomSavedData data, Settlement settlement) {
        Kingdom kingdom = data.kingdoms.get(settlement.kingdom);
        if (kingdom == null) return "This Town Hall has no registered kingdom.";
        UUID actor = player.getUUID();
        return switch (packet.action()) {
            case FOUND -> "This Town Hall already serves " + kingdom.name + ".";
            case REBIND -> "This Town Hall is already linked.";
            case INVITE -> invite(player, packet.first(), data, kingdom);
            case ACCEPT -> {
                if (!kingdom.invitations.remove(actor)) yield "You have no invitation to this kingdom.";
                kingdom.citizens.add(actor);
                data.setDirty();
                yield "You joined " + kingdom.name + ".";
            }
            case APPOINT_MINISTER, REMOVE_MINISTER -> appoint(player, packet, data, settlement, kingdom);
            case CLAIM_STAFF -> claimStaff(player, settlement, kingdom);
            case COMMISSION_EXPEDITION -> kingdom.ruler.equals(actor) ? KingdomExpedition.commission(data, kingdom)
                    : "Only the ruler can commission an expedition.";
            case UPGRADE_TOWN_HALL -> kingdom.ruler.equals(actor) ? KingdomGrowth.upgrade(data, kingdom, settlement)
                    : "Only the ruler can upgrade the Town Hall.";
            case PREVIEW_EXPANSION, EXPAND -> expand(player, packet, data, settlement, kingdom);
            case ASSIGN_BUILDER, REMOVE_BUILDER, START -> manageConstruction(player, packet, data, settlement, kingdom);
            case DEPOSIT, CANCEL -> fundAction(player, packet, data, settlement, kingdom);
            default -> "";
        };
    }

    private static String expand(ServerPlayer player, KingdomActionPacket packet, KingdomSavedData data,
                                 Settlement settlement, Kingdom kingdom) {
        if (!kingdom.ruler.equals(player.getUUID())) return "Only the ruler can expand the settlement.";
        var proposed = proposedExpansion(settlement, packet.first());
        String blocker = KingdomGrowth.expansionBlocker(player.getLevel(), data, settlement, proposed);
        if (!blocker.isEmpty()) return blocker;
        if (packet.action() == KingdomActionPacket.Action.PREVIEW_EXPANSION) return "";
        if (!packet.second().equals(expansionKey(proposed))) return "Preview this extension before confirming.";
        settlement.territory = proposed;
        settlement.firstExpansionUsed = true;
        data.setDirty();
        return "Kingdom border extended " + packet.first() + ".";
    }

    private static KingdomSavedData.Territory proposedExpansion(Settlement settlement, String direction) {
        return KingdomGrowth.extension(settlement.territory, direction, RpgBalanceConfig.KINGDOM_FIRST_EXPANSION_BLOCKS.get());
    }

    private static String expansionKey(KingdomSavedData.Territory territory) {
        return territory.minX() + "," + territory.minZ() + "," + territory.width() + "," + territory.depth();
    }

    private static String claimStaff(ServerPlayer player, Settlement settlement, Kingdom kingdom) {
        if (!kingdom.ruler.equals(player.getUUID())) return "Only the ruler can claim a Ruler's Staff.";
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModItems.RULERS_STAFF.get()) && stack.hasTag()
                    && stack.getTag().hasUUID("Kingdom") && stack.getTag().getUUID("Kingdom").equals(kingdom.id)) {
                return "Your Ruler's Staff is already in your inventory.";
            }
        }
        int freeSlot = player.getInventory().getFreeSlot();
        if (freeSlot < 0) return "Free an inventory slot, then reclaim your Ruler's Staff at the Town Hall.";
        ItemStack staff = new ItemStack(ModItems.RULERS_STAFF.get());
        var tag = staff.getOrCreateTag();
        tag.putUUID("Ruler", player.getUUID());
        tag.putUUID("Kingdom", kingdom.id);
        tag.putString("Dimension", settlement.dimension);
        tag.put("Territory", settlement.territory.save());
        player.getInventory().setItem(freeSlot, staff);
        player.inventoryMenu.broadcastChanges();
        return "Ruler's Staff issued. Hold it to see your border.";
    }

    private static String manageConstruction(ServerPlayer player, KingdomActionPacket packet, KingdomSavedData data,
                                             Settlement settlement, Kingdom kingdom) {
        if (!kingdom.canCommission(player.getUUID())) return "Only the ruler or a player Minister of Construction and Housing can manage the crew.";
        Project project = settlement.projects.get(parseId(packet.first()));
        if (project == null) return "That project is no longer current.";
        List<UUID> builders = data.builders(project);
        if (packet.action() == KingdomActionPacket.Action.START) {
            if (project.started) return "Construction has already started.";
            if (!KingdomConstruction.supported(project)) return "This schematic version is unavailable.";
            if (builders.isEmpty()) return "Assign at least one resident villager before starting.";
            if (!project.funded) return "Fully fund the project before starting construction.";
            String blocker = KingdomConstruction.siteBlocker(player.getLevel(), settlement, project);
            if (!blocker.isEmpty()) return blocker;
            project.started = true;
            data.setDirty();
            return "Crew dispatched. Construction begins when a builder reaches the site.";
        }
        UUID resident = parseId(packet.second());
        if (resident == null || !settlement.residents.contains(resident)) return "Select a resident villager.";
        VillagerTask task = VillagerTask.construction(project.id);
        if (packet.action() == KingdomActionPacket.Action.REMOVE_BUILDER) {
            if (!data.removeTask(resident, task)) return "That villager is not assigned to this project.";
            if (builders.size() == 1) project.crewArrived = false;
            return "Builder removed." + (project.started && builders.size() == 1 ? " Construction paused." : "");
        }
        if (builders.size() >= KingdomConstruction.crewLimit(project)) return "This project's crew is full.";
        if (!data.assignTask(resident, task)) return "That villager already has a task. Remove their current assignment first.";
        return citizenName(player.getLevel(), resident) + " assigned to construction.";
    }

    private static String invite(ServerPlayer player, String name, KingdomSavedData data, Kingdom kingdom) {
        if (!kingdom.ruler.equals(player.getUUID())) return "Only the ruler can invite citizens.";
        ServerPlayer invitee = player.getLevel().getServer().getPlayerList().getPlayerByName(name.strip());
        if (invitee == null) return "That player must be online to receive an invitation.";
        if (kingdom.citizens.contains(invitee.getUUID())) return "That player is already a citizen.";
        if (!kingdom.invitations.add(invitee.getUUID())) return "That player already has an invitation.";
        data.setDirty();
        invitee.sendSystemMessage(Component.literal(player.getGameProfile().getName() + " invited you to " + kingdom.name
                + ". Use its Town Hall to accept."));
        return "Invitation sent to " + invitee.getGameProfile().getName() + ".";
    }

    private static String appoint(ServerPlayer player, KingdomActionPacket packet, KingdomSavedData data,
                                  Settlement settlement, Kingdom kingdom) {
        if (!kingdom.ruler.equals(player.getUUID())) return "Only the ruler can appoint or remove ministers.";
        KingdomOffice office = KingdomOffice.byId(packet.first());
        if (office == null) return "That ministerial office does not exist.";
        if (packet.action() == KingdomActionPacket.Action.REMOVE_MINISTER) {
            if (kingdom.ministers.remove(office) == null) return "That office is already vacant.";
            data.setDirty();
            return office.title() + " removed from office.";
        }
        UUID citizen = parseId(packet.second());
        if (citizen == null || citizen.equals(kingdom.ruler)
                || (!kingdom.citizens.contains(citizen) && !settlement.residents.contains(citizen))) {
            return "Select a player citizen or resident villager to fill this position.";
        }
        if (kingdom.ministers.putIfAbsent(office, citizen) != null) return "That position has already been filled.";
        data.setDirty();
        return citizenName(player.getLevel(), citizen) + " appointed " + office.title() + ".";
    }

    private static String fundAction(ServerPlayer player, KingdomActionPacket packet, KingdomSavedData data,
                                     Settlement settlement, Kingdom kingdom) {
        Project project = settlement.projects.get(parseId(packet.first()));
        if (project == null) {
            return "That project is no longer current. Refresh the council.";
        }
        if (packet.action() == KingdomActionPacket.Action.CANCEL) {
            if (!kingdom.canCommission(player.getUUID())) return "Only the ruler or a player Minister of Construction and Housing can cancel construction.";
            return KingdomConstruction.cancel(settlement, project, player, data);
        }
        if (!kingdom.citizens.contains(player.getUUID())) return "Only kingdom citizens can contribute materials.";
        if (!KingdomConstruction.supported(project)) return "This project's schematic version is unavailable.";
        String message = KingdomConstruction.deposit(project, player);
        data.setDirty();
        return message;
    }

    private static CompoundTag snapshot(ServerPlayer player, BlockPos hall, String message) {
        return snapshot(player, hall, message, null);
    }

    private static CompoundTag snapshot(ServerPlayer player, BlockPos hall, String message, UUID selectedProject) {
        ServerLevel level = player.getLevel();
        KingdomSavedData data = KingdomSavedData.get(level.getServer());
        Settlement settlement = atHall(data, level, hall);
        CompoundTag state = new CompoundTag();
        state.putString("Message", message);
        if (settlement == null) {
            Settlement replacement = recoverable(data, player, hall);
            if (replacement != null) {
                state.putBoolean("Recover", true);
                state.putString("Capital", replacement.name);
                state.put("Territory", replacement.territory.save());
                return state;
            }
            var village = KingdomVillage.find(level, hall).orElse(null);
            String blocker = foundingBlocker(data, player, village);
            if (village != null) state.put("Territory", village.territory().save());
            if (blocker.isEmpty()) {
                int count = (int) village.residents(level).stream().filter(villager -> data.settlements.values().stream()
                        .noneMatch(existing -> existing.residents.contains(villager.getUUID()))).count();
                state.putInt("Residents", count);
                if (count == 0) blocker = "No eligible villagers have a claimed bed inside the border.";
            }
            state.putString("Blocker", blocker);
            return state;
        }
        Kingdom kingdom = data.kingdoms.get(settlement.kingdom);
        UUID actor = player.getUUID();
        state.putBoolean("Founded", true);
        state.putString("Kingdom", kingdom.name);
        state.putString("Capital", settlement.name);
        state.put("Territory", settlement.territory.save());
        state.putInt("Residents", settlement.residents.size());
        state.putInt("PlayerCitizens", kingdom.citizens.size());
        state.putInt("Population", settlement.residents.size() + kingdom.citizens.size());
        KingdomGrowth.snapshot(state, kingdom, settlement);
        state.putInt("Buildings", settlement.buildings.size());
        state.putBoolean("Ruler", kingdom.ruler.equals(actor));
        state.putBoolean("Citizen", kingdom.citizens.contains(actor));
        state.putBoolean("CanCommission", kingdom.canCommission(actor));
        state.putBoolean("Invited", kingdom.invitations.contains(actor));
        CompoundTag ministers = new CompoundTag();
        kingdom.ministers.forEach((office, minister) -> ministers.putString(office.id(), citizenName(level, minister)));
        state.put("Ministers", ministers);
        if (kingdom.ruler.equals(actor)) {
            ListTag citizens = new ListTag();
            kingdom.citizens.stream().filter(id -> !id.equals(actor)).sorted().forEach(id -> addCitizen(citizens, level, id, false));
            settlement.residents.stream().sorted().forEach(id -> addCitizen(citizens, level, id, true));
            state.put("Citizens", citizens);
        }
        ListTag projects = new ListTag();
        for (Project ongoing : settlement.projects.values()) {
            CompoundTag summary = new CompoundTag();
            summary.putUUID("Id", ongoing.id);
            summary.put("Origin", NbtUtils.writeBlockPos(ongoing.origin));
            summary.putString("Status", KingdomConstruction.status(level, settlement, ongoing, data.builders(ongoing).size()));
            projects.add(summary);
        }
        state.put("Projects", projects);
        if (kingdom.citizens.contains(actor)) {
            TreeMap<String, Integer> reserved = new TreeMap<>();
            data.settlements.values().stream().filter(local -> local.kingdom.equals(kingdom.id))
                    .flatMap(local -> local.projects.values().stream()).forEach(ongoing ->
                            ongoing.fund.forEach((item, count) -> {
                                if (count > 0) reserved.merge(item, count, Integer::sum);
                            }));
            ListTag resources = new ListTag();
            reserved.forEach((item, count) -> {
                CompoundTag material = new CompoundTag();
                material.putString("Item", item);
                material.putInt("Count", count);
                resources.add(material);
            });
            state.put("ReservedResources", resources);
        }
        Project project = settlement.projects.get(selectedProject);
        if (project != null) {
            List<UUID> builders = data.builders(project);
            state.putUUID("Project", project.id);
            state.put("ProjectOrigin", NbtUtils.writeBlockPos(project.origin));
            state.putInt("Placed", project.placed);
            state.putInt("Total", KingdomConstruction.blockCount(project));
            state.putString("Status", KingdomConstruction.status(level, settlement, project, builders.size()));
            ListTag materials = new ListTag();
            KingdomConstruction.materials(project).forEach((item, count) -> {
                CompoundTag material = new CompoundTag();
                material.putString("Item", item);
                material.putInt("Needed", count);
                material.putInt("Funded", project.fund.getOrDefault(item, 0));
                materials.add(material);
            });
            state.put("Materials", materials);
            state.putBoolean("Funded", project.funded);
            state.putBoolean("Started", project.started);
            state.putInt("Builders", builders.size());
            state.putInt("CrewLimit", KingdomConstruction.crewLimit(project));
            state.putInt("RemainingSeconds", KingdomConstruction.remainingSeconds(project, builders.size()));
            if (kingdom.canCommission(actor)) {
                ListTag crew = new ListTag();
                settlement.residents.stream().sorted().forEach(id -> {
                    CompoundTag worker = new CompoundTag();
                    worker.putUUID("Id", id);
                    worker.putString("Name", citizenName(level, id));
                    worker.putBoolean("Assigned", builders.contains(id));
                    worker.putBoolean("Busy", data.task(id) != null && !builders.contains(id));
                    crew.add(worker);
                });
                state.put("Crew", crew);
            }
        }
        return state;
    }

    private static String foundingBlocker(KingdomSavedData data, ServerPlayer player, KingdomVillage village) {
        if (data.kingdoms.values().stream().anyMatch(kingdom -> kingdom.ruler.equals(player.getUUID()))) {
            return "You already rule a kingdom.";
        }
        if (village == null) return "Place the Town Hall within a naturally generated vanilla village.";
        ServerLevel level = player.getLevel();
        if (data.settlements.values().stream().anyMatch(existing -> existing.dimension.equals(dimension(level))
                && (existing.village.equals(village.id()) || existing.territory.overlaps(village.territory())))) {
            return "This village or territory is already registered.";
        }
        if (!village.censusLoaded(level)) return "The census area is still loading. Explore the village and refresh.";
        if (!PlayerProgressSavedData.get(level.getServer()).get(player.getUUID()).canFoundKingdom()) {
            return "The villagers aren’t ready to follow your lead yet. Defeat the Orc Dungeon boss to earn their trust.";
        }
        return "";
    }

    private static Settlement atHall(KingdomSavedData data, ServerLevel level, BlockPos hall) {
        return data.settlements.values().stream().filter(settlement -> settlement.dimension.equals(dimension(level))
                && settlement.hallActive && settlement.hall.equals(hall)).findFirst().orElse(null);
    }

    private static Settlement recoverable(KingdomSavedData data, ServerPlayer player, BlockPos hall) {
        ServerLevel level = player.getLevel();
        return data.settlements.values().stream().filter(settlement -> settlement.dimension.equals(dimension(level))
                && settlement.territory.contains(hall) && data.kingdoms.get(settlement.kingdom).ruler.equals(player.getUUID())
                && (!settlement.hallActive || (level.hasChunkAt(settlement.hall)
                        && !level.getBlockState(settlement.hall).is(ModBlocks.TOWN_HALL.get()))))
                .findFirst().orElse(null);
    }

    private static boolean validHall(ServerPlayer player, BlockPos hall) {
        return nearby(player, hall) && intactHall(player.getLevel(), hall);
    }

    private static boolean nearby(ServerPlayer player, BlockPos position) {
        return player.distanceToSqr(position.getX() + 0.5, position.getY() + 0.5, position.getZ() + 0.5)
                <= RANGE_SQUARED;
    }

    private static boolean intactHall(ServerLevel level, BlockPos hall) {
        return level.hasChunkAt(hall) && level.getBlockState(hall).is(ModBlocks.TOWN_HALL.get());
    }

    private static boolean validName(String name) {
        return !name.isEmpty() && name.length() <= 32 && name.chars().noneMatch(Character::isISOControl);
    }

    private static UUID parseId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static String dimension(ServerLevel level) {
        return level.dimension().location().toString();
    }

    private static String citizenName(ServerLevel level, UUID id) {
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
        if (player != null) return player.getGameProfile().getName();
        if (level.getEntity(id) instanceof Villager villager) {
            return KingdomCitizenNames.name(villager).getString();
        }
        if (KingdomSavedData.get(level.getServer()).isResident(id)) return KingdomCitizenNames.generatedName(id);
        var profiles = level.getServer().getProfileCache();
        if (profiles != null) {
            var profile = profiles.get(id);
            if (profile.isPresent()) return profile.get().getName();
        }
        return "Citizen #" + id.toString().substring(0, 6);
    }

    private static void addCitizen(ListTag citizens, ServerLevel level, UUID id, boolean npc) {
        CompoundTag member = new CompoundTag();
        member.putUUID("Id", id);
        member.putString("Name", citizenName(level, id));
        member.putBoolean("Npc", npc);
        citizens.add(member);
    }

    private static void send(ServerPlayer player, BlockPos hall, CompoundTag state, boolean open) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new KingdomScreenPacket(hall, state, open));
    }

    @SubscribeEvent
    public static void onVillagerJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Villager villager) || villager.hasCustomName()
                || !(event.getLevel() instanceof ServerLevel level) || level.getServer().overworld() == null) return;
        if (KingdomSavedData.get(level.getServer()).isResident(villager.getUUID())) KingdomCitizenNames.name(villager);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % 20 != 0) return;
        KingdomSavedData data = KingdomSavedData.get(event.getServer());
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            refreshStaff(player.getMainHandItem(), player, data);
            refreshStaff(player.getOffhandItem(), player, data);
        }
        for (ServerLevel level : event.getServer().getAllLevels()) {
            for (Settlement settlement : data.settlements.values()) {
                if (settlement.dimension.equals(dimension(level))) {
                    for (Project project : List.copyOf(settlement.projects.values())) {
                        KingdomConstruction.tick(level, settlement, project, data);
                    }
                }
            }
        }
    }

    private static void refreshStaff(ItemStack staff, ServerPlayer player, KingdomSavedData data) {
        if (!staff.is(ModItems.RULERS_STAFF.get()) || staff.getTag() == null) return;
        CompoundTag tag = staff.getTag();
        if (!tag.hasUUID("Kingdom") || !tag.hasUUID("Ruler") || !tag.getUUID("Ruler").equals(player.getUUID())) return;
        Kingdom kingdom = data.kingdoms.get(tag.getUUID("Kingdom"));
        if (kingdom == null || !kingdom.ruler.equals(player.getUUID())) return;
        Settlement capital = data.settlements.get(kingdom.capital);
        if (capital == null) return;
        CompoundTag territory = capital.territory.save();
        if (!territory.equals(tag.getCompound("Territory"))) {
            tag.put("Territory", territory);
            player.inventoryMenu.broadcastChanges();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onVillagerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Villager villager) || !(villager.level instanceof ServerLevel level)) return;
        KingdomSavedData data = KingdomSavedData.get(level.getServer());
        for (Settlement settlement : data.settlements.values()) {
            if (!settlement.residents.remove(villager.getUUID())) continue;
            Kingdom kingdom = data.kingdoms.get(settlement.kingdom);
            kingdom.ministers.values().removeIf(villager.getUUID()::equals);
            VillagerTask previous = data.task(villager.getUUID());
            data.removeTask(villager.getUUID());
            if (previous != null) {
                Project project = settlement.projects.get(previous.target());
                if (project != null && previous.equals(VillagerTask.construction(project.id))
                        && data.builders(project).isEmpty()) project.crewArrived = false;
            }
            data.setDirty();
        }
    }

    private KingdomService() {
    }
}
