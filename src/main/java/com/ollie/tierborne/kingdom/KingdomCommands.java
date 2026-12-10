package com.ollie.tierborne.kingdom;

import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.data.PlayerProgressSavedData;
import com.ollie.tierborne.network.ModNetwork;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Tierborne.MOD_ID)
public final class KingdomCommands {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tierborne")
                .then(Commands.literal("ruler").requires(source -> source.hasPermission(2))
                        .then(Commands.literal("grant")
                                .executes(context -> grant(context.getSource(), context.getSource().getPlayerOrException()))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> grant(context.getSource(), EntityArgument.getPlayer(context, "player")))))));
    }

    private static int grant(CommandSourceStack source, ServerPlayer target) {
        var data = PlayerProgressSavedData.get(source.getServer());
        if (!data.get(target.getUUID()).grantRuler()) {
            source.sendFailure(Component.literal(target.getScoreboardName() + " already has Ruler."));
            return 0;
        }
        data.changed();
        ModNetwork.sync(target);
        source.sendSuccess(Component.literal("Granted Ruler to " + target.getScoreboardName() + "."), true);
        if (source.getEntity() != target) target.sendSystemMessage(Component.literal("You unlocked Ruler and can now found a kingdom."));
        return 1;
    }

    private KingdomCommands() {
    }
}
