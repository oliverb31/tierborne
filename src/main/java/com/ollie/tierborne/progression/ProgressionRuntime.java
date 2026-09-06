package com.ollie.tierborne.progression;

import com.ollie.tierborne.data.PlayerProgress;
import com.ollie.tierborne.data.PlayerProgressSavedData;
import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.network.ModNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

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
                        "message.tierborne.biome_discovered", biomeKey.location(), experience), true);
            }
        });
    }

    public static void rewardVanillaMobKill(ServerPlayer player, LivingEntity defeated) {
        if (!(defeated instanceof Mob)) return;
        ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(defeated.getType());
        if (entityId == null || !ResourceLocation.DEFAULT_NAMESPACE.equals(entityId.getNamespace())) return;
        int experience = RpgBalanceConfig.VANILLA_MOB_EXPERIENCE.get();
        PlayerProgressSavedData data = PlayerProgressSavedData.get(player.getServer());
        PlayerProgress progress = data.get(player.getUUID());
        award(player, data, progress, experience, defeated.getDisplayName());
    }

    public static void rewardRaidWave(ServerPlayer player, int wave) {
        int experience = RpgBalanceConfig.RAID_WAVE_EXPERIENCE.get();
        PlayerProgressSavedData data = PlayerProgressSavedData.get(player.getServer());
        award(player, data, data.get(player.getUUID()), experience, Component.literal("Orc raid wave"));
        player.displayClientMessage(Component.translatable(
                "message.tierborne.orc_raid_wave_defeated", wave, experience), true);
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

    private static void award(ServerPlayer player, PlayerProgressSavedData data,
                              PlayerProgress progress, int amount, Component source) {
        if (amount <= 0) return;
        int levelsGained = progress.addProgressionExperience(amount);
        data.changed();
        ModNetwork.sync(player);
        if (levelsGained > 0) {
            player.displayClientMessage(Component.translatable(
                    "message.tierborne.level_up", progress.level(), progress.skillPoints()), true);
        } else {
            player.displayClientMessage(Component.translatable(
                    "message.tierborne.progression_xp", amount, source), true);
        }
    }
}
