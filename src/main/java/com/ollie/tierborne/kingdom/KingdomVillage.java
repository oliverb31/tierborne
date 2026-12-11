package com.ollie.tierborne.kingdom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

record KingdomVillage(String id, KingdomSavedData.Territory territory) {
    static Optional<KingdomVillage> find(ServerLevel level, BlockPos hall) {
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registry.STRUCTURE_REGISTRY);
        return level.structureManager().startsForStructure(new ChunkPos(hall), structure ->
                        registry.getResourceKey(structure).flatMap(registry::getHolder)
                                .filter(holder -> holder.is(StructureTags.VILLAGE)).isPresent())
                .stream()
                .filter(StructureStart::isValid)
                .filter(start -> covers(start, hall))
                .min(Comparator.<StructureStart>comparingDouble(start -> start.getBoundingBox().getCenter().distSqr(hall))
                        .thenComparingLong(start -> start.getChunkPos().toLong()))
                .map(start -> new KingdomVillage(registry.getKey(start.getStructure()) + "@"
                        + start.getChunkPos().toLong(), footprint(start)));
    }

    private static boolean covers(StructureStart start, BlockPos hall) {
        BoundingBox bounds = bounds(start);
        return hall.getX() >= bounds.minX() && hall.getX() <= bounds.maxX()
                && hall.getZ() >= bounds.minZ() && hall.getZ() <= bounds.maxZ()
                && hall.getY() >= bounds.minY() - 8 && hall.getY() <= bounds.maxY() + 8;
    }

    private static KingdomSavedData.Territory footprint(StructureStart start) {
        BoundingBox bounds = bounds(start);
        return KingdomSavedData.Territory.enclosing(bounds.minX(), bounds.minZ(), bounds.maxX(), bounds.maxZ());
    }

    private static BoundingBox bounds(StructureStart start) {
        return BoundingBox.encapsulatingBoxes(start.getPieces().stream().map(StructurePiece::getBoundingBox).toList())
                .orElseThrow();
    }

    boolean censusLoaded(ServerLevel level) {
        for (int x = (territory.minX() - 16) >> 4; x <= (territory.maxX() + 16) >> 4; x++) {
            for (int z = (territory.minZ() - 16) >> 4; z <= (territory.maxZ() + 16) >> 4; z++) {
                if (!level.getChunkSource().hasChunk(x, z)) return false;
            }
        }
        return true;
    }

    List<Villager> residents(ServerLevel level) {
        AABB search = new AABB(territory.minX() - 16, level.getMinBuildHeight(), territory.minZ() - 16,
                territory.maxX() + 17, level.getMaxBuildHeight(), territory.maxZ() + 17);
        var claimedHomes = new HashSet<BlockPos>();
        return level.getEntitiesOfClass(Villager.class, search, Villager::isAlive).stream()
                .sorted(Comparator.comparing(Villager::getUUID))
                .filter(villager -> villager.getBrain().getMemory(MemoryModuleType.HOME)
                        .filter(home -> validHome(level, home) && claimedHomes.add(home.pos())).isPresent())
                .toList();
    }

    private boolean validHome(ServerLevel level, GlobalPos home) {
        BlockPos bed = home.pos();
        if (!home.dimension().equals(level.dimension()) || !territory.contains(bed) || !level.hasChunkAt(bed)) {
            return false;
        }
        var state = level.getBlockState(bed);
        return state.getBlock() instanceof BedBlock && state.getValue(BedBlock.PART) == BedPart.HEAD
                && level.getPoiManager().existsAtPosition(PoiTypes.HOME, bed)
                && level.getPoiManager().getFreeTickets(bed) == 0;
    }
}
