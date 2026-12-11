package com.ollie.tierborne.registry;

import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.block.MobPathBarrierBlock;
import com.ollie.tierborne.block.OrcishAltarCoreBlock;
import com.ollie.tierborne.block.TownHallBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Tierborne.MOD_ID);

    public static final RegistryObject<Block> ORCISH_ALTAR_CORE = BLOCKS.register("orcish_altar_core",
            () -> new OrcishAltarCoreBlock(BlockBehaviour.Properties.copy(Blocks.MANGROVE_PLANKS)
                    .strength(4.0F, 8.0F)
                    .lightLevel(state -> state.getValue(OrcishAltarCoreBlock.ACTIVE) ? 14 : 4)));

    public static final RegistryObject<Block> TOWN_HALL = BLOCKS.register("town_hall",
            () -> new TownHallBlock(BlockBehaviour.Properties.copy(Blocks.CRAFTING_TABLE)));

    public static final RegistryObject<Block> MOB_PATH_BARRIER = BLOCKS.register("mob_path_barrier",
            () -> new MobPathBarrierBlock(BlockBehaviour.Properties.of(Material.BARRIER)
                    .strength(-1.0F, 3600000.0F)
                    .noCollission()
                    .noLootTable()
                    .noOcclusion()));

    public static final RegistryObject<Block> SILVER_ORE = registerOre("silver_ore", false);
    public static final RegistryObject<Block> DEEPSLATE_SILVER_ORE = registerOre("deepslate_silver_ore", true);
    public static final RegistryObject<Block> RUNIC_ORE = registerOre("runic_ore", false);
    public static final RegistryObject<Block> DEEPSLATE_RUNIC_ORE = registerOre("deepslate_runic_ore", true);
    public static final RegistryObject<Block> STEEL_ORE = registerOre("steel_ore", false);
    public static final RegistryObject<Block> DEEPSLATE_STEEL_ORE = registerOre("deepslate_steel_ore", true);
    public static final RegistryObject<Block> TUNGSTEN_ORE = registerOre("tungsten_ore", false);
    public static final RegistryObject<Block> DEEPSLATE_TUNGSTEN_ORE = registerOre("deepslate_tungsten_ore", true);
    public static final RegistryObject<Block> MITHRIL_ORE = registerOre("mithril_ore", false);
    public static final RegistryObject<Block> DEEPSLATE_MITHRIL_ORE = registerOre("deepslate_mithril_ore", true);
    public static final RegistryObject<Block> URU_ORE = registerOre("uru_ore", false);
    public static final RegistryObject<Block> DEEPSLATE_URU_ORE = registerOre("deepslate_uru_ore", true);
    public static final RegistryObject<Block> ORICHALCUM_ORE = registerOre("orichalcum_ore", false);
    public static final RegistryObject<Block> DEEPSLATE_ORICHALCUM_ORE = registerOre("deepslate_orichalcum_ore", true);
    public static final RegistryObject<Block> ADAMANTITE_ORE = registerOre("adamantite_ore", false);
    public static final RegistryObject<Block> DEEPSLATE_ADAMANTITE_ORE = registerOre("deepslate_adamantite_ore", true);

    private static RegistryObject<Block> registerOre(String name, boolean deepslate) {
        return BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.copy(
                deepslate ? Blocks.DEEPSLATE_DIAMOND_ORE : Blocks.DIAMOND_ORE)));
    }

    private ModBlocks() {
    }
}
