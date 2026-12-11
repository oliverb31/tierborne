package com.ollie.tierborne.item;

import net.minecraft.world.item.SwordItem;

/** A custom-tier sword with the material identity appropriate for combat. */
public final class TierborneSwordItem extends SwordItem {
    private final ModToolMaterial material;

    public TierborneSwordItem(ModToolMaterial material, Properties properties) {
        super(material, 3, -2.4F, properties);
        this.material = material;
    }

    public int innateLootingLevel() {
        return material.innateLootingLevel();
    }
}
