package com.ollie.tierborne.kingdom;

import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.kingdom.KingdomSavedData.Kingdom;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.UUID;

public final class KingdomExpedition {
    static String commission(KingdomSavedData data, Kingdom kingdom) {
        if (kingdom.orcExpeditionComplete) return "This kingdom has already completed its Orc expedition.";
        if (kingdom.orcExpedition != null) return "The Orc expedition has already been commissioned.";
        kingdom.orcExpedition = UUID.randomUUID();
        data.setDirty();
        return "Orc expedition commissioned. The ruler can launch it from an Orcish Altar, solo or with a party.";
    }

    public static UUID dispatch(ServerPlayer initiator) {
        var data = KingdomSavedData.get(initiator.getLevel().getServer());
        for (Kingdom kingdom : data.kingdoms.values()) {
            if (!kingdom.ruler.equals(initiator.getUUID()) || kingdom.orcExpedition == null
                    || kingdom.orcExpeditionDispatched || kingdom.orcExpeditionComplete) continue;
            kingdom.orcExpeditionDispatched = true;
            data.setDirty();
            return kingdom.orcExpedition;
        }
        return null;
    }

    public static void complete(MinecraftServer server, UUID expedition, Collection<UUID> participants) {
        if (expedition == null) return;
        var data = KingdomSavedData.get(server);
        for (Kingdom kingdom : data.kingdoms.values()) {
            if (!expedition.equals(kingdom.orcExpedition) || !kingdom.orcExpeditionDispatched
                    || kingdom.orcExpeditionComplete || participants.stream().noneMatch(kingdom.citizens::contains)) continue;
            int reward = RpgBalanceConfig.KINGDOM_ORC_EXPEDITION_REWARD.get();
            kingdom.treasury = Math.min(kingdom.treasury, Long.MAX_VALUE - reward) + reward;
            kingdom.orcExpedition = null;
            kingdom.orcExpeditionDispatched = false;
            kingdom.orcExpeditionComplete = true;
            data.setDirty();
            notifyCitizens(server, kingdom, kingdom.name + " completed the Orc expedition and earned " + reward + " treasury coin.");
            return;
        }
    }

    public static void release(MinecraftServer server, UUID expedition) {
        if (expedition == null) return;
        var data = KingdomSavedData.get(server);
        for (Kingdom kingdom : data.kingdoms.values()) {
            if (!expedition.equals(kingdom.orcExpedition) || !kingdom.orcExpeditionDispatched) continue;
            kingdom.orcExpedition = UUID.randomUUID();
            kingdom.orcExpeditionDispatched = false;
            data.setDirty();
            notifyCitizens(server, kingdom, "The Orc expedition is ready to try again.");
            return;
        }
    }

    private static void notifyCitizens(MinecraftServer server, Kingdom kingdom, String message) {
        for (UUID citizen : kingdom.citizens) {
            ServerPlayer player = server.getPlayerList().getPlayer(citizen);
            if (player != null) player.sendSystemMessage(Component.literal(message));
        }
    }

    private KingdomExpedition() {
    }
}
