package com.ollie.tierborne.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class KingdomPlotToolItem extends Item {
    public KingdomPlotToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        var tag = stack.getTag();
        if (tag == null || !tag.hasUUID("Surveyor") || !tag.getUUID("Surveyor").equals(entity.getUUID())
                || !tag.getString("Dimension").equals(level.dimension().location().toString())
                || tag.getLong("Expires") <= serverLevel.getServer().overworld().getGameTime()) {
            stack.setCount(0);
        }
    }

    @Override
    public boolean onDroppedByPlayer(ItemStack stack, Player player) {
        return false;
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (!entity.level.isClientSide) entity.discard();
        return true;
    }
}
