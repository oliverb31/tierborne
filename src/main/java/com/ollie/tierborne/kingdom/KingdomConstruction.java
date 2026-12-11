package com.ollie.tierborne.kingdom;

import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.kingdom.KingdomSavedData.Project;
import com.ollie.tierborne.kingdom.KingdomSavedData.Settlement;
import com.ollie.tierborne.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Map;
import java.util.UUID;

final class KingdomConstruction {
    private static final Map<String, Integer> LEGACY_MATERIALS = KingdomBlueprint.materials(KingdomBlueprint.LEGACY_VERSION);
    private static final Map<String, Integer> MATERIALS = KingdomBlueprint.materials(KingdomBlueprint.VERSION);

    static String checkPlot(ServerLevel level, Settlement settlement, BlockPos origin) {
        int width = KingdomBlueprint.WIDTH;
        if (!settlement.territory.contains(origin) || !settlement.territory.contains(origin.offset(width - 1, 0, width - 1))) {
            return "The entire plot must be inside the settlement border.";
        }
        if (origin.getY() <= level.getMinBuildHeight() || origin.getY() > level.getMaxBuildHeight() - KingdomBlueprint.HEIGHT) {
            return "The plot is outside the world's build height.";
        }
        for (Project building : settlement.buildings) {
            if (overlaps(building.origin, origin)) {
                return "This plot overlaps a registered building.";
            }
        }
        if (settlement.projects.values().stream().anyMatch(project -> overlaps(project.origin, origin))) {
            return "This plot overlaps an ongoing project.";
        }
        if (!loaded(level, origin)) return "Load the plot's chunks before commissioning this building.";
        for (BlockPos position : BlockPos.betweenClosed(origin, origin.offset(width - 1, 0, width - 1))) {
            if (!level.getBlockState(position.below()).isFaceSturdy(level, position.below(), Direction.UP)) {
                return "The Storage House needs a solid, flat foundation.";
            }
        }
        for (BlockPos position : BlockPos.betweenClosed(origin, origin.offset(width - 1, KingdomBlueprint.HEIGHT - 1, width - 1))) {
            if (!level.isEmptyBlock(position)) return "Clear the build site at " + position.toShortString() + ".";
        }
        return "";
    }

    private static boolean overlaps(BlockPos first, BlockPos second) {
        return Math.abs(first.getX() - second.getX()) < KingdomBlueprint.WIDTH
                && Math.abs(first.getZ() - second.getZ()) < KingdomBlueprint.WIDTH;
    }

