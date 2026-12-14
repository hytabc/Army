/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.network;

import java.util.UUID;

import com.hytabc.army.ArmyMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class UnitStatusMessage implements IMessage {

    private UUID unitId;
    private boolean allowed;
    private float health;
    private float maxHealth;
    private boolean hasMoveTask;
    private boolean taskActive;
    private int dimension;
    private BlockPos target;
    private String messageKey;

    public UnitStatusMessage() {}

    public UnitStatusMessage(UUID unitId, boolean allowed, float health, float maxHealth,
            boolean hasMoveTask, boolean taskActive, int dimension, BlockPos target, String messageKey) {
        this.unitId = unitId;
        this.allowed = allowed;
        this.health = health;
        this.maxHealth = maxHealth;
        this.hasMoveTask = hasMoveTask;
        this.taskActive = taskActive;
        this.dimension = dimension;
        this.target = target;
        this.messageKey = messageKey;
    }

    public static UnitStatusMessage denied(UUID unitId, String messageKey) {
        return new UnitStatusMessage(unitId, false, 0.0F, 0.0F,
            false, false, 0, BlockPos.ORIGIN, messageKey);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        unitId = PacketUtils.readUuid(buffer);
        allowed = buffer.readBoolean();
        health = buffer.readFloat();
        maxHealth = buffer.readFloat();
        hasMoveTask = buffer.readBoolean();
        taskActive = buffer.readBoolean();
        dimension = buffer.readInt();
        target = new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt());
        messageKey = net.minecraftforge.fml.common.network.ByteBufUtils.readUTF8String(buffer);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        PacketUtils.writeUuid(buffer, unitId);
        buffer.writeBoolean(allowed);
        buffer.writeFloat(health);
        buffer.writeFloat(maxHealth);
        buffer.writeBoolean(hasMoveTask);
        buffer.writeBoolean(taskActive);
        buffer.writeInt(dimension);
        buffer.writeInt(target.getX());
        buffer.writeInt(target.getY());
        buffer.writeInt(target.getZ());
        net.minecraftforge.fml.common.network.ByteBufUtils.writeUTF8String(buffer, messageKey);
    }

    public static final class Handler implements IMessageHandler<UnitStatusMessage, IMessage> {

        @Override
        public IMessage onMessage(UnitStatusMessage message, MessageContext context) {
            ArmyMod.proxy.showUnitStatus(message.unitId, message.allowed, message.health,
                message.maxHealth, message.hasMoveTask, message.taskActive, message.dimension,
                message.target, message.messageKey);
            return null;
        }
    }
}
