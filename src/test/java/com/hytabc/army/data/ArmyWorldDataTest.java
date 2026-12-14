/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.Test;

public class ArmyWorldDataTest {

    @Test
    public void concurrentReservationsCannotSpendOneResourceTwice() throws InterruptedException {
        ArmyWorldData data = new ArmyWorldData();
        UUID owner = UUID.randomUUID();
        UUID faction = data.getOrCreateFaction(owner);
        assertTrue(data.addResource(faction, "iron", 1));

        int contenders = 12;
        CountDownLatch ready = new CountDownLatch(contenders);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successfulReservations = new AtomicInteger();
        Thread[] threads = new Thread[contenders];

        for (int index = 0; index < contenders; index++) {
            threads[index] = new Thread(() -> {
                ready.countDown();
                try {
                    start.await();
                    if (data.reserveResource(owner, faction, "iron", 1) != null) {
                        successfulReservations.incrementAndGet();
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            });
            threads[index].start();
        }

        ready.await();
        start.countDown();
        for (Thread thread : threads) {
            thread.join();
        }

        assertEquals(1, successfulReservations.get());
        assertEquals(0, data.getResource(faction, "iron"));
    }

    @Test
    public void transactionTransitionsAreSingleUseAndReleaseRestoresReservation() {
        ArmyWorldData data = new ArmyWorldData();
        UUID owner = UUID.randomUUID();
        UUID faction = data.getOrCreateFaction(owner);
        assertTrue(data.addResource(faction, "wood", 5));

        UUID released = data.reserveResource(owner, faction, "wood", 3);
        assertNotNull(released);
        assertTrue(data.releaseTransaction(owner, released));
        assertFalse(data.releaseTransaction(owner, released));
        assertEquals(5, data.getResource(faction, "wood"));

        UUID committed = data.reserveResource(owner, faction, "wood", 2);
        assertNotNull(committed);
        assertTrue(data.beginTransaction(owner, committed));
        assertFalse(data.releaseTransaction(owner, committed));
        assertTrue(data.commitTransaction(owner, committed));
        assertFalse(data.commitTransaction(owner, committed));
        assertEquals("COMMITTED", data.getTransactionState(owner, committed));
        assertEquals(3, data.getResource(faction, "wood"));
    }

    @Test
    public void factionTaskAndPendingTransactionSurviveNbtRoundTrip() {
        ArmyWorldData original = new ArmyWorldData();
        UUID owner = UUID.randomUUID();
        UUID member = UUID.randomUUID();
        UUID faction = original.getOrCreateFaction(owner);
        UUID unit = UUID.randomUUID();
        original.claimUnit(unit, faction);
        assertTrue(original.addMember(faction, owner, member));
        assertTrue(original.assignMoveTask(member, unit, 0, new BlockPos(12, 70, -4)));
        assertTrue(original.addResource(faction, "stone", 4));
        UUID transaction = original.reserveResource(owner, faction, "stone", 2);
        assertNotNull(transaction);
        assertTrue(original.beginTransaction(owner, transaction));

        ArmyWorldData restored = new ArmyWorldData();
        restored.readFromNBT(original.writeToNBT(new NBTTagCompound()));

        assertTrue(restored.canManageUnit(member, unit));
        assertTrue(restored.canManageFaction(faction, member));
        assertEquals("EXECUTING", restored.getTransactionState(owner, transaction));
        assertEquals(2, restored.getResource(faction, "stone"));
        ArmyWorldData.TaskSnapshot task = restored.getTask(unit);
        assertNotNull(task);
        assertTrue(task.isMove);
        assertTrue(task.isActive);
        assertEquals(new BlockPos(12, 70, -4), task.target);
    }

    @Test
    public void schemaZeroIsInitializedWithoutInventingFactionState() {
        ArmyWorldData data = new ArmyWorldData();
        data.readFromNBT(new NBTTagCompound());

        NBTTagCompound saved = data.writeToNBT(new NBTTagCompound());
        assertEquals(1, saved.getInteger("ArmySchema"));
        assertNull(data.getFactionForOwner(UUID.randomUUID()));
    }

    @Test
    public void unrelatedPlayerCannotManageFactionUnitOrResources() {
        ArmyWorldData data = new ArmyWorldData();
        UUID owner = UUID.randomUUID();
        UUID stranger = UUID.randomUUID();
        UUID faction = data.getOrCreateFaction(owner);
        UUID unit = UUID.randomUUID();
        data.claimUnit(unit, faction);
        assertTrue(data.addResource(faction, "iron", 2));

        assertFalse(data.canManageFaction(faction, stranger));
        assertFalse(data.canManageUnit(stranger, unit));
        assertFalse(data.assignMoveTask(stranger, unit, 0, new BlockPos(1, 64, 1)));
        assertNull(data.reserveResource(stranger, faction, "iron", 1));
        assertEquals(2, data.getResource(faction, "iron"));
    }
}