    static String deposit(Project project, ServerPlayer player) {
        if (project.funded) return "This project's material bill is already funded.";
        Map<String, Integer> bill = materials(project);
        int deposited = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.isEmpty() || stack.hasTag()) continue;
            String item = KingdomBlueprint.itemKey(stack.getItem());
            int remaining = bill.getOrDefault(item, 0) - project.fund.getOrDefault(item, 0);
            int count = Math.min(stack.getCount(), remaining);
            if (count <= 0) continue;
            project.fund.merge(item, count, Integer::sum);
            stack.shrink(count);
            deposited += count;
        }
        if (deposited == 0) return "You have no materials still needed by this project.";
        player.getInventory().setChanged();
        project.funded = bill.entrySet().stream()
                .allMatch(entry -> project.fund.getOrDefault(entry.getKey(), 0) >= entry.getValue());
        return "Deposited " + deposited + " items." + (project.funded ? " The material bill is fully funded." : "");
    }

    static String cancel(Settlement settlement, Project project, ServerPlayer player, KingdomSavedData data) {
        if (project.funded && supported(project)) {
            ServerLevel level = player.getLevel();
            if (!loaded(level, project.origin)) return "Load the construction site before cancelling a funded project.";
            reconcilePlacements(level, project);
        }
        int refunded = 0;
        for (var entry : project.fund.entrySet()) {
            if (entry.getValue() <= 0) continue;
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(entry.getKey()));
            if (item == null) continue;
            int remaining = entry.getValue();
            while (remaining > 0) {
                ItemStack stack = new ItemStack(item, Math.min(remaining, item.getMaxStackSize()));
                remaining -= stack.getCount();
                refunded += stack.getCount();
                player.getInventory().placeItemBackInInventory(stack);
            }
        }
        settlement.projects.remove(project.id);
        data.releaseBuilders(project);
        data.setDirty();
        return "Project cancelled. Returned " + refunded + " unused items to you.";
    }

    private static void reconcilePlacements(ServerLevel level, Project project) {
        var placements = placements(project);
        while (project.placed < placements.size()) {
            var placement = placements.get(project.placed);
            int remaining = project.fund.getOrDefault(placement.material(), 0);
            if (remaining <= 0 || level.getBlockState(placement.position()) != placement.state()) return;
            // Do not refund a matching placement that the chunk saved ahead of the project.
            project.fund.put(placement.material(), remaining - 1);
            project.placed++;
        }
    }

    static String status(ServerLevel level, Settlement settlement, Project project, int crewSize) {
        if (!project.funded) return "Waiting for materials";
        if (!supported(project)) return "Paused: this schematic version is unavailable";
        if (crewSize == 0) return project.started ? "Paused: no builders assigned" : "Waiting for a builder";
        if (!project.started) return "Ready to start";
        String blocker = siteBlocker(level, settlement, project);
        if (!blocker.isEmpty()) return blocker;
        if (!project.crewArrived) return "Waiting for a builder to reach the site";
        if (project.placed >= blockCount(project)) return "Finishing";
        var next = placements(project).get(project.placed);
        return switch (next.position().getY() - project.origin.getY()) {
            case 0 -> "Building the foundation";
            case 3 -> "Building the roof";
            default -> "Building the walls and fitting the Storage House";
        };
    }

    static String siteBlocker(ServerLevel level, Settlement settlement, Project project) {
        if (!loaded(level, project.origin)) return "Paused: site chunks unloaded";
        if (!settlement.hallActive || !level.hasChunkAt(settlement.hall)
                || !level.getBlockState(settlement.hall).is(ModBlocks.TOWN_HALL.get())) {
            return "Paused: Town Hall unavailable";
        }
        var placements = placements(project);
        if (project.placed >= placements.size()) return "";
        var next = placements.get(project.placed);
        BlockState state = level.getBlockState(next.position());
        if (!state.isAir() && state != next.state()) return "Paused: blocked at " + next.position().toShortString();
        return "";
    }

    static int crewLimit(Project project) {
        int blocksPerSlot = RpgBalanceConfig.KINGDOM_BLOCKS_PER_CREW_SLOT.get();
        return Math.min(RpgBalanceConfig.KINGDOM_MAX_CREW.get(),
                (blockCount(project) + blocksPerSlot - 1) / blocksPerSlot);
    }

    static int remainingSeconds(Project project, int crewSize) {
        int rate = blocksPerSecond(project, crewSize);
        int remaining = Math.max(0, blockCount(project) - project.placed);
        return rate == 0 ? -1 : (remaining + rate - 1) / rate;
    }

    private static int blocksPerSecond(Project project, int crewSize) {
        return Math.min(crewLimit(project), crewSize) * RpgBalanceConfig.KINGDOM_BLOCKS_PER_BUILDER_SECOND.get();
    }

    static void tick(ServerLevel level, Settlement settlement, Project project, KingdomSavedData data) {
        if (!project.started || !project.funded || !supported(project) || !siteBlocker(level, settlement, project).isEmpty()) return;
        List<UUID> builders = data.builders(project);
        if (builders.isEmpty()) {
            if (project.crewArrived) {
                project.crewArrived = false;
                data.setDirty();
            }
            return;
        }
        var placements = placements(project);
        if (project.placed < placements.size()) {
            boolean arrived = stageCrew(level, project, builders);
            if (!project.crewArrived) {
                if (!arrived) return;
                project.crewArrived = true;
                data.setDirty();
            }
        }
        for (int i = 0; i < blocksPerSecond(project, builders.size()) && project.placed < placements.size(); i++) {
            var placement = placements.get(project.placed);
            BlockState current = level.getBlockState(placement.position());
            int amount = project.fund.getOrDefault(placement.material(), 0);
            if (amount <= 0 || (!current.isAir() && current != placement.state())) break;
            // A matching block at the current cursor can be a placement saved before its project cursor.
            if (current != placement.state() && !level.setBlockAndUpdate(placement.position(), placement.state())) break;
            project.fund.put(placement.material(), amount - 1);
            project.placed++;
            data.setDirty();
        }
        if (project.placed != placements.size()) return;
        project.fund.clear();
        settlement.buildings.add(project);
        settlement.projects.remove(project.id);
        data.releaseBuilders(project);
        data.setDirty();
        var kingdom = data.kingdoms.get(settlement.kingdom);
        if (kingdom == null) return;
        for (UUID id : kingdom.citizens) {
            ServerPlayer citizen = level.getServer().getPlayerList().getPlayer(id);
            if (citizen != null) citizen.sendSystemMessage(Component.literal(
                    settlement.name + "'s Storage House is complete at " + project.origin.toShortString() + "."));
        }
    }

    private static boolean stageCrew(ServerLevel level, Project project, List<UUID> builders) {
        BlockPos origin = project.origin;
        List<BlockPos> staging = List.of(origin.offset(-1, 0, 1), origin.offset(5, 0, 3),
                origin.offset(1, 0, -1), origin.offset(3, 0, 5), origin.offset(-1, 0, 3),
                origin.offset(5, 0, 1), origin.offset(3, 0, -1), origin.offset(1, 0, 5));
        boolean arrived = false;
        for (int i = 0; i < Math.min(builders.size(), crewLimit(project)); i++) {
            UUID id = builders.get(i);
            if (!(level.getEntity(id) instanceof Villager worker) || !worker.isAlive()
                    || worker.isSleeping() || KingdomVillagerAi.respondingToDanger(worker)
                    || worker.distanceToSqr(origin.getX(), origin.getY(), origin.getZ()) > 64 * 64) continue;
            for (int offset = 0; offset < staging.size(); offset++) {
                BlockPos spot = staging.get((i + offset) % staging.size());
                if (!level.hasChunkAt(spot) || !level.isEmptyBlock(spot) || !level.isEmptyBlock(spot.above())
                        || !level.getBlockState(spot.below()).isFaceSturdy(level, spot.below(), Direction.UP)) continue;
                if (worker.distanceToSqr(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5) > 4) {
                    if (!worker.getNavigation().moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.55)) continue;
                } else {
                    arrived = true;
                    worker.getLookControl().setLookAt(origin.getX() + 2.5, origin.getY() + 1.5, origin.getZ() + 2.5);
                }
                break;
            }
        }
        return arrived;
    }

    private static boolean loaded(ServerLevel level, BlockPos origin) {
        return level.hasChunkAt(origin) && level.hasChunkAt(origin.offset(KingdomBlueprint.WIDTH - 1, 0, 0))
                && level.hasChunkAt(origin.offset(0, 0, KingdomBlueprint.WIDTH - 1))
                && level.hasChunkAt(origin.offset(KingdomBlueprint.WIDTH - 1, 0, KingdomBlueprint.WIDTH - 1));
    }

    static boolean supported(Project project) {
        return project.rotation >= 0 && project.rotation <= 3
                && ((KingdomBlueprint.STORAGE_HOUSE_ID.equals(project.blueprint) && project.version == KingdomBlueprint.VERSION)
                || (KingdomBlueprint.LEGACY_GRANARY_ID.equals(project.blueprint) && project.version == KingdomBlueprint.LEGACY_VERSION));
    }

    static int blockCount(Project project) {
        return supported(project) ? KingdomBlueprint.blockCount(project.version) : 0;
    }

    private static List<KingdomBlueprint.Placement> placements(Project project) {
        return KingdomBlueprint.storageHouse(project.origin, project.rotation, project.version);
    }

    static Map<String, Integer> materials(Project project) {
        if (!supported(project)) return Map.of();
        return project.version == KingdomBlueprint.LEGACY_VERSION ? LEGACY_MATERIALS : MATERIALS;
    }

    private KingdomConstruction() {
    }
}
