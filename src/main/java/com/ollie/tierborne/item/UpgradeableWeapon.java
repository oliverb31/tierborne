package com.ollie.tierborne.item;

public interface UpgradeableWeapon {
    WeaponUpgradeMaterial upgradeMaterial();

    default int progressionTier() { return upgradeMaterial().progressionTier(); }
    default double speedMultiplier() { return upgradeMaterial().speedMultiplier(); }
    default double damageMultiplier() { return upgradeMaterial().damageMultiplier(); }
    default int innateLootingLevel() { return upgradeMaterial().lootingLevel(); }
}
