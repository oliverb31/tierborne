package com.ollie.tierborne.item;

import java.util.Locale;

public enum WeaponUpgradeMaterial {
    COPPER(2, Path.NONE, 512),
    IRON(3, Path.NONE, 768),
    SILVER(4, Path.SPEED, 1152),
    URU(4, Path.LOOTING, 1152),
    STEEL(4, Path.DAMAGE, 1152),
    TUNGSTEN(4, Path.DURABILITY, 1728),
    MITHRIL(5, Path.SPEED, 1728),
    RUNIC(5, Path.LOOTING, 1728),
    ORICHALCUM(5, Path.DAMAGE, 1728),
    ADAMANTITE(5, Path.DURABILITY, 2560);

    public enum Path { NONE, SPEED, LOOTING, DAMAGE, DURABILITY }

    private final int progressionTier;
    private final Path path;
    private final int durability;

    WeaponUpgradeMaterial(int progressionTier, Path path, int durability) {
        this.progressionTier = progressionTier;
        this.path = path;
        this.durability = durability;
    }

    public String materialName() { return name().toLowerCase(Locale.ROOT); }
    public int progressionTier() { return progressionTier; }
    public int durability() { return durability; }
    public double speedMultiplier() { return path == Path.SPEED ? progressionTier == 5 ? 1.30D : 1.15D : 1.0D; }
    public double damageMultiplier() { return path == Path.DAMAGE ? progressionTier == 5 ? 1.30D : 1.15D : 1.0D; }
    public int lootingLevel() { return path == Path.LOOTING ? progressionTier == 5 ? 2 : 1 : 0; }
}
