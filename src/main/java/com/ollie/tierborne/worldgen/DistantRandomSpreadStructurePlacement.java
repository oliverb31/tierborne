package com.ollie.tierborne.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

public final class DistantRandomSpreadStructurePlacement extends RandomSpreadStructurePlacement {
    public static final Codec<DistantRandomSpreadStructurePlacement> CODEC =
            RecordCodecBuilder.<DistantRandomSpreadStructurePlacement>mapCodec(instance ->
                    instance.group(
                            RegistryFileCodec.create(Registry.STRUCTURE_SET_REGISTRY,
                                            StructureSet.DIRECT_CODEC, false)
                                    .fieldOf("other_set")
                                    .forGetter(DistantRandomSpreadStructurePlacement::otherSet),
                            Codec.intRange(1, 64)
                                    .fieldOf("exclusion_chunks")
                                    .forGetter(DistantRandomSpreadStructurePlacement::exclusionChunks),
                            Codec.intRange(1, 128)
                                    .fieldOf("maximum_distance_chunks")
                                    .forGetter(DistantRandomSpreadStructurePlacement::maximumDistanceChunks),
                            Codec.intRange(0, 4096)
                                    .fieldOf("spacing")
                                    .forGetter(RandomSpreadStructurePlacement::spacing),
                            Codec.intRange(0, 4096)
                                    .fieldOf("separation")
                                    .forGetter(RandomSpreadStructurePlacement::separation),
                            RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR)
                                    .forGetter(RandomSpreadStructurePlacement::spreadType),
                            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt")
                                    .forGetter(DistantRandomSpreadStructurePlacement::salt)
                    ).apply(instance, DistantRandomSpreadStructurePlacement::new))
                    .flatXmap(placement -> {
                                if (placement.spacing() <= placement.separation()) {
                                    return DataResult.error("Spacing has to be larger than separation");
                                }
                                if (placement.maximumDistanceChunks <= placement.exclusionChunks) {
                                    return DataResult.error("Maximum village distance must exceed the exclusion distance");
                                }
                                return DataResult.success(placement);
                            },
                            DataResult::success)
                    .codec();

    private final Holder<StructureSet> otherSet;
    private final int exclusionChunks;
    private final int maximumDistanceChunks;

    public DistantRandomSpreadStructurePlacement(Holder<StructureSet> otherSet, int exclusionChunks,
                                                  int maximumDistanceChunks, int spacing, int separation,
                                                  RandomSpreadType spreadType, int salt) {
        super(spacing, separation, spreadType, salt);
        this.otherSet = otherSet;
        this.exclusionChunks = exclusionChunks;
        this.maximumDistanceChunks = maximumDistanceChunks;
    }

    private Holder<StructureSet> otherSet() {
        return otherSet;
    }

    private int exclusionChunks() {
        return exclusionChunks;
    }

    private int maximumDistanceChunks() {
        return maximumDistanceChunks;
    }

    @Override
    protected boolean isPlacementChunk(ChunkGenerator generator, RandomState randomState,
                                       long seed, int chunkX, int chunkZ) {
        return super.isPlacementChunk(generator, randomState, seed, chunkX, chunkZ)
                && !generator.hasStructureChunkInRange(
                        otherSet, randomState, seed, chunkX, chunkZ, exclusionChunks)
                && generator.hasStructureChunkInRange(
                        otherSet, randomState, seed, chunkX, chunkZ, maximumDistanceChunks);
    }

    @Override
    public StructurePlacementType<?> type() {
        return ModStructurePlacementTypes.DISTANT_RANDOM_SPREAD.get();
    }
}
