package com.ollie.tierborne.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** A custom-tier sword with the material identity appropriate for combat. */
public final class TierborneSwordItem extends SwordItem {
    private final ModToolMaterial material;

    public TierborneSwordItem(ModToolMaterial material, Properties properties) {
        super(material, 3, -2.4F, properties);
        this.material = material;
    }

    public int innateLootingLevel() {
        return switch (material) {
            case URU -> 1;
            case RUNIC -> 2;
            default -> 0;
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        int lootingLevel = innateLootingLevel();
        if (lootingLevel > 0) {
            tooltip.add(Component.translatable("tooltip.tierborne.innate_looting", lootingLevel)
                    .withStyle(ChatFormatting.BLUE));
        }
    }
}
