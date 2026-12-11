package com.ollie.tierborne.dungeon;

import com.ollie.tierborne.config.RpgBalanceConfig;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class DungeonHungerGuard {
    private static final Map<UUID, Float> LAST_EXHAUSTION = new HashMap<>();

    private DungeonHungerGuard() {
    }

    public static void tick(ServerPlayer player) {
        float current = player.getFoodData().getExhaustionLevel();
        if (!DungeonManager.isInsideActiveDungeon(player)) {
            LAST_EXHAUSTION.remove(player.getUUID());
            return;
        }
        Float previous = LAST_EXHAUSTION.get(player.getUUID());
        if (previous != null && current > previous) {
            float multiplier = RpgBalanceConfig.DUNGEON_EXHAUSTION_PERCENT.get().floatValue() / 100.0F;
            current = previous + (current - previous) * multiplier;
            player.getFoodData().setExhaustion(current);
        }
        LAST_EXHAUSTION.put(player.getUUID(), current);
    }

    public static void clear(ServerPlayer player) {
        LAST_EXHAUSTION.remove(player.getUUID());
    }
}
