/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.entity;

import java.util.UUID;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ArmyBuilding extends EntityCreature {

    private static final int ARMY_SCHEMA = 1;
    private static final String TYPE_CORE = "CORE";

    private String buildingType = TYPE_CORE;
    private UUID ownerId;
    private UUID factionId;

    public ArmyBuilding(World world) {
        super(world);
        setSize(1.5F, 1.5F);
        setHealth(getMaxHealth());
    }

    @Override
    protected void initEntityAI() {}

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(600.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.0D);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public void travel(float strafe, float vertical, float forward) {
        motionX = 0.0D;
        motionY = 0.0D;
        motionZ = 0.0D;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setFactionId(UUID factionId) {
        this.factionId = factionId;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("ArmySchema", ARMY_SCHEMA);
        compound.setString("ArmyBuildingType", buildingType);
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
        buildingType = schema == ARMY_SCHEMA && compound.hasKey("ArmyBuildingType")
            ? compound.getString("ArmyBuildingType")
            : TYPE_CORE;
        ownerId = schema == ARMY_SCHEMA && compound.hasUniqueId("ArmyOwner")
            ? compound.getUniqueId("ArmyOwner")
            : null;
        factionId = schema == ARMY_SCHEMA && compound.hasUniqueId("ArmyFaction")
            ? compound.getUniqueId("ArmyFaction")
            : null;
    }
}
