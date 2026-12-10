package com.ollie.tierborne.progression;

import com.ollie.tierborne.data.PlayerProgress;
import com.ollie.tierborne.data.PlayerProgressSavedData;
import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.network.ModNetwork;
import com.ollie.tierborne.entity.OrcMob;
import com.ollie.tierborne.TierborneEvents;
import com.ollie.tierborne.item.ModToolMaterial;
import com.ollie.tierborne.item.TierborneArmorItem;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ProgressionRuntime {
    private static final int EXPLORATION_CHECK_TICKS = 200;

    private ProgressionRuntime() {}

    public static void tick(ServerPlayer player) {
        clearVanillaExperience(player);
        if (player.tickCount % 20 == 0) stripEnchantments(player);
        if (player.tickCount % EXPLORATION_CHECK_TICKS != 0) return;

        PlayerProgressSavedData data = PlayerProgressSavedData.get(player.getServer());
        PlayerProgress progress = data.get(player.getUUID());
        player.level.getBiome(player.blockPosition()).unwrapKey().ifPresent(biomeKey -> {
            if (progress.discoverBiome(biomeKey.location().toString())) {
                int experience = RpgBalanceConfig.BIOME_DISCOVERY_EXPERIENCE.get();
                award(player, data, progress, experience, Component.literal("Biome discovery"));
                player.displayClientMessage(Component.translatable(
                        "message.tierborne.biome_discovered", biomeKey.location().getPath(), experience), true);
            }
        });
    }

    public static void rewardVanillaMobKill(ServerPlayer player, LivingEntity defeated) {
        if (!(defeated instanceof Mob)) return;
        if (defeated instanceof OrcMob orc) {
            int experience = switch (orc.kind()) {
                case WARRIOR -> RpgBalanceConfig.ORC_WARRIOR_EXPERIENCE.get();
                case SPEARTHROWER -> RpgBalanceConfig.ORC_SPEARTHROWER_EXPERIENCE.get();
                case SHAMAN -> RpgBalanceConfig.ORC_SHAMAN_EXPERIENCE.get();
                default -> 0;
            };
            awardShared(player, experience, defeated.getDisplayName());
            return;
        }
        ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(defeated.getType());
        if (entityId == null || !ResourceLocation.DEFAULT_NAMESPACE.equals(entityId.getNamespace())) return;
        PlayerProgress progress = PlayerProgressSavedData.get(player.getServer()).get(player.getUUID());
        if (progress.level() >= 5 && !(defeated instanceof Enemy)) return;
        int experience = RpgBalanceConfig.VANILLA_MOB_EXPERIENCE.get();
        awardShared(player, experience, defeated.getDisplayName());
    }

    public static void rewardRaidWave(ServerPlayer player, int wave) {
        int experience = RpgBalanceConfig.RAID_WAVE_EXPERIENCE.get();
        awardShared(player, experience, Component.literal("Orc raid wave " + wave));
    }

    public static Set<UUID> onlinePartyMembers(ServerPlayer player) {
        Set<UUID> party = com.ollie.tierborne.dungeon.DungeonPartyManager.members(player);
        return party.stream().filter(id -> player.getServer().getPlayerList().getPlayer(id) != null)
                .collect(java.util.stream.Collectors.toSet());
    }

    public static void rewardFirstClear(net.minecraft.server.MinecraftServer server,
                                        Collection<UUID> participantIds, String activityId,
                                        Component source) {
        List<UUID> participants = participantIds.stream().distinct()
                .sorted(Comparator.comparing(UUID::toString))
                .toList();
        if (participants.isEmpty()) return;

        PlayerProgressSavedData data = PlayerProgressSavedData.get(server);
        for (UUID participantId : participants) {
            PlayerProgress progress = data.get(participantId);
            boolean hadRuler = progress.canFoundKingdom();
            if (!progress.claimFirstClearReward(activityId)) continue;
            progress.grantLevel();
            data.changed();
            ServerPlayer participant = server.getPlayerList().getPlayer(participantId);
            if (participant == null) continue;
            TierborneEvents.applySkillEffects(participant, progress);
            ModNetwork.sync(participant);
            if (!hadRuler && progress.canFoundKingdom()) {
                participant.sendSystemMessage(Component.literal("You unlocked Ruler. You can now found a kingdom at a Town Hall."));
            }
            participant.displayClientMessage(Component.translatable(
                    "message.tierborne.first_clear_level", source, progress.level(), progress.skillPoints()), true);
        }
    }

    public static void rewardCompletionExperience(net.minecraft.server.MinecraftServer server,
                                                  Collection<UUID> participantIds, int amount,
                                                  Component source) {
        if (amount <= 0) return;
        List<ServerPlayer> participants = participantIds.stream()
                .map(id -> server.getPlayerList().getPlayer(id))
                .filter(java.util.Objects::nonNull)
                .distinct()
                .sorted(Comparator.comparing(player -> player.getUUID().toString()))
                .toList();
        if (!participants.isEmpty()) {
            distribute(PlayerProgressSavedData.get(server), participants, amount, source);
        }
    }

    public static void clearVanillaExperience(ServerPlayer player) {
        player.totalExperience = 0;
        player.experienceLevel = 0;
        player.experienceProgress = 0.0F;
    }

    public static void resetExperienceOnDeath(ServerPlayer player) {
        PlayerProgressSavedData data = PlayerProgressSavedData.get(player.getServer());
        long lost = data.get(player.getUUID()).resetCurrentLevelExperience();
        data.changed();
        if (lost > 0) {
            player.displayClientMessage(Component.literal("Death removed " + lost
                    + " Tierborne XP. Your current level and skills were preserved."), true);
        }
    }

    public static void stripEnchantments(ServerPlayer player) {
        boolean changed = false;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack current = player.getInventory().getItem(slot);
            ItemStack sanitized = sanitize(current);
            if (sanitized != current) {
                player.getInventory().setItem(slot, sanitized);
                changed = true;
            } else if (removeEnchantmentTags(current)) {
                changed = true;
            }
        }
        ItemStack carried = player.containerMenu.getCarried();
        ItemStack sanitizedCarried = sanitize(carried);
        if (sanitizedCarried != carried) {
            player.containerMenu.setCarried(sanitizedCarried);
            changed = true;
        } else if (removeEnchantmentTags(carried)) {
            changed = true;
        }
        if (changed) player.containerMenu.broadcastChanges();
    }

    public static ItemStack sanitize(ItemStack stack) {
        if (stack.isEmpty()) return stack;
        if (!stack.is(Items.ENCHANTED_BOOK)) return stack;
        ItemStack book = new ItemStack(Items.BOOK, stack.getCount());
        if (stack.hasCustomHoverName()) book.setHoverName(stack.getHoverName());
        return book;
    }

    public static boolean removeEnchantmentTags(ItemStack stack) {
        if (stack.isEmpty() || stack.getTag() == null) return false;
        boolean changed = stack.getTag().contains("Enchantments")
                || stack.getTag().contains("StoredEnchantments");
        stack.removeTagKey("Enchantments");
        stack.removeTagKey("StoredEnchantments");
        return changed;
    }

    public static void rewardFirstTierCraft(ServerPlayer player, ItemStack crafted) {
        String category;
        int tier;
        int experience;
        if (crafted.getItem() instanceof TierborneArmorItem armor) {
            category = "armor";
            tier = armor.progressionTier();
            experience = RpgBalanceConfig.FIRST_ARMOR_TIER_CRAFT_EXPERIENCE.get();
        } else if (crafted.getItem() instanceof ArmorItem armor
                && armor.getMaterial() == ArmorMaterials.LEATHER) {
            category = "armor";
            tier = 1;
            experience = RpgBalanceConfig.FIRST_ARMOR_TIER_CRAFT_EXPERIENCE.get();
        } else if (crafted.getItem() instanceof ArmorItem armor
                && armor.getMaterial() == ArmorMaterials.CHAIN) {
            category = "armor";
            tier = 3;
            experience = RpgBalanceConfig.FIRST_ARMOR_TIER_CRAFT_EXPERIENCE.get();
        } else if (crafted.getItem() instanceof TieredItem tiered
                && tiered.getTier() instanceof ModToolMaterial material) {
            category = "tool";
            tier = material.progressionTier();
            experience = RpgBalanceConfig.FIRST_TOOL_TIER_CRAFT_EXPERIENCE.get();
        } else if (crafted.getItem() instanceof TieredItem tiered && tiered.getTier() == Tiers.WOOD) {
            category = "tool";
            tier = 1;
            experience = RpgBalanceConfig.FIRST_TOOL_TIER_CRAFT_EXPERIENCE.get();
        } else if (crafted.getItem() instanceof TieredItem tiered && tiered.getTier() == Tiers.STONE) {
            category = "tool";
            tier = 2;
            experience = RpgBalanceConfig.FIRST_TOOL_TIER_CRAFT_EXPERIENCE.get();
        } else if (crafted.getItem() instanceof TieredItem tiered && tiered.getTier() == Tiers.IRON) {
            category = "tool";
            tier = 4;
            experience = RpgBalanceConfig.FIRST_TOOL_TIER_CRAFT_EXPERIENCE.get();
        } else {
            return;
        }

        PlayerProgressSavedData data = PlayerProgressSavedData.get(player.getServer());
        PlayerProgress progress = data.get(player.getUUID());
        if (!progress.claimFirstTierCraftReward(category, tier)) return;
        data.changed();
        award(player, data, progress, experience,
                Component.literal("first tier " + tier + " " + category));
    }

    private static void award(ServerPlayer player, PlayerProgressSavedData data,
                              PlayerProgress progress, int amount, Component source) {
        if (amount <= 0) return;
        int levelsGained = progress.addProgressionExperience(amount);
        data.changed();
        if (levelsGained > 0) TierborneEvents.applySkillEffects(player, progress);
        ModNetwork.sync(player);
        if (levelsGained > 0) {
            player.displayClientMessage(Component.translatable(
                    "message.tierborne.level_up", progress.level(), progress.skillPoints()), true);
        } else {
            player.displayClientMessage(Component.translatable(
                    "message.tierborne.progression_xp", amount, source), true);
        }
    }

    private static void awardShared(ServerPlayer sourcePlayer, int amount, Component source) {
        if (amount <= 0) return;
        List<ServerPlayer> recipients = new ArrayList<>();
        for (UUID memberId : onlinePartyMembers(sourcePlayer)) {
            ServerPlayer member = sourcePlayer.getServer().getPlayerList().getPlayer(memberId);
            if (member != null) recipients.add(member);
        }
        if (recipients.isEmpty()) recipients.add(sourcePlayer);
        recipients.sort(Comparator.comparing(player -> player.getUUID().equals(sourcePlayer.getUUID()) ? "" : player.getUUID().toString()));
        distribute(PlayerProgressSavedData.get(sourcePlayer.getServer()), recipients, amount, source);
    }

    private static void distribute(PlayerProgressSavedData data, List<ServerPlayer> recipients,
                                   int totalAmount, Component source) {
        int share = totalAmount / recipients.size();
        int remainder = totalAmount % recipients.size();
        for (int index = 0; index < recipients.size(); index++) {
            int amount = share + (index < remainder ? 1 : 0);
            if (amount > 0) award(recipients.get(index), data,
                    data.get(recipients.get(index).getUUID()), amount, source);
        }
    }
}
