package com.ollie.tierborne.kingdom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class KingdomBlueprint {
    public static final String GRANARY_ID = "tierborne:granary";
    static final int VERSION = 1;
    public static final int WIDTH = 5;
    public static final int HEIGHT = 4;

    static int blockCount() {
        return granary(BlockPos.ZERO, 0).size();
    }

    static List<Placement> granary(BlockPos origin, int rotation) {
        List<Placement> placements = new ArrayList<>();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                for (int z = 0; z < WIDTH; z++) {
                    BlockState state = blockAt(x, y, z);
                    if (state != null) {
                        placements.add(new Placement(origin.offset(offset(x, y, z, rotation)),
                                state.rotate(Rotation.values()[rotation])));
                    }
                }
            }
        }
        return placements;
    }

    static Map<String, Integer> materials() {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Placement placement : granary(BlockPos.ZERO, 0)) {
            result.merge(itemKey(placement.state.getBlock().asItem()), 1, Integer::sum);
        }
        return result;
    }

    static String itemKey(Item item) {
        return ForgeRegistries.ITEMS.getKey(item).toString();
    }

    private static BlockState blockAt(int x, int y, int z) {
        if (y == 0) return Blocks.COBBLESTONE.defaultBlockState();
        if (y == HEIGHT - 1) return Blocks.SPRUCE_PLANKS.defaultBlockState();
        if (x == 2 && z == 0) return null;
        if ((x == 0 || x == WIDTH - 1) && (z == 0 || z == WIDTH - 1)) {
            return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
        }
        if (x == 0 || x == WIDTH - 1 || z == 0 || z == WIDTH - 1) {
            return Blocks.SPRUCE_PLANKS.defaultBlockState();
        }
        return x == 2 && y == 1 && z == 3 ? Blocks.BARREL.defaultBlockState() : null;
    }

    private static BlockPos offset(int x, int y, int z, int rotation) {
        int edge = WIDTH - 1;
        return switch (rotation) {
            case 1 -> new BlockPos(edge - z, y, x);
            case 2 -> new BlockPos(edge - x, y, edge - z);
            case 3 -> new BlockPos(z, y, edge - x);
            default -> new BlockPos(x, y, z);
        };
    }

    record Placement(BlockPos position, BlockState state) {
        String material() {
            return itemKey(state.getBlock().asItem());
        }
    }

    private KingdomBlueprint() {
    }
}
