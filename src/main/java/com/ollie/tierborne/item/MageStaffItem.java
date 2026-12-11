package com.ollie.tierborne.item;

import com.ollie.tierborne.combat.MageCombat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MageStaffItem extends Item implements UpgradeableWeapon {
    private final WeaponUpgradeMaterial material;

    public MageStaffItem(Properties properties) {
        super(properties);
        this.material = null;
    }

    public MageStaffItem(WeaponUpgradeMaterial material, Properties properties) {
        super(properties);
        this.material = material;
    }

    @Override
    public WeaponUpgradeMaterial upgradeMaterial() {
        if (material == null) throw new IllegalStateException("The starter Mage Staff has no upgrade material");
        return material;
    }

    public int progressionTier() {
        return material == null ? 1 : material.progressionTier();
    }

    @Override
    public double speedMultiplier() {
        return material == null ? 1.0D : UpgradeableWeapon.super.speedMultiplier();
    }

    @Override
    public double damageMultiplier() {
        return material == null ? 1.0D : UpgradeableWeapon.super.damageMultiplier();
    }

    @Override
    public int innateLootingLevel() {
        return material == null ? 0 : UpgradeableWeapon.super.innateLootingLevel();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            return MageCombat.castStaffBolt(serverPlayer, stack)
                    ? InteractionResultHolder.success(stack) : InteractionResultHolder.fail(stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
