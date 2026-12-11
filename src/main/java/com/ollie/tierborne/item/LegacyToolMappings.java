package com.ollie.tierborne.item;

import com.ollie.tierborne.Tierborne;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

/** Preserve previously saved chainmail tools as their vanilla iron equivalents. */
@Mod.EventBusSubscriber(modid = Tierborne.MOD_ID)
public final class LegacyToolMappings {
    private LegacyToolMappings() {
    }

    @SubscribeEvent
    public static void remapTools(MissingMappingsEvent event) {
        for (MissingMappingsEvent.Mapping<Item> mapping : event.getMappings(ForgeRegistries.Keys.ITEMS, Tierborne.MOD_ID)) {
            Item replacement = switch (mapping.getKey().getPath()) {
                case "chainmail_sword" -> Items.IRON_SWORD;
                case "chainmail_pickaxe" -> Items.IRON_PICKAXE;
                case "chainmail_axe" -> Items.IRON_AXE;
                case "chainmail_shovel" -> Items.IRON_SHOVEL;
                case "chainmail_hoe" -> Items.IRON_HOE;
                default -> null;
            };
            if (replacement != null) {
                mapping.remap(replacement);
            }
        }
    }
}
