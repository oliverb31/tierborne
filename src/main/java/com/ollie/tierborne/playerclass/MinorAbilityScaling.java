package com.ollie.tierborne.playerclass;

import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.data.PlayerProgress;

/** Shared scaling for the small, repeatable ability nodes used across class trees. */
public final class MinorAbilityScaling {
    private MinorAbilityScaling() {
    }

    public static int count(PlayerProgress progress, String... skillIds) {
        int count = 0;
        for (String skillId : skillIds) {
            if (progress.hasSkill(skillId)) {
                count++;
            }
        }
        return count;
    }

    public static double percentMultiplier(PlayerProgress progress, String... skillIds) {
        return 1.0D + count(progress, skillIds) * RpgBalanceConfig.MINOR_ABILITY_PERCENT_PER_NODE.get() / 100.0D;
    }

    public static double increasedSeconds(double baseSeconds, PlayerProgress progress, String... skillIds) {
        return baseSeconds + count(progress, skillIds) * RpgBalanceConfig.MINOR_ABILITY_SECONDS_PER_NODE.get();
    }

    public static double reducedSeconds(double baseSeconds, PlayerProgress progress, String... skillIds) {
        return Math.max(0.05D,
                baseSeconds - count(progress, skillIds) * RpgBalanceConfig.MINOR_ABILITY_SECONDS_PER_NODE.get());
    }
}
