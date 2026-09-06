package com.ollie.tierborne.data;

import com.ollie.tierborne.config.RpgBalanceConfig;
import com.ollie.tierborne.playerclass.PlayerClass;
import com.ollie.tierborne.playerclass.PlayerClassRegistry;
import com.ollie.tierborne.playerclass.GeneralSkillTree;
import com.ollie.tierborne.playerclass.Skill;
import com.ollie.tierborne.playerclass.SkillBonusType;
import com.ollie.tierborne.playerclass.SkillEffect;
import com.ollie.tierborne.playerclass.SkillTreeDefinition;
import com.ollie.tierborne.playerclass.AlternateAttackDefinition;
import com.ollie.tierborne.playerclass.ShieldbearerPlayerClass;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;

public final class PlayerProgress {
    private String playerClassId = "";
    public static final int STARTING_SKILL_POINTS = 3;
    private int skillPoints = STARTING_SKILL_POINTS;
    private int level = 1;
    private long progressionExperience;
    private final Set<String> unlockedSkills = new HashSet<>();
    private String selectedAlternateAttack = "";
    private int movementSpeedLimitPercent = 100;
    private boolean moddedMovementSpeedEnabled = true;
    private boolean receivedStartingArmor;
    private final Set<String> discoveredBiomes = new HashSet<>();

    public String playerClassId() { return playerClassId; }
    public int skillPoints() { return skillPoints; }
    public int level() { return level; }
    public long progressionExperience() { return progressionExperience; }
    public long experienceToNextLevel() { return experienceRequired(level); }
    public String selectedAlternateAttack() { return selectedAlternateAttack; }
    public int movementSpeedLimitPercent() { return movementSpeedLimitPercent; }
    public boolean moddedMovementSpeedEnabled() { return moddedMovementSpeedEnabled; }
    public boolean receivedStartingArmor() { return receivedStartingArmor; }
    public void markReceivedStartingArmor() { receivedStartingArmor = true; }
    public boolean setMovementSpeedLimitPercent(int value) { int clamped=Math.max(10,Math.min(100,value));if(clamped==movementSpeedLimitPercent)return false;movementSpeedLimitPercent=clamped;return true; }
    public boolean toggleModdedMovementSpeed() { moddedMovementSpeedEnabled = !moddedMovementSpeedEnabled; return moddedMovementSpeedEnabled; }

    public int addProgressionExperience(int amount) {
        if (amount <= 0) return 0;
        progressionExperience = progressionExperience > Long.MAX_VALUE - amount
                ? Long.MAX_VALUE : progressionExperience + amount;
        int levelsGained = 0;
        while (progressionExperience >= experienceRequired(level)) {
            progressionExperience -= experienceRequired(level);
            level++;
            skillPoints += level % 5 == 0 ? 2 : 1;
            levelsGained++;
        }
        return levelsGained;
    }

    public boolean discoverBiome(String biomeId) {
        return discoveredBiomes.add(biomeId);
    }

    public void grantSkillPoints(int amount) {
        skillPoints += Math.max(0, amount);
    }

    public long resetCurrentLevelExperience() {
        long lost = progressionExperience;
        progressionExperience = 0;
        return lost;
    }

