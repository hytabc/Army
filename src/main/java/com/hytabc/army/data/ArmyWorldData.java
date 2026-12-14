/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;

public class ArmyWorldData extends WorldSavedData {

    private static final String DATA_NAME = "army_state";
    private static final int SCHEMA = 1;
    private static final Logger LOGGER = LogManager.getLogger("ArmyData");

    private final Map<UUID, Faction> factions = new HashMap<>();
    private final Map<UUID, Unit> units = new HashMap<>();
    private final Map<UUID, Transaction> transactions = new HashMap<>();

    public ArmyWorldData() {
        super(DATA_NAME);
    }

    public ArmyWorldData(String name) {
        super(name);
    }

    public static ArmyWorldData get(World world) {
        if (world.isRemote) {
            return null;
        }

        World overworld = world.getMinecraftServer().getWorld(0);
        MapStorage storage = overworld.getMapStorage();
        ArmyWorldData data = (ArmyWorldData) storage.getOrLoadData(ArmyWorldData.class, DATA_NAME);
        if (data == null) {
            data = new ArmyWorldData();
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    public synchronized UUID getOrCreateFaction(UUID ownerId) {
        for (Faction faction : factions.values()) {
            if (faction.ownerId.equals(ownerId)) {
                return faction.id;
            }
        }

        Faction faction = new Faction(UUID.randomUUID(), ownerId);
        factions.put(faction.id, faction);
        markDirty();
        return faction.id;
    }

    public synchronized UUID getFactionForOwner(UUID ownerId) {
        for (Faction faction : factions.values()) {
            if (faction.ownerId.equals(ownerId)) {
                return faction.id;
            }
        }
        return null;
    }

    public synchronized boolean addMember(UUID factionId, UUID actorId, UUID memberId) {
        Faction faction = factions.get(factionId);
        if (faction == null || !faction.ownerId.equals(actorId)) {
            return false;
        }
        boolean changed = faction.members.add(memberId);
        if (changed) {
            markDirty();
        }
        return true;
    }

    public synchronized boolean canManageFaction(UUID factionId, UUID playerId) {
        Faction faction = factions.get(factionId);
        return faction != null
            && (faction.ownerId.equals(playerId) || faction.members.contains(playerId));
    }

    public synchronized void claimUnit(UUID unitId, UUID factionId) {
        if (!factions.containsKey(factionId)) {
            throw new IllegalArgumentException("Unknown faction");
        }
        units.put(unitId, new Unit(factionId));
        markDirty();
    }

    public synchronized UUID getUnitFaction(UUID unitId) {
        Unit unit = units.get(unitId);
        return unit == null ? null : unit.factionId;
    }

    public synchronized boolean canManageUnit(UUID playerId, UUID unitId) {
        Unit unit = units.get(unitId);
        return unit != null && canManageFaction(unit.factionId, playerId);
    }

    public synchronized boolean assignMoveTask(UUID playerId, UUID unitId, int dimension,
            BlockPos target) {
        Unit unit = units.get(unitId);
        if (unit == null || !canManageFaction(unit.factionId, playerId)) {
            return false;
        }
        unit.task = new Task(UUID.randomUUID(), TaskType.MOVE, dimension, target, TaskState.ACTIVE);
        markDirty();
        return true;
    }

    public synchronized TaskSnapshot getTask(UUID unitId) {
        Unit unit = units.get(unitId);
        return unit == null || unit.task == null ? null : new TaskSnapshot(unit.task);
    }

    public synchronized void completeTask(UUID unitId) {
        Unit unit = units.get(unitId);
        if (unit != null && unit.task != null && unit.task.state == TaskState.ACTIVE) {
            unit.task.state = TaskState.COMPLETED;
            markDirty();
        }
    }

    public synchronized boolean addResource(UUID factionId, String resource, int amount) {
        Faction faction = factions.get(factionId);
        if (faction == null || !isResourceNameValid(resource) || amount <= 0
                || (long) faction.resources.getOrDefault(resource, 0)
                    + getOutstandingAmount(factionId, resource) + amount > Integer.MAX_VALUE) {
            return false;
        }
        faction.resources.put(resource, faction.resources.getOrDefault(resource, 0) + amount);
        markDirty();
        return true;
    }

    public synchronized UUID reserveResource(UUID playerId, UUID factionId, String resource,
            int amount) {
        Faction faction = factions.get(factionId);
        if (faction == null || !canManageFaction(factionId, playerId)
                || !isResourceNameValid(resource) || amount <= 0
                || faction.resources.getOrDefault(resource, 0) < amount) {
            return null;
        }

        faction.resources.put(resource, faction.resources.get(resource) - amount);
        UUID transactionId = UUID.randomUUID();
        transactions.put(transactionId, new Transaction(factionId, resource, amount));
        markDirty();
        return transactionId;
    }

    public synchronized boolean beginTransaction(UUID playerId, UUID transactionId) {
        Transaction transaction = transactions.get(transactionId);
        if (transaction == null || !canManageFaction(transaction.factionId, playerId)
                || transaction.state != TransactionState.RESERVED) {
            return false;
        }
        transaction.state = TransactionState.EXECUTING;
        markDirty();
        return true;
    }

    public synchronized boolean commitTransaction(UUID playerId, UUID transactionId) {
        Transaction transaction = transactions.get(transactionId);
        if (transaction == null || !canManageFaction(transaction.factionId, playerId)
                || transaction.state != TransactionState.EXECUTING) {
            return false;
        }
        transaction.state = TransactionState.COMMITTED;
        markDirty();
        return true;
    }

    public synchronized boolean releaseTransaction(UUID playerId, UUID transactionId) {
        Transaction transaction = transactions.get(transactionId);
        if (transaction == null || !canManageFaction(transaction.factionId, playerId)
                || transaction.state != TransactionState.RESERVED) {
            return false;
        }
        Faction faction = factions.get(transaction.factionId);
        long restoredAmount = (long) faction.resources.getOrDefault(transaction.resource, 0)
            + transaction.amount;
        if (restoredAmount > Integer.MAX_VALUE) {
            return false;
        }
        faction.resources.put(transaction.resource, (int) restoredAmount);
        transaction.state = TransactionState.RELEASED;
        markDirty();
        return true;
    }

    public synchronized int getResource(UUID factionId, String resource) {
        Faction faction = factions.get(factionId);
        return faction == null ? 0 : faction.resources.getOrDefault(resource, 0);
    }

    public synchronized String getTransactionState(UUID playerId, UUID transactionId) {
        Transaction transaction = transactions.get(transactionId);
        if (transaction == null || !canManageFaction(transaction.factionId, playerId)) {
            return null;
        }
        return transaction.state.name();
    }

    private int getOutstandingAmount(UUID factionId, String resource) {
        long amount = 0L;
        for (Transaction transaction : transactions.values()) {
            if (transaction.factionId.equals(factionId) && transaction.resource.equals(resource)
                    && (transaction.state == TransactionState.RESERVED
                        || transaction.state == TransactionState.EXECUTING
                        || transaction.state == TransactionState.RECOVERY_REQUIRED)) {
                amount += transaction.amount;
            }
        }
        return amount > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) amount;
    }

    @Override
    public synchronized void readFromNBT(NBTTagCompound compound) {
        factions.clear();
        units.clear();
        transactions.clear();

        int schema = compound.getInteger("ArmySchema");
        if (schema > SCHEMA) {
            throw new IllegalStateException("Army save schema " + schema + " is newer than " + SCHEMA);
        }
        if (schema == 0) {
            compound.setInteger("ArmySchema", SCHEMA);
            markDirty();
            LOGGER.info("Initialized Army world data schema {}", SCHEMA);
            return;
        }
        if (schema != SCHEMA) {
            return;
        }

        readFactions(compound.getTagList("Factions", Constants.NBT.TAG_COMPOUND));
        readUnits(compound.getTagList("Units", Constants.NBT.TAG_COMPOUND));
        readTransactions(compound.getTagList("Transactions", Constants.NBT.TAG_COMPOUND));
    }

    @Override
    public synchronized NBTTagCompound writeToNBT(NBTTagCompound compound) {
        compound.setInteger("ArmySchema", SCHEMA);
        compound.setTag("Factions", writeFactions());
        compound.setTag("Units", writeUnits());
        compound.setTag("Transactions", writeTransactions());
        return compound;
    }

    private void readFactions(NBTTagList list) {
        for (int index = 0; index < list.tagCount(); index++) {
            NBTTagCompound tag = list.getCompoundTagAt(index);
            UUID id = tag.getUniqueId("Id");
            Faction faction = new Faction(id, tag.getUniqueId("Owner"));
            NBTTagList members = tag.getTagList("Members", Constants.NBT.TAG_STRING);
            for (int memberIndex = 0; memberIndex < members.tagCount(); memberIndex++) {
                faction.members.add(UUID.fromString(members.getStringTagAt(memberIndex)));
            }
            NBTTagList resources = tag.getTagList("Resources", Constants.NBT.TAG_COMPOUND);
            for (int resourceIndex = 0; resourceIndex < resources.tagCount(); resourceIndex++) {
                NBTTagCompound resource = resources.getCompoundTagAt(resourceIndex);
                faction.resources.put(resource.getString("Name"), resource.getInteger("Amount"));
            }
            factions.put(id, faction);
        }
    }

    private void readUnits(NBTTagList list) {
        for (int index = 0; index < list.tagCount(); index++) {
            NBTTagCompound tag = list.getCompoundTagAt(index);
            Unit unit = new Unit(tag.getUniqueId("Faction"));
            if (tag.hasKey("Task", Constants.NBT.TAG_COMPOUND)) {
                NBTTagCompound taskTag = tag.getCompoundTag("Task");
                unit.task = new Task(
                    taskTag.hasUniqueId("Id") ? taskTag.getUniqueId("Id") : UUID.randomUUID(),
                    enumValue(TaskType.class, taskTag.getString("Type"), TaskType.IDLE),
                    taskTag.getInteger("Dimension"),
                    new BlockPos(taskTag.getInteger("X"), taskTag.getInteger("Y"),
                        taskTag.getInteger("Z")),
                    enumValue(TaskState.class, taskTag.getString("State"), TaskState.ACTIVE));
            }
            units.put(tag.getUniqueId("Id"), unit);
        }
    }

    private void readTransactions(NBTTagList list) {
        for (int index = 0; index < list.tagCount(); index++) {
            NBTTagCompound tag = list.getCompoundTagAt(index);
            Transaction transaction = new Transaction(tag.getUniqueId("Faction"),
                tag.getString("Resource"), tag.getInteger("Amount"));
            transaction.state = enumValue(TransactionState.class, tag.getString("State"),
                TransactionState.RECOVERY_REQUIRED);
            transactions.put(tag.getUniqueId("Id"), transaction);
        }
    }

    private NBTTagList writeFactions() {
        NBTTagList list = new NBTTagList();
        for (Faction faction : factions.values()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setUniqueId("Id", faction.id);
            tag.setUniqueId("Owner", faction.ownerId);
            NBTTagList members = new NBTTagList();
            for (UUID member : faction.members) {
                members.appendTag(new net.minecraft.nbt.NBTTagString(member.toString()));
            }
            tag.setTag("Members", members);
            NBTTagList resources = new NBTTagList();
            for (Map.Entry<String, Integer> entry : faction.resources.entrySet()) {
                NBTTagCompound resource = new NBTTagCompound();
                resource.setString("Name", entry.getKey());
                resource.setInteger("Amount", entry.getValue());
                resources.appendTag(resource);
            }
            tag.setTag("Resources", resources);
            list.appendTag(tag);
        }
        return list;
    }

    private NBTTagList writeUnits() {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<UUID, Unit> entry : units.entrySet()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setUniqueId("Id", entry.getKey());
            tag.setUniqueId("Faction", entry.getValue().factionId);
            if (entry.getValue().task != null) {
                Task task = entry.getValue().task;
                NBTTagCompound taskTag = new NBTTagCompound();
                taskTag.setUniqueId("Id", task.id);
                taskTag.setString("Type", task.type.name());
                taskTag.setInteger("Dimension", task.dimension);
                taskTag.setInteger("X", task.target.getX());
                taskTag.setInteger("Y", task.target.getY());
                taskTag.setInteger("Z", task.target.getZ());
                taskTag.setString("State", task.state.name());
                tag.setTag("Task", taskTag);
            }
            list.appendTag(tag);
        }
        return list;
    }

