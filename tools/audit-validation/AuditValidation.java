package com.ollie.tierborne.dungeon;

import com.mojang.authlib.GameProfile;
import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.data.PlayerProgress;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

/** Runs only with audit.init.gradle in an isolated development world. */
@Mod.EventBusSubscriber(modid = Tierborne.MOD_ID)
public final class AuditValidation {
    @SubscribeEvent
    public static void validate(ServerStartedEvent event) throws Exception {
        SkillLayoutExport.write();
        PlayerProgress progress = new PlayerProgress();
        progress.grantSkillPoints(Integer.MAX_VALUE);
        progress.grantSkillPoints(10);
        require(progress.skillPoints() == Integer.MAX_VALUE, "skill point overflow");
        CompoundTag capped = new CompoundTag();
        capped.putInt("Level", Integer.MAX_VALUE);
        capped.putInt("SkillPoints", -1);
        progress = PlayerProgress.load(capped);
        progress.grantLevel();
        progress.addProgressionExperience(100);
        require(progress.level() == Integer.MAX_VALUE && progress.skillPoints() == 0,
                "maximum level or negative saved skill points");
        require(PlayerProgress.experienceRequired(11) == 1150L
                && PlayerProgress.experienceRequired(12) == 1323L, "XP rounding regression");

        ServerLevel level = event.getServer().getLevel(DungeonManager.DUNGEON_LEVEL);
        require(level != null, "missing dungeon dimension");
        FakePlayer player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "AuditPlayer"));
        player.setPos(10, 70, 10);
        DungeonSavedData data = DungeonSavedData.get(event.getServer());
        DungeonSavedData.Instance instance = new DungeonSavedData.Instance();
        instance.id = 900001;
        instance.state = "ACTIVE";
        instance.party.add(player.getUUID());
        data.instances().put(instance.id, instance);
        try {
            ItemStack sword = new ItemStack(Items.IRON_SWORD);
            sword.setDamageValue(10);
            player.setItemInHand(InteractionHand.MAIN_HAND, sword);
            DungeonDurabilityGuard.tick(player);
            sword.setDamageValue(15);
            DungeonDurabilityGuard.tick(player);
            require(sword.getDamageValue() == 10, "equipped sword wear was not restored");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            DungeonDurabilityGuard.tick(player);
            require(player.getMainHandItem().isEmpty(), "dropped sword was duplicated");
            player.setItemInHand(InteractionHand.MAIN_HAND, sword);
            DungeonDurabilityGuard.tick(player);
            ItemStack replacement = new ItemStack(Items.IRON_SWORD);
            replacement.setDamageValue(100);
            player.setItemInHand(InteractionHand.MAIN_HAND, replacement);
            DungeonDurabilityGuard.tick(player);
            require(replacement.getDamageValue() == 100, "swapping swords repaired a different item");

            ItemStack helmet = new ItemStack(Items.IRON_HELMET);
            player.setItemSlot(EquipmentSlot.HEAD, helmet);
            DungeonDurabilityGuard.tick(player);
            helmet.setDamageValue(5);
            player.getInventory().selected = 1;
            DungeonDurabilityGuard.tick(player);
            require(helmet.getDamageValue() == 0, "hotbar change bypassed armor protection");
            player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            DungeonDurabilityGuard.tick(player);
            require(player.getItemBySlot(EquipmentSlot.HEAD).isEmpty(), "unequipped armor was duplicated");

            DungeonManager.captureReturnPoint(player);
            DungeonManager.discardReturnPoint(event.getServer(), player.getUUID());
            require(data.returnPoints().containsKey(player.getUUID()), "active dungeon return point erased");

            PartySavedData parties = PartySavedData.get(event.getServer());
            UUID leader = UUID.randomUUID();
            parties.parties.put(leader, new LinkedHashSet<>(List.of(leader, player.getUUID())));
            parties.rebuildMemberIndex();
            PartySavedData.PendingDungeon pending = new PartySavedData.PendingDungeon(leader, "orc_lush");
            pending.accepted.add(player.getUUID());
            parties.pendingDungeons.put(leader, pending);
            DungeonPartyManager.leave(player);
            require(!pending.accepted.contains(player.getUUID()), "party leaver retained dungeon acceptance");
            require(data.returnPoints().containsKey(player.getUUID()), "party leave erased dungeon exit");
            parties.parties.remove(leader);
            parties.pendingDungeons.remove(leader);
            parties.rebuildMemberIndex();

            for (String id : List.of("fireball", "flame_slash", "chain_lightning_projectile",
                    "ice_projectile", "orc_projectile")) {
                var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("tierborne", id));
                require(type != null, "missing projectile " + id);
                Projectile original = (Projectile) type.create(level);
                original.setOwner(player);
                CompoundTag saved = new CompoundTag();
                original.saveWithoutId(saved);
                require(saved.hasUUID("Owner") && saved.getUUID("Owner").equals(player.getUUID()),
                        id + " did not save its owner");
                Projectile restored = (Projectile) type.create(level);
                restored.load(saved);
                CompoundTag resaved = new CompoundTag();
                restored.saveWithoutId(resaved);
                require(resaved.hasUUID("Owner") && resaved.getUUID("Owner").equals(player.getUUID()),
                        id + " did not reload its owner");
            }
        } finally {
            DungeonDurabilityGuard.clear(player);
            data.instances().remove(instance.id);
            data.returnPoints().remove(player.getUUID());
            data.changed();
        }
        IceProjectileValidation.validate(event.getServer().overworld());
        String result = "PASS: progression overflow and rounding; equipment wear, swaps, drops and hotbar changes; "
                + "party departure and dungeon return points; owner save/load for five projectile types; "
                + "witch and iceologer single-projectile impacts, legacy iceologer shots, "
                + "single-spike Arcane Strike without impact spread; eight damaging Frozen Blaze shards "
                + "at 45-degree spacing without repeat bursts; unchanged Snowball Spirit and other player ice impacts.";
        Files.writeString(Path.of("audit-validation.txt"), result + System.lineSeparator());
        Tierborne.LOGGER.info(result);
        event.getServer().halt(false);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("Audit regression: " + message);
    }
}
