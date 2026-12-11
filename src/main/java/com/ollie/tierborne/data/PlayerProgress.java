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
import com.ollie.tierborne.playerclass.SwordsmanPlayerClass;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;

public final class PlayerProgress {
    public static final String ORC_DUNGEON_CLEAR = "dungeon:orc_lush";
    private String playerClassId = "";
    public static final int STARTING_SKILL_POINTS = 3;
    private int skillPoints = STARTING_SKILL_POINTS;
    private int level = 1;
    private long progressionExperience;
    private final Set<String> unlockedSkills = new HashSet<>();
    private String selectedAlternateAttack = "";
    private String selectedAlternateAttackSecond = "";
    private int movementSpeedLimitPercent = 100;
    private boolean moddedMovementSpeedEnabled = true;
    private boolean receivedStartingArmor;
    private final Set<String> discoveredBiomes = new HashSet<>();
    private final Set<String> firstClearRewards = new HashSet<>();
    private boolean rulerGranted;
    private final Set<String> firstTierCraftRewards = new HashSet<>();

    public String playerClassId() { return playerClassId; }
    public int skillPoints() { return skillPoints; }
    public int level() { return level; }
    public long progressionExperience() { return progressionExperience; }
    public long experienceToNextLevel() { return experienceRequired(level); }
    public String selectedAlternateAttack() { return selectedAlternateAttack; }
    public String selectedAlternateAttackSecond() { return selectedAlternateAttackSecond; }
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
        while (level < Integer.MAX_VALUE && progressionExperience >= experienceRequired(level)) {
            progressionExperience -= experienceRequired(level);
            level++;
            grantSkillPoints(level % 5 == 0 ? 2 : 1);
            levelsGained++;
        }
        return levelsGained;
    }

    public void grantLevel() {
        if (level == Integer.MAX_VALUE) return;
        level++;
        grantSkillPoints(level % 5 == 0 ? 2 : 1);
    }

    public boolean discoverBiome(String biomeId) {
        return discoveredBiomes.add(biomeId);
    }

    public boolean claimFirstClearReward(String activityId) {
        return firstClearRewards.add(activityId);
    }

    public boolean canFoundKingdom() {
        return rulerGranted || firstClearRewards.contains(ORC_DUNGEON_CLEAR);
    }

    public boolean grantRuler() {
        if (canFoundKingdom()) return false;
        rulerGranted = true;
        return true;
    }

    public boolean claimFirstTierCraftReward(String category, int tier) {
        return firstTierCraftRewards.add(category + ":" + tier);
    }

    public void grantSkillPoints(int amount) {
        skillPoints = (int) Math.min(Integer.MAX_VALUE, (long) skillPoints + Math.max(0, amount));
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
        if (growthPercent == 0.0D) return linearRequirement;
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
        if (canFoundKingdom()) effectiveSkills.add(GeneralSkillTree.RULER);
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
        if (GeneralSkillTree.RULER.equals(id)) return false;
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
        if (added && attack != null) {
            if (selectedAlternateAttack.isEmpty()) selectedAlternateAttack = attack.id();
            else if (hasSkill(GeneralSkillTree.EXTRA_ALTERNATE_SLOT)
                    && selectedAlternateAttackSecond.isEmpty()) selectedAlternateAttackSecond = attack.id();
        }
        if (added && GeneralSkillTree.EXTRA_ALTERNATE_SLOT.equals(id)
                && selectedAlternateAttackSecond.isEmpty()) {
            selectedAlternateAttackSecond = AlternateAttackDefinition.ALL.stream()
                    .filter(candidate -> hasSkill(candidate.skillId()))
                    .map(AlternateAttackDefinition::id)
                    .filter(candidate -> !candidate.equals(selectedAlternateAttack))
                    .findFirst().orElse("");
        }
        return added;
    }

    public boolean selectAlternateAttack(String id) {
        return selectAlternateAttack(0, id);
    }

    public boolean selectAlternateAttack(int slot, String id) {
        AlternateAttackDefinition attack = AlternateAttackDefinition.find(id);
        if (attack == null || !hasSkill(attack.skillId())) return false;
        if (slot == 0 && !id.equals(selectedAlternateAttackSecond)) selectedAlternateAttack = id;
        else if (slot == 1 && hasSkill(GeneralSkillTree.EXTRA_ALTERNATE_SLOT)) {
            if (id.equals(selectedAlternateAttack)) return false;
            selectedAlternateAttackSecond = id;
        } else return false;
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
        grantSkillPoints(refunded);
        unlockedSkills.clear();
        playerClassId = "";
        selectedAlternateAttack = "";
        selectedAlternateAttackSecond = "";
        movementSpeedLimitPercent = 100;
        moddedMovementSpeedEnabled = true;
        return refunded;
    }

    public void fullReset() {
        playerClassId = "";
        skillPoints = STARTING_SKILL_POINTS;
        level = 1;
        progressionExperience = 0;
        unlockedSkills.clear();
        selectedAlternateAttack = "";
        selectedAlternateAttackSecond = "";
        movementSpeedLimitPercent = 100;
        moddedMovementSpeedEnabled = true;
        receivedStartingArmor = false;
        discoveredBiomes.clear();
        firstClearRewards.clear();
        rulerGranted = false;
        firstTierCraftRewards.clear();
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("PlayerClass", playerClassId);
        tag.putInt("SkillPoints", skillPoints);
        tag.putInt("Level", level);
        tag.putLong("ProgressionExperience", progressionExperience);
        tag.putString("SelectedAlternateAttack", selectedAlternateAttack);
        tag.putString("SelectedAlternateAttackSecond", selectedAlternateAttackSecond);
        tag.putInt("MovementSpeedLimitPercent", movementSpeedLimitPercent);
        tag.putBoolean("ModdedMovementSpeedEnabled", moddedMovementSpeedEnabled);
        tag.putBoolean("ReceivedStartingArmor", receivedStartingArmor);
        tag.putBoolean("RulerGranted", rulerGranted);
        ListTag skills = new ListTag();
        unlockedSkills.forEach(id -> skills.add(StringTag.valueOf(id)));
        tag.put("UnlockedSkills", skills);
        ListTag biomes = new ListTag();
        discoveredBiomes.forEach(biome -> biomes.add(StringTag.valueOf(biome)));
        tag.put("DiscoveredBiomes", biomes);
        ListTag clears = new ListTag();
        firstClearRewards.forEach(clear -> clears.add(StringTag.valueOf(clear)));
        tag.put("FirstClearRewards", clears);
        ListTag tierCrafts = new ListTag();
        firstTierCraftRewards.forEach(reward -> tierCrafts.add(StringTag.valueOf(reward)));
        tag.put("FirstTierCraftRewards", tierCrafts);
        return tag;
    }

    public static PlayerProgress load(CompoundTag tag) {
        PlayerProgress progress = new PlayerProgress();
        progress.playerClassId = tag.getString("PlayerClass");
        progress.skillPoints = tag.contains("SkillPoints") ? Math.max(0, tag.getInt("SkillPoints")) : STARTING_SKILL_POINTS;
        progress.level = tag.contains("Level") ? Math.max(1, tag.getInt("Level")) : 1;
        progress.progressionExperience = tag.contains("ProgressionExperience")
                ? Math.max(0L, tag.getLong("ProgressionExperience")) : 0L;
        progress.selectedAlternateAttack = tag.getString("SelectedAlternateAttack");
        progress.selectedAlternateAttackSecond = tag.getString("SelectedAlternateAttackSecond");
        progress.receivedStartingArmor = tag.getBoolean("ReceivedStartingArmor");
        progress.rulerGranted = tag.getBoolean("RulerGranted");
        if(tag.contains("MovementSpeedLimitPercent"))progress.movementSpeedLimitPercent=Math.max(10,Math.min(100,tag.getInt("MovementSpeedLimitPercent")));
        if(tag.contains("ModdedMovementSpeedEnabled"))progress.moddedMovementSpeedEnabled=tag.getBoolean("ModdedMovementSpeedEnabled");
        ListTag skills = tag.getList("UnlockedSkills", Tag.TAG_STRING);
        for (int i = 0; i < skills.size(); i++) progress.unlockedSkills.add(skills.getString(i));
        if (progress.unlockedSkills.remove(SwordsmanPlayerClass.SWORD_DAMAGE_1)) {
            progress.grantSkillPoints(1);
        }
        if (progress.playerClassId.equals("tank")) {
            progress.playerClassId = ShieldbearerPlayerClass.ID;
            progress.unlockedSkills.add(ShieldbearerPlayerClass.TANK);
        }
        ListTag biomes = tag.getList("DiscoveredBiomes", Tag.TAG_STRING);
        for (int i = 0; i < biomes.size(); i++) progress.discoveredBiomes.add(biomes.getString(i));
        ListTag clears = tag.getList("FirstClearRewards", Tag.TAG_STRING);
        for (int i = 0; i < clears.size(); i++) progress.firstClearRewards.add(clears.getString(i));
        ListTag tierCrafts = tag.getList("FirstTierCraftRewards", Tag.TAG_STRING);
        for (int i = 0; i < tierCrafts.size(); i++) progress.firstTierCraftRewards.add(tierCrafts.getString(i));
        return progress;
    }
}
