/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.entity;

import java.util.UUID;

import com.hytabc.army.data.ArmyWorldData;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

public class ArmySoldier extends EntityCreature {

    private static final int ARMY_SCHEMA = 1;
    private String armyState = "IDLE";
    private UUID ownerId;
    private UUID factionId;
    private UUID issuedMoveTaskId;

    public ArmySoldier(net.minecraft.world.World world) {
        super(world);
        setSize(0.45F, 0.9F);
        setHealth(getMaxHealth());
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    public void setArmyOwnership(UUID ownerId, UUID factionId) {
        this.ownerId = ownerId;
        this.factionId = factionId;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote || factionId == null || isDead) {
            return;
        }

        ArmyWorldData.TaskSnapshot task = ArmyWorldData.get(world).getTask(getUniqueID());
        if (task == null || !task.isActive || !task.isMove || task.dimension != dimension) {
            return;
        }

        if (getDistanceSq(task.target) <= 2.25D) {
            ArmyWorldData.get(world).completeTask(getUniqueID());
            issuedMoveTaskId = null;
            return;
        }

        if (!task.id.equals(issuedMoveTaskId)) {
            issuedMoveTaskId = task.id;
            getNavigator().tryMoveToXYZ(task.target.getX() + 0.5D,
                task.target.getY(), task.target.getZ() + 0.5D, 1.0D);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("ArmySchema", ARMY_SCHEMA);
        compound.setString("ArmyState", armyState);
        if (ownerId != null) {
            compound.setUniqueId("ArmyOwner", ownerId);
        }
        if (factionId != null) {
            compound.setUniqueId("ArmyFaction", factionId);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        int schema = compound.getInteger("ArmySchema");
        armyState = schema == ARMY_SCHEMA && compound.hasKey("ArmyState")
            ? compound.getString("ArmyState")
            : "IDLE";
        ownerId = schema == ARMY_SCHEMA && compound.hasUniqueId("ArmyOwner")
            ? compound.getUniqueId("ArmyOwner")
            : null;
        factionId = schema == ARMY_SCHEMA && compound.hasUniqueId("ArmyFaction")
            ? compound.getUniqueId("ArmyFaction")
            : null;
    }
}
