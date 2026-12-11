package com.ollie.tierborne.dungeon;

import com.google.gson.GsonBuilder;
import com.ollie.tierborne.playerclass.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SkillLayoutExport {
    public static void write() throws Exception {
        List<SkillTreeDefinition> trees = new ArrayList<>(PlayerClassRegistry.all());
        trees.add(GeneralSkillTree.INSTANCE);
        Map<String, Object> data = new LinkedHashMap<>();
        for (SkillTreeDefinition tree : trees) {
            data.put(tree.displayName(), tree.skills().stream().map(skill -> Map.of(
                    "id", skill.id(), "name", skill.displayName(), "x", skill.treeColumn(),
                    "y", skill.treeRow(), "root", skill.automaticallyUnlocked(),
                    "parents", skill.prerequisites())).toList());
        }
        Files.writeString(Path.of("skill-layouts.json"), new GsonBuilder().setPrettyPrinting().create().toJson(data));
    }
}
