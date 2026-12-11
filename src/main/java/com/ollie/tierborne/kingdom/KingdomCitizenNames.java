package com.ollie.tierborne.kingdom;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.Villager;

import java.util.SplittableRandom;
import java.util.UUID;

final class KingdomCitizenNames {
    private static final String[] GIVEN_NAMES = {
            "Alder", "Anwen", "Ari", "Bram", "Briar", "Carys", "Cian", "Cora",
            "Dara", "Edda", "Elin", "Ellis", "Emery", "Esme", "Finn", "Flora",
            "Galen", "Greta", "Hollis", "Ida", "Ivo", "Jory", "Kit", "Lark",
            "Leif", "Lina", "Maren", "Mira", "Nell", "Nico", "Orin", "Perrin",
            "Quinn", "Reed", "Ren", "Rhea", "Robin", "Rowan", "Sage", "Sylvie",
            "Tamsin", "Taran", "Tobin", "Vale", "Wren", "Yara"
    };
    private static final String[] FAMILY_NAMES = {
            "Ashford", "Bramble", "Brook", "Clay", "Dale", "Elm", "Fenn", "Field",
            "Flint", "Fox", "Glen", "Harrow", "Hawthorn", "Heath", "Hill", "Holt",
            "Knoll", "Lake", "Linden", "Marsh", "Mead", "Moss", "Oakley", "Pike",
            "Rook", "Rowe", "Shaw", "Slate", "Stone", "Thorn", "Underwood", "Vale",
            "Ward", "West", "Whitlock", "Willow"
    };

    static String generatedName(UUID villagerId) {
        long seed = villagerId.getMostSignificantBits() ^ Long.rotateLeft(villagerId.getLeastSignificantBits(), 17);
        var random = new SplittableRandom(seed);
        return GIVEN_NAMES[random.nextInt(GIVEN_NAMES.length)] + " " + FAMILY_NAMES[random.nextInt(FAMILY_NAMES.length)];
    }

    static Component name(Villager villager) {
        if (!villager.hasCustomName()) villager.setCustomName(Component.literal(generatedName(villager.getUUID())));
        return villager.getName();
    }

    private KingdomCitizenNames() {
    }
}