    private NBTTagList writeTransactions() {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<UUID, Transaction> entry : transactions.entrySet()) {
            Transaction transaction = entry.getValue();
            NBTTagCompound tag = new NBTTagCompound();
            tag.setUniqueId("Id", entry.getKey());
            tag.setUniqueId("Faction", transaction.factionId);
            tag.setString("Resource", transaction.resource);
            tag.setInteger("Amount", transaction.amount);
            tag.setString("State", transaction.state.name());
            list.appendTag(tag);
        }
        return list;
    }

    private boolean isResourceNameValid(String resource) {
        return resource != null && !resource.isEmpty() && resource.length() <= 64;
    }

    private static <T extends Enum<T>> T enumValue(Class<T> type, String value, T fallback) {
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }

    private static final class Faction {
        private final UUID id;
        private final UUID ownerId;
        private final Set<UUID> members = new HashSet<>();
        private final Map<String, Integer> resources = new HashMap<>();

        private Faction(UUID id, UUID ownerId) {
            this.id = id;
            this.ownerId = ownerId;
        }
    }

    private static final class Unit {
        private final UUID factionId;
        private Task task;

        private Unit(UUID factionId) {
            this.factionId = factionId;
        }
    }

    private static final class Transaction {
        private final UUID factionId;
        private final String resource;
        private final int amount;
        private TransactionState state = TransactionState.RESERVED;

        private Transaction(UUID factionId, String resource, int amount) {
            this.factionId = factionId;
            this.resource = resource;
            this.amount = amount;
        }
    }

    private enum TaskType { IDLE, MOVE }
    private enum TaskState { ACTIVE, COMPLETED }
    private enum TransactionState { RESERVED, EXECUTING, COMMITTED, RELEASED, RECOVERY_REQUIRED }

    private static final class Task {
        private final UUID id;
        private final TaskType type;
        private final int dimension;
        private final BlockPos target;
        private TaskState state;

        private Task(UUID id, TaskType type, int dimension, BlockPos target, TaskState state) {
            this.id = id;
            this.type = type;
            this.dimension = dimension;
            this.target = target;
            this.state = state;
        }
    }

    public static final class TaskSnapshot {
        public final UUID id;
        public final boolean isMove;
        public final int dimension;
        public final BlockPos target;
        public final boolean isActive;

        private TaskSnapshot(Task task) {
            id = task.id;
            isMove = task.type == TaskType.MOVE;
            dimension = task.dimension;
            target = task.target;
            isActive = task.state == TaskState.ACTIVE;
        }
    }
}
