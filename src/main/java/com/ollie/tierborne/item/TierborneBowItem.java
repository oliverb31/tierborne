package com.ollie.tierborne.item;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;

public final class TierborneBowItem extends BowItem implements UpgradeableWeapon {
    private final WeaponUpgradeMaterial material;

    public TierborneBowItem(WeaponUpgradeMaterial material, Properties properties) {
        super(properties);
        this.material = material;
    }

    @Override
    public WeaponUpgradeMaterial upgradeMaterial() {
        return material;
    }

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow) {
        arrow.setBaseDamage(arrow.getBaseDamage() * damageMultiplier());
        return arrow;
    }
}
