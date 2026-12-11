package com.ollie.tierborne.playerclass;

import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Display coordinates, independent of skill prerequisites and saved progression. */
public final class SkillTreeLayout {
    private static final Map<String, Position> POSITIONS = load();

    private SkillTreeLayout() {}

    public static Position position(Skill skill) {
        return POSITIONS.getOrDefault(skill.id(),
                new Position(skill.treeColumn() * 90.0D, skill.treeRow() * 70.0D));
    }

    public static boolean contains(String skillId) {
        return POSITIONS.containsKey(skillId);
    }

    private static Map<String, Position> load() {
        try (var stream = SkillTreeLayout.class.getResourceAsStream("/assets/tierborne/skill_tree_layout.json")) {
            if (stream == null) throw new IllegalStateException("Missing skill tree layout");
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                Map<String, Position> positions = new HashMap<>();
                JsonParser.parseReader(reader).getAsJsonObject().entrySet().forEach(entry -> {
                    var coordinates = entry.getValue().getAsJsonArray();
                    positions.put(entry.getKey(), new Position(
                            coordinates.get(0).getAsDouble(), coordinates.get(1).getAsDouble()));
                });
                return Map.copyOf(positions);
            }
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not read skill tree layout", exception);
        }
    }

    public record Position(double x, double y) {}
}
