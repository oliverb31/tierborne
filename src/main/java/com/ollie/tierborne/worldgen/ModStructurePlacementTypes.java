package com.ollie.tierborne.worldgen;

import com.ollie.tierborne.Tierborne;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModStructurePlacementTypes {
    public static final DeferredRegister<StructurePlacementType<?>> TYPES =
            DeferredRegister.create(Registry.STRUCTURE_PLACEMENT_TYPE_REGISTRY, Tierborne.MOD_ID);

    public static final RegistryObject<StructurePlacementType<DistantRandomSpreadStructurePlacement>>
            DISTANT_RANDOM_SPREAD = TYPES.register("distant_random_spread",
                    () -> () -> DistantRandomSpreadStructurePlacement.CODEC);

    private ModStructurePlacementTypes() {
    }
}
