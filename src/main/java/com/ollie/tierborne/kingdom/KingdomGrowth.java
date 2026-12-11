package com.ollie.tierborne.kingdom;

import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.kingdom.KingdomSavedData.Kingdom;
import com.ollie.tierborne.kingdom.KingdomSavedData.Settlement;
import com.ollie.tierborne.kingdom.KingdomSavedData.Territory;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

final class KingdomGrowth {
    static String upgrade(KingdomSavedData data, Kingdom kingdom, Settlement settlement) {
        if (settlement.townHallLevel >= 2) return "This Town Hall is already Level 2.";
        int required = RpgBalanceConfig.KINGDOM_TOWN_MINIMUM_RESIDENTS.get();
        if (settlement.residents.size() + kingdom.citizens.size() < required) {
            return "A Level 2 Town Hall needs at least " + required + " residents.";
        }
        if (!hasStorageHouse(settlement)) return "Complete a Storage House before upgrading your Town Hall.";
        int cost = RpgBalanceConfig.KINGDOM_TOWN_UPGRADE_COST.get();
        if (kingdom.treasury < cost) return "The Town Hall upgrade costs " + cost + " treasury coin.";
        kingdom.treasury -= cost;
        settlement.townHallLevel = 2;
        data.setDirty();
        return "Town Hall upgraded to Level 2. One border extension is now available.";
    }

    static boolean hasStorageHouse(Settlement settlement) {
        return settlement.buildings.stream().anyMatch(project -> KingdomBlueprint.STORAGE_HOUSE_ID.equals(project.blueprint)
                || KingdomBlueprint.LEGACY_GRANARY_ID.equals(project.blueprint));
    }

    static Territory extension(Territory current, String direction, int blocks) {
        int x = current.minX();
        int z = current.minZ();
        int width = current.width();
        int depth = current.depth();
        return switch (direction) {
            case "north" -> new Territory(x, z - blocks, width, depth + blocks);
            case "south" -> new Territory(x, z, width, depth + blocks);
            case "west" -> new Territory(x - blocks, z, width + blocks, depth);
            case "east" -> new Territory(x, z, width + blocks, depth);
            default -> null;
        };
    }

    static String expansionBlocker(ServerLevel level, KingdomSavedData data, Settlement settlement, Territory proposed) {
        if (settlement.townHallLevel < 2) return "Upgrade the Town Hall to Level 2 to expand.";
        if (settlement.firstExpansionUsed) return "This settlement has already used its Level 2 expansion.";
        if (proposed == null) return "Choose a direction for the border extension.";
        if (!level.getWorldBorder().isWithinBounds(new BlockPos(proposed.minX(), 0, proposed.minZ()))
                || !level.getWorldBorder().isWithinBounds(new BlockPos(proposed.maxX(), 0, proposed.maxZ()))) {
            return "The extension would cross the world border.";
        }
        if (data.settlements.values().stream().anyMatch(other -> other != settlement
                && other.dimension.equals(settlement.dimension) && other.territory.overlaps(proposed))) {
            return "The new border would overlap another settlement.";
        }
        return "";
    }

    static void snapshot(CompoundTag state, Kingdom kingdom, Settlement settlement) {
        state.putLong("Treasury", kingdom.treasury);
        state.putInt("TownHallLevel", settlement.townHallLevel);
        state.putBoolean("ExpansionUsed", settlement.firstExpansionUsed);
        state.putInt("ExpansionBlocks", RpgBalanceConfig.KINGDOM_FIRST_EXPANSION_BLOCKS.get());
        state.putInt("TownUpgradeCost", RpgBalanceConfig.KINGDOM_TOWN_UPGRADE_COST.get());
        state.putInt("TownMinimumResidents", RpgBalanceConfig.KINGDOM_TOWN_MINIMUM_RESIDENTS.get());
        state.putBoolean("HasStorageHouse", hasStorageHouse(settlement));
        state.putInt("ExpeditionReward", RpgBalanceConfig.KINGDOM_ORC_EXPEDITION_REWARD.get());
        state.putString("ExpeditionStatus", kingdom.orcExpeditionComplete ? "Completed"
                : kingdom.orcExpeditionDispatched ? "Underway" : kingdom.orcExpedition != null ? "Commissioned" : "Available");
    }

    private KingdomGrowth() {
    }
}
