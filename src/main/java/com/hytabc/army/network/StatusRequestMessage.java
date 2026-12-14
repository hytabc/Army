/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.network;

import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.hytabc.army.data.ArmyWorldData;
import com.hytabc.army.entity.ArmySoldier;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class StatusRequestMessage implements IMessage {

    private UUID unitId;

    public StatusRequestMessage() {}

    public StatusRequestMessage(UUID unitId) {
        this.unitId = unitId;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        unitId = PacketUtils.readUuid(buffer);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        PacketUtils.writeUuid(buffer, unitId);
    }

    public static final class Handler implements IMessageHandler<StatusRequestMessage, IMessage> {

        private static final Logger LOGGER = LogManager.getLogger("ArmyNetwork");

        @Override
        public IMessage onMessage(StatusRequestMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
                Entity entity = ((WorldServer) player.world).getEntityFromUuid(message.unitId);
                ArmyWorldData data = ArmyWorldData.get(player.world);
                if (!(entity instanceof ArmySoldier)
                        || !data.canManageUnit(player.getUniqueID(), message.unitId)) {
                    LOGGER.warn("Rejected unit status request from {} for unit {}",
                        player.getUniqueID(), message.unitId);
                    ArmyNetwork.CHANNEL.sendTo(
                        UnitStatusMessage.denied(message.unitId, "message.army.status.denied"), player);
                    return;
                }

                ArmySoldier soldier = (ArmySoldier) entity;
                ArmyWorldData.TaskSnapshot task = data.getTask(message.unitId);
                BlockPos target = task == null ? BlockPos.ORIGIN : task.target;
                ArmyNetwork.CHANNEL.sendTo(new UnitStatusMessage(message.unitId, true,
                    soldier.getHealth(), soldier.getMaxHealth(), task != null && task.isMove,
                    task != null && task.isActive, task == null ? 0 : task.dimension, target,
                    "message.army.status.received"), player);
            });
            return null;
        }
    }
}
