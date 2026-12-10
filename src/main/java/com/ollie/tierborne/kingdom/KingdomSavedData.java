package com.ollie.tierborne.kingdom;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class KingdomSavedData extends SavedData {
    private static final String NAME = "tierborne_kingdoms";
    final Map<UUID, Kingdom> kingdoms = new HashMap<>();
    final Map<UUID, Settlement> settlements = new HashMap<>();
    private final Map<UUID, VillagerTask> villagerTasks = new HashMap<>();

    static KingdomSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(KingdomSavedData::load, KingdomSavedData::new, NAME);
    }

    private static KingdomSavedData load(CompoundTag tag) {
        KingdomSavedData data = new KingdomSavedData();
        for (Tag entry : tag.getList("VillagerTasks", Tag.TAG_COMPOUND)) {
            CompoundTag saved = (CompoundTag) entry;
            data.villagerTasks.put(saved.getUUID("Villager"),
                    new VillagerTask(saved.getString("Type"), saved.getUUID("Target")));
        }
        for (Tag entry : tag.getList("Kingdoms", Tag.TAG_COMPOUND)) {
            CompoundTag saved = (CompoundTag) entry;
            Kingdom kingdom = new Kingdom(saved.getUUID("Id"), saved.getString("Name"),
                    saved.getUUID("Ruler"), saved.getUUID("Capital"));
            readIds(saved, "Citizens", kingdom.citizens);
            readIds(saved, "Invitations", kingdom.invitations);
            CompoundTag ministers = saved.getCompound("Ministers");
            kingdom.treasury = Math.max(0L, saved.getLong("Treasury"));
            kingdom.orcExpeditionComplete = saved.getBoolean("OrcExpeditionComplete");
            if (saved.hasUUID("OrcExpedition")) kingdom.orcExpedition = saved.getUUID("OrcExpedition");
            kingdom.orcExpeditionDispatched = saved.getBoolean("OrcExpeditionDispatched");
            for (KingdomOffice office : KingdomOffice.values()) {
                if (ministers.hasUUID(office.id())) kingdom.ministers.put(office, ministers.getUUID(office.id()));
            }
            if (!kingdom.ministers.containsKey(KingdomOffice.CONSTRUCTION_AND_HOUSING)) {
                String legacy = saved.hasUUID("ConstructionMinister") ? "ConstructionMinister" : "Steward";
                if (saved.hasUUID(legacy)) kingdom.ministers.put(KingdomOffice.CONSTRUCTION_AND_HOUSING, saved.getUUID(legacy));
            }
            data.kingdoms.put(kingdom.id, kingdom);
        }
        for (Tag entry : tag.getList("Settlements", Tag.TAG_COMPOUND)) {
            CompoundTag saved = (CompoundTag) entry;
            Settlement settlement = new Settlement(saved.getUUID("Id"), saved.getUUID("Kingdom"),
                    saved.getString("Name"), saved.getString("Dimension"), saved.getString("Village"),
                    Territory.load(saved.getCompound("Territory")), NbtUtils.readBlockPos(saved.getCompound("Hall")));
            settlement.hallActive = !saved.contains("HallActive") || saved.getBoolean("HallActive");
            settlement.townHallLevel = Math.max(1, saved.getInt("TownHallLevel"));
            settlement.firstExpansionUsed = saved.getBoolean("FirstExpansionUsed");
            readIds(saved, "Residents", settlement.residents);
            if (saved.contains("Project", Tag.TAG_COMPOUND)) {
                CompoundTag legacy = saved.getCompound("Project");
                Project project = Project.load(legacy);
                settlement.projects.put(project.id, project);
                Set<UUID> builders = new HashSet<>();
                readIds(legacy, "Builders", builders);
                for (UUID villager : builders) {
                    if (settlement.residents.contains(villager)) {
                        data.villagerTasks.putIfAbsent(villager, VillagerTask.construction(project.id));
                    }
                }
            }
            for (Tag entryProject : saved.getList("Projects", Tag.TAG_COMPOUND)) {
                Project project = Project.load((CompoundTag) entryProject);
                settlement.projects.put(project.id, project);
            }
            for (Tag building : saved.getList("Buildings", Tag.TAG_COMPOUND)) {
                settlement.buildings.add(Project.load((CompoundTag) building));
            }
            data.settlements.put(settlement.id, settlement);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("Version", 4);
        ListTag tasks = new ListTag();
        villagerTasks.forEach((villager, task) -> {
            CompoundTag saved = new CompoundTag();
            saved.putUUID("Villager", villager);
            saved.putString("Type", task.type);
            saved.putUUID("Target", task.target);
            tasks.add(saved);
        });
        tag.put("VillagerTasks", tasks);
        ListTag savedKingdoms = new ListTag();
        for (Kingdom kingdom : kingdoms.values()) {
            CompoundTag saved = new CompoundTag();
            saved.putUUID("Id", kingdom.id);
            saved.putString("Name", kingdom.name);
            saved.putUUID("Ruler", kingdom.ruler);
            saved.putUUID("Capital", kingdom.capital);
            saved.putLong("Treasury", kingdom.treasury);
            saved.putBoolean("OrcExpeditionComplete", kingdom.orcExpeditionComplete);
            if (kingdom.orcExpedition != null) saved.putUUID("OrcExpedition", kingdom.orcExpedition);
            saved.putBoolean("OrcExpeditionDispatched", kingdom.orcExpeditionDispatched);
            CompoundTag ministers = new CompoundTag();
            kingdom.ministers.forEach((office, minister) -> ministers.putUUID(office.id(), minister));
            saved.put("Ministers", ministers);
            saved.put("Citizens", writeIds(kingdom.citizens));
            saved.put("Invitations", writeIds(kingdom.invitations));
            savedKingdoms.add(saved);
        }
        tag.put("Kingdoms", savedKingdoms);
        ListTag savedSettlements = new ListTag();
        for (Settlement settlement : settlements.values()) {
            CompoundTag saved = new CompoundTag();
            saved.putUUID("Id", settlement.id);
            saved.putUUID("Kingdom", settlement.kingdom);
            saved.putString("Name", settlement.name);
            saved.putString("Dimension", settlement.dimension);
            saved.putString("Village", settlement.village);
            saved.put("Territory", settlement.territory.save());
            saved.put("Hall", NbtUtils.writeBlockPos(settlement.hall));
            saved.putBoolean("HallActive", settlement.hallActive);
            saved.putInt("TownHallLevel", settlement.townHallLevel);
            saved.putBoolean("FirstExpansionUsed", settlement.firstExpansionUsed);
            saved.put("Residents", writeIds(settlement.residents));
            ListTag projects = new ListTag();
            for (Project project : settlement.projects.values()) projects.add(project.save());
            saved.put("Projects", projects);
            ListTag buildings = new ListTag();
            for (Project building : settlement.buildings) buildings.add(building.save());
            saved.put("Buildings", buildings);
            savedSettlements.add(saved);
        }
        tag.put("Settlements", savedSettlements);
        return tag;
    }

    private static ListTag writeIds(Set<UUID> ids) {
        ListTag list = new ListTag();
        for (UUID id : ids) list.add(NbtUtils.createUUID(id));
        return list;
    }

    private static void readIds(CompoundTag source, String key, Set<UUID> ids) {
        for (Tag id : source.getList(key, Tag.TAG_INT_ARRAY)) ids.add(NbtUtils.loadUUID(id));
    }

    VillagerTask task(UUID villager) {
        return villagerTasks.get(villager);
    }

    boolean isResident(UUID villager) {
        return settlements.values().stream().anyMatch(settlement -> settlement.residents.contains(villager));
    }

    boolean isOnDuty(UUID villager) {
        VillagerTask task = villagerTasks.get(villager);
        if (task == null) return false;
        return switch (task.type) {
            case VillagerTask.CONSTRUCTION -> settlements.values().stream().anyMatch(settlement -> {
                Project project = settlement.projects.get(task.target);
                return project != null && project.started && project.funded;
            });
            default -> false;
        };
    }

    boolean assignTask(UUID villager, VillagerTask task) {
        if (villagerTasks.putIfAbsent(villager, task) != null) return false;
        setDirty();
        return true;
    }

    boolean removeTask(UUID villager, VillagerTask task) {
        if (!villagerTasks.remove(villager, task)) return false;
        setDirty();
        return true;
    }

    void removeTask(UUID villager) {
        if (villagerTasks.remove(villager) != null) setDirty();
    }

    List<UUID> builders(Project project) {
        VillagerTask task = VillagerTask.construction(project.id);
        return villagerTasks.entrySet().stream().filter(entry -> entry.getValue().equals(task))
                .map(Map.Entry::getKey).sorted().toList();
    }

    void releaseBuilders(Project project) {
        if (villagerTasks.values().removeIf(VillagerTask.construction(project.id)::equals)) setDirty();
    }

    record VillagerTask(String type, UUID target) {
        static final String CONSTRUCTION = "tierborne:construction";

        static VillagerTask construction(UUID project) {
            return new VillagerTask(CONSTRUCTION, project);
        }
    }

    static final class Kingdom {
        final UUID id;
        final String name;
        final UUID ruler;
        final UUID capital;
        final Set<UUID> citizens = new HashSet<>();
        final Set<UUID> invitations = new HashSet<>();
        final Map<KingdomOffice, UUID> ministers = new EnumMap<>(KingdomOffice.class);
        long treasury;
        UUID orcExpedition;
        boolean orcExpeditionDispatched;
        boolean orcExpeditionComplete;

        Kingdom(UUID id, String name, UUID ruler, UUID capital) {
            this.id = id;
            this.name = name;
            this.ruler = ruler;
            this.capital = capital;
        }

        boolean canCommission(UUID player) {
            return ruler.equals(player)
                    || (player.equals(ministers.get(KingdomOffice.CONSTRUCTION_AND_HOUSING)) && citizens.contains(player));
        }
    }

    static final class Settlement {
        final UUID id;
        final UUID kingdom;
        final String name;
        final String dimension;
        final String village;
        Territory territory;
        final Set<UUID> residents = new HashSet<>();
        final List<Project> buildings = new ArrayList<>();
        final Map<UUID, Project> projects = new LinkedHashMap<>();
        BlockPos hall;
        boolean hallActive = true;
        int townHallLevel = 1;
        boolean firstExpansionUsed;

        Settlement(UUID id, UUID kingdom, String name, String dimension, String village, Territory territory, BlockPos hall) {
            this.id = id;
            this.kingdom = kingdom;
            this.name = name;
            this.dimension = dimension;
            this.village = village;
            this.territory = territory;
            this.hall = hall;
        }
    }

    record Territory(int minX, int minZ, int width, int depth) {
        Territory(int minX, int minZ, int side) {
            this(minX, minZ, side, side);
        }
        static Territory enclosing(int minX, int minZ, int maxX, int maxZ) {
            int width = maxX - minX + 1;
            int depth = maxZ - minZ + 1;
            int side = Math.max(width, depth);
            return new Territory(minX - (side - width) / 2, minZ - (side - depth) / 2, side);
        }

        int maxX() {
            return minX + width - 1;
        }

        int maxZ() {
            return minZ + depth - 1;
        }

        boolean contains(BlockPos position) {
            return position.getX() >= minX && position.getX() <= maxX()
                    && position.getZ() >= minZ && position.getZ() <= maxZ();
        }

        boolean overlaps(Territory other) {
            return minX <= other.maxX() && maxX() >= other.minX
                    && minZ <= other.maxZ() && maxZ() >= other.minZ;
        }

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("X", minX);
            tag.putInt("Z", minZ);
            tag.putInt("Width", width);
            tag.putInt("Depth", depth);
            return tag;
        }

        static Territory load(CompoundTag tag) {
            int width = tag.contains("Width") ? tag.getInt("Width") : tag.getInt("Side");
            int depth = tag.contains("Depth") ? tag.getInt("Depth") : tag.getInt("Side");
            return new Territory(tag.getInt("X"), tag.getInt("Z"), width, depth);
        }
    }

    static final class Project {
        final UUID id;
        final String blueprint;
        final int version;
        final BlockPos origin;
        final int rotation;
        final Map<String, Integer> fund = new HashMap<>();
        int placed;
        boolean funded;
        boolean started;
        boolean crewArrived;

        Project(UUID id, String blueprint, int version, BlockPos origin, int rotation) {
            this.id = id;
            this.blueprint = blueprint;
            this.version = version;
            this.origin = origin;
            this.rotation = rotation;
        }

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Id", id);
            tag.putString("Blueprint", blueprint);
            tag.putInt("Version", version);
            tag.put("Origin", NbtUtils.writeBlockPos(origin));
            tag.putInt("Rotation", rotation);
            tag.putInt("Placed", placed);
            tag.putBoolean("Funded", funded);
            tag.putBoolean("Started", started);
            tag.putBoolean("CrewArrived", crewArrived);
            CompoundTag material = new CompoundTag();
            fund.forEach(material::putInt);
            tag.put("Fund", material);
            return tag;
        }

        static Project load(CompoundTag tag) {
            Project project = new Project(tag.getUUID("Id"), tag.getString("Blueprint"), tag.getInt("Version"),
                    NbtUtils.readBlockPos(tag.getCompound("Origin")), tag.getInt("Rotation"));
            project.placed = tag.getInt("Placed");
            project.funded = tag.getBoolean("Funded");
            project.started = tag.getBoolean("Started");
            project.crewArrived = tag.getBoolean("CrewArrived");
            CompoundTag material = tag.getCompound("Fund");
            for (String item : material.getAllKeys()) project.fund.put(item, material.getInt(item));
            return project;
        }
    }
}
