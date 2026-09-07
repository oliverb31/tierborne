package com.ollie.tierborne.combat;

import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.data.PlayerProgress;
import com.ollie.tierborne.data.PlayerProgressSavedData;
import com.ollie.tierborne.playerclass.GeneralSkillTree;
import com.ollie.tierborne.playerclass.AlternateAttackDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ExplorerCombat {
    private static final String STRUCTURE_X_TAG = "tierborne:explorer_structure_x";
    private static final String STRUCTURE_Z_TAG = "tierborne:explorer_structure_z";
    private static final String STRUCTURE_ID_TAG = "tierborne:explorer_structure_id";
    private static final Map<UUID, State> STATES = new HashMap<>();

    private ExplorerCombat() {
    }

    public static boolean input(ServerPlayer player, AbilityAction action) {
        PlayerProgress progress = progress(player);
        State state = state(player);
        long now = player.level.getGameTime();
        if (action == AbilityAction.UTILITY_START && progress.hasSkill(GeneralSkillTree.WALL_CLIMB)) {
            if (state.wallClimbCooldownUntil > now) {
                player.displayClientMessage(Component.literal("Wall Climb is still recovering."), true);
            } else {
                int duration = RpgBalanceConfig.ticks(progress.hasSkill(GeneralSkillTree.WALL_CLIMB_DURATION)
                        ? RpgBalanceConfig.EXPLORER_WALL_CLIMB_UPGRADED_SECONDS
                        : RpgBalanceConfig.EXPLORER_WALL_CLIMB_SECONDS);
                state.wallClimbUntil = now + duration;
                state.wallClimbDuration = duration;
                player.displayClientMessage(Component.literal("Wall Climb started."), true);
            }
            return true;
        }
        if (action == AbilityAction.UTILITY_STOP && state.wallClimbUntil > 0L) {
            stopWallClimb(player, state, now);
            return true;
        }
        return false;
    }

    public static boolean alternate(ServerPlayer player, String id) {
        State state = state(player);
        long now = player.level.getGameTime();
        if ("explorer_zoom".equals(id)) {
            if (state.mobFinderUntil > now) {
                stopMobFinder(player, state, now, "Mob Finder cancelled.");
            } else if (state.mobFinderCooldownUntil > now) {
                player.displayClientMessage(Component.literal("Mob Finder is ready in "
                        + String.format(java.util.Locale.ROOT, "%.1f",
                        (state.mobFinderCooldownUntil - now) / 20.0D) + "s."), true);
            } else {
                state.mobFinderDuration = RpgBalanceConfig.ticks(
                        RpgBalanceConfig.EXPLORER_MOB_FINDER_DURATION_SECONDS);
                state.mobFinderUntil = now + Math.max(1, state.mobFinderDuration);
                player.displayClientMessage(Component.literal("Mob Finder activated."), true);
            }
            return true;
        }
        if (!"explorer_structure_find".equals(id)) return false;
        if (state.structureCooldownUntil > now) {
            player.displayClientMessage(Component.literal("Structure Finder is still recovering."), true);
            return true;
        }
        findStructure(player);
        state.structureCooldownDuration = RpgBalanceConfig.ticks(RpgBalanceConfig.EXPLORER_STRUCTURE_FIND_COOLDOWN_SECONDS);
        state.structureCooldownUntil = now + state.structureCooldownDuration;
        return true;
    }

    public static void tick(ServerPlayer player) {
        State state = state(player);
        PlayerProgress progress = progress(player);
        long now = player.level.getGameTime();
        if (state.wallClimbUntil > 0L) {
            if (now >= state.wallClimbUntil || !progress.hasSkill(GeneralSkillTree.WALL_CLIMB)) {
                stopWallClimb(player, state, now);
            } else if (player.horizontalCollision) {
                Vec3 movement = player.getDeltaMovement();
                player.setDeltaMovement(movement.x,
                        Math.max(movement.y, RpgBalanceConfig.EXPLORER_WALL_CLIMB_SPEED.get()), movement.z);
                player.fallDistance = 0.0F;
                pullOverLedge(player);
            }
        }
        if (progress.hasSkill(GeneralSkillTree.LADDER_SPEED) && onLadder(player)) {
            Vec3 movement = player.getDeltaMovement();
            if (movement.y > 0.0D || player.horizontalCollision) {
                player.setDeltaMovement(movement.x,
                        Math.max(movement.y, RpgBalanceConfig.EXPLORER_LADDER_CLIMB_SPEED.get()), movement.z);
                player.fallDistance = 0.0F;
            }
        }
        if (state.mobFinderUntil > 0L && (now >= state.mobFinderUntil
                || !progress.hasSkill(GeneralSkillTree.VISUAL_ZOOM))) {
            stopMobFinder(player, state, now, "Mob Finder ended.");
        }
    }

    public static List<AbilityStatus> statuses(ServerPlayer player) {
        State state = state(player);
        long now = player.level.getGameTime();
        List<AbilityStatus> statuses = new ArrayList<>();
        if (state.wallClimbUntil > now) statuses.add(new AbilityStatus("Wall Climb",
                (int) (state.wallClimbUntil - now), Math.max(1, state.wallClimbDuration), true, "ACTIVE"));
        else if (state.wallClimbCooldownUntil > now) statuses.add(new AbilityStatus("Wall Climb",
                (int) (state.wallClimbCooldownUntil - now), Math.max(1, state.wallClimbCooldownDuration), false, "COOLDOWN"));
        if (state.mobFinderUntil > now) statuses.add(new AbilityStatus("Mob Finder",
                (int) (state.mobFinderUntil - now), Math.max(1, state.mobFinderDuration), true, "ACTIVE"));
        else if (state.mobFinderCooldownUntil > now) statuses.add(new AbilityStatus("Mob Finder",
                (int) (state.mobFinderCooldownUntil - now),
                Math.max(1, state.mobFinderCooldownDuration), false, "COOLDOWN"));
        if (state.structureCooldownUntil > now) statuses.add(new AbilityStatus("Structure Finder",
                (int) (state.structureCooldownUntil - now), Math.max(1, state.structureCooldownDuration), false, "COOLDOWN"));
        return statuses;
    }

    public static void reset(ServerPlayer player) {
        STATES.remove(player.getUUID());
    }

    private static void stopWallClimb(ServerPlayer player, State state, long now) {
        if (state.wallClimbUntil <= 0L) return;
        state.wallClimbUntil = 0L;
        state.wallClimbCooldownDuration = RpgBalanceConfig.ticks(RpgBalanceConfig.EXPLORER_WALL_CLIMB_COOLDOWN_SECONDS);
        state.wallClimbCooldownUntil = now + state.wallClimbCooldownDuration;
        player.displayClientMessage(Component.literal("Wall Climb ended."), true);
    }

    private static void stopMobFinder(ServerPlayer player, State state, long now, String message) {
        if (state.mobFinderUntil <= 0L) return;
        state.mobFinderUntil = 0L;
        state.mobFinderCooldownDuration = RpgBalanceConfig.ticks(
                RpgBalanceConfig.EXPLORER_MOB_FINDER_COOLDOWN_SECONDS);
        state.mobFinderCooldownUntil = now + Math.max(1, state.mobFinderCooldownDuration);
        player.displayClientMessage(Component.literal(message), true);
    }

    private static void pullOverLedge(ServerPlayer player) {
        Vec3 facing = player.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize();
        if (facing.lengthSqr() < 0.01D) return;
        BlockPos chestAhead = new BlockPos(player.getX() + facing.x * 0.65D,
                player.getY() + 1.0D, player.getZ() + facing.z * 0.65D);
        BlockPos headAhead = chestAhead.above();
        if (!player.level.getBlockState(chestAhead).isAir() || !player.level.getBlockState(headAhead).isAir()) return;
        Vec3 pull = facing.scale(0.18D);
        player.setDeltaMovement(player.getDeltaMovement().add(pull.x, 0.12D, pull.z));
    }

    private static boolean onLadder(ServerPlayer player) {
        return player.level.getBlockState(player.blockPosition()).is(Blocks.LADDER)
                || player.level.getBlockState(player.blockPosition().above()).is(Blocks.LADDER);
    }

    private static void findStructure(ServerPlayer player) {
        ServerLevel level = player.getLevel();
        int radius = RpgBalanceConfig.EXPLORER_STRUCTURE_SEARCH_RADIUS_CHUNKS.get();
        BlockPos origin = player.blockPosition();
        List<FoundStructure> matches = new ArrayList<>();
        add(matches, level.findNearestMapStructure(StructureTags.ON_WOODLAND_EXPLORER_MAPS, origin, radius, false), "woodland explorer structure");
        add(matches, level.findNearestMapStructure(StructureTags.ON_OCEAN_EXPLORER_MAPS, origin, radius, false), "ocean explorer structure");
        add(matches, level.findNearestMapStructure(StructureTags.ON_TREASURE_MAPS, origin, radius, false), "treasure structure");
        FoundStructure nearest = matches.stream()
                .min(Comparator.comparingDouble(match -> match.position.distSqr(origin))).orElse(null);
        if (nearest == null) {
            player.displayClientMessage(Component.literal("No structure was found within " + radius + " chunks."), false);
            return;
        }
        BlockPos found = nearest.position;
        String id = nearest.description;
        player.getPersistentData().putInt(STRUCTURE_X_TAG, found.getX());
        player.getPersistentData().putInt(STRUCTURE_Z_TAG, found.getZ());
        player.getPersistentData().putString(STRUCTURE_ID_TAG, id);
        int distance = (int) Math.round(Math.sqrt(found.distSqr(origin)));
        player.displayClientMessage(Component.literal("Structure found: " + id + " at X " + found.getX()
                + ", Z " + found.getZ() + " (" + distance + " blocks). Saved for the future map."), false);
    }

    private static void add(List<FoundStructure> matches, BlockPos position, String description) {
        if (position != null) matches.add(new FoundStructure(position, description));
    }

    private static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.getUUID(), ignored -> new State());
    }

    private static PlayerProgress progress(ServerPlayer player) {
        return PlayerProgressSavedData.get(player.getServer()).get(player.getUUID());
    }

    private static final class State {
        long wallClimbUntil;
        int wallClimbDuration;
        long wallClimbCooldownUntil;
        int wallClimbCooldownDuration;
        long mobFinderUntil;
        int mobFinderDuration;
        long mobFinderCooldownUntil;
        int mobFinderCooldownDuration;
        long structureCooldownUntil;
        int structureCooldownDuration;
    }

    private record FoundStructure(BlockPos position, String description) {
    }
}