    public static long experienceRequired(int currentLevel) {
        int safeLevel = Math.max(1, currentLevel);
        int linearLevels = RpgBalanceConfig.SPEC.isLoaded()
                ? RpgBalanceConfig.LINEAR_EXPERIENCE_LEVELS.get() : 10;
        long experiencePerLevel = RpgBalanceConfig.SPEC.isLoaded()
                ? RpgBalanceConfig.LINEAR_EXPERIENCE_PER_LEVEL.get() : 100L;
        long linearRequirement = Math.multiplyExact(experiencePerLevel, Math.min(safeLevel, linearLevels));
        if (safeLevel <= linearLevels) return linearRequirement;

        double growthPercent = RpgBalanceConfig.SPEC.isLoaded()
                ? RpgBalanceConfig.EXPERIENCE_GROWTH_PERCENT.get() : 15.0D;
        int growthSteps = safeLevel - linearLevels;
        double approximateRequirement = linearRequirement
                * Math.pow(1.0D + growthPercent / 100.0D, growthSteps);
        if (!Double.isFinite(approximateRequirement) || approximateRequirement >= Long.MAX_VALUE) {
            return Long.MAX_VALUE;
        }
        BigDecimal growthMultiplier = BigDecimal.ONE.add(
                BigDecimal.valueOf(growthPercent).movePointLeft(2));
        return BigDecimal.valueOf(linearRequirement).multiply(growthMultiplier.pow(growthSteps))
                .setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    public Set<String> unlockedSkills() {
        Set<String> effectiveSkills = new HashSet<>(unlockedSkills);
        PlayerClass playerClass = PlayerClassRegistry.get(playerClassId);
        if (playerClass != null) effectiveSkills.addAll(playerClass.automaticSkillIds());
        effectiveSkills.addAll(GeneralSkillTree.INSTANCE.automaticSkillIds());
        return Set.copyOf(effectiveSkills);
    }

    public boolean hasSkill(String id) {
        return unlockedSkills().contains(id);
    }

    public int totalBonus(SkillBonusType type) {
        PlayerClass playerClass = PlayerClassRegistry.get(playerClassId);
        int classBonus = playerClass == null ? 0 : playerClass.totalBonus(type, unlockedSkills());
        return classBonus + GeneralSkillTree.INSTANCE.totalBonus(type, unlockedSkills());
    }

    public boolean hasEffect(SkillEffect effect) {
        return GeneralSkillTree.INSTANCE.skills().stream()
                .anyMatch(skill -> skill.effect() == effect && hasSkill(skill.id()));
    }

    public boolean choosePlayerClass(String id) {
        if (!playerClassId.isEmpty() || PlayerClassRegistry.get(id) == null) return false;
        playerClassId = id;
        return true;
    }

    public boolean unlock(String id) {
        PlayerClass playerClass = PlayerClassRegistry.get(playerClassId);
        SkillTreeDefinition tree = playerClass != null && playerClass.findSkill(id) != null
                ? playerClass : GeneralSkillTree.INSTANCE.findSkill(id) != null ? GeneralSkillTree.INSTANCE : null;
        if (tree == null || hasSkill(id)) return false;
        Skill skill = tree.findSkill(id);
        if (skill == null || skill.automaticallyUnlocked() || skillPoints < skill.cost()
                || !skill.prerequisitesMet(unlockedSkills()) || skill.conflictsWith(unlockedSkills())) return false;
        skillPoints -= skill.cost();
        boolean added = unlockedSkills.add(id);
        AlternateAttackDefinition attack = AlternateAttackDefinition.forSkill(id);
        if (added && attack != null && selectedAlternateAttack.isEmpty()) selectedAlternateAttack = attack.id();
        return added;
    }

    public boolean selectAlternateAttack(String id) {
        AlternateAttackDefinition attack = AlternateAttackDefinition.find(id);
        if (attack == null || !hasSkill(attack.skillId())) return false;
        selectedAlternateAttack = id;
        return true;
    }

    public int resetProgression() {
        int refunded = 0;
        for (String skillId : unlockedSkills) {
            Skill skill = null;
            for (PlayerClass playerClass : PlayerClassRegistry.all()) {
                if (playerClass.findSkill(skillId) != null) { skill = playerClass.findSkill(skillId); break; }
            }
            if (skill == null) skill = GeneralSkillTree.INSTANCE.findSkill(skillId);
            if (skill != null) refunded += skill.cost();
        }
        skillPoints += refunded;
        unlockedSkills.clear();
        playerClassId = "";
        selectedAlternateAttack = "";
        movementSpeedLimitPercent = 100;
        moddedMovementSpeedEnabled = true;
        return refunded;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("PlayerClass", playerClassId);
        tag.putInt("SkillPoints", skillPoints);
        tag.putInt("Level", level);
        tag.putLong("ProgressionExperience", progressionExperience);
        tag.putString("SelectedAlternateAttack", selectedAlternateAttack);
        tag.putInt("MovementSpeedLimitPercent", movementSpeedLimitPercent);
        tag.putBoolean("ModdedMovementSpeedEnabled", moddedMovementSpeedEnabled);
        tag.putBoolean("ReceivedStartingArmor", receivedStartingArmor);
        ListTag skills = new ListTag();
        unlockedSkills.forEach(id -> skills.add(StringTag.valueOf(id)));
        tag.put("UnlockedSkills", skills);
        ListTag biomes = new ListTag();
        discoveredBiomes.forEach(biome -> biomes.add(StringTag.valueOf(biome)));
        tag.put("DiscoveredBiomes", biomes);
        return tag;
    }

    public static PlayerProgress load(CompoundTag tag) {
        PlayerProgress progress = new PlayerProgress();
        progress.playerClassId = tag.getString("PlayerClass");
        progress.skillPoints = tag.contains("SkillPoints") ? tag.getInt("SkillPoints") : STARTING_SKILL_POINTS;
        progress.level = tag.contains("Level") ? Math.max(1, tag.getInt("Level")) : 1;
        progress.progressionExperience = tag.contains("ProgressionExperience")
                ? Math.max(0L, tag.getLong("ProgressionExperience")) : 0L;
        progress.selectedAlternateAttack = tag.getString("SelectedAlternateAttack");
        progress.receivedStartingArmor = tag.getBoolean("ReceivedStartingArmor");
        if(tag.contains("MovementSpeedLimitPercent"))progress.movementSpeedLimitPercent=Math.max(10,Math.min(100,tag.getInt("MovementSpeedLimitPercent")));
        if(tag.contains("ModdedMovementSpeedEnabled"))progress.moddedMovementSpeedEnabled=tag.getBoolean("ModdedMovementSpeedEnabled");
        ListTag skills = tag.getList("UnlockedSkills", Tag.TAG_STRING);
        for (int i = 0; i < skills.size(); i++) progress.unlockedSkills.add(skills.getString(i));
        if (progress.playerClassId.equals("tank")) {
            progress.playerClassId = ShieldbearerPlayerClass.ID;
            progress.unlockedSkills.add(ShieldbearerPlayerClass.TANK);
        }
        ListTag biomes = tag.getList("DiscoveredBiomes", Tag.TAG_STRING);
        for (int i = 0; i < biomes.size(); i++) progress.discoveredBiomes.add(biomes.getString(i));
        return progress;
    }
}
