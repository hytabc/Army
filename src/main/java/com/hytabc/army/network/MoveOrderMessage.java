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

public class MoveOrderMessage implements IMessage {

    private UUID unitId;
    private int dimension;
    private BlockPos target;

    public MoveOrderMessage() {}

    public MoveOrderMessage(UUID unitId, int dimension, BlockPos target) {
        this.unitId = unitId;
        this.dimension = dimension;
        this.target = target;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        unitId = PacketUtils.readUuid(buffer);
        dimension = buffer.readInt();
        target = new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt());
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        PacketUtils.writeUuid(buffer, unitId);
        buffer.writeInt(dimension);
        buffer.writeInt(target.getX());
        buffer.writeInt(target.getY());
        buffer.writeInt(target.getZ());
    }

    public static final class Handler implements IMessageHandler<MoveOrderMessage, IMessage> {

        private static final Logger LOGGER = LogManager.getLogger("ArmyNetwork");

        @Override
        public IMessage onMessage(MoveOrderMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
                String result = applyOrder(player, message);
                ArmyNetwork.CHANNEL.sendTo(new OrderResultMessage(message.unitId, result), player);
            });
            return null;
        }

        private String applyOrder(EntityPlayerMP player, MoveOrderMessage message) {
            if (message.dimension != player.dimension || message.target.getY() < 0
                    || message.target.getY() >= 256 || !player.world.getWorldBorder().contains(message.target)) {
                return "message.army.order.invalid_target";
            }

            Entity entity = ((WorldServer) player.world).getEntityFromUuid(message.unitId);
            if (!(entity instanceof ArmySoldier)) {
                return "message.army.order.unit_missing";
            }
            if (entity.getDistanceSq(message.target) > 128.0D * 128.0D) {
                return "message.army.order.target_too_far";
            }

            ArmyWorldData data = ArmyWorldData.get(player.world);
            if (!data.assignMoveTask(player.getUniqueID(), message.unitId, message.dimension, message.target)) {
                LOGGER.warn("Rejected move order from {} for unit {} due to missing faction permission",
                    player.getUniqueID(), message.unitId);
                return "message.army.order.denied";
            }
            return "message.army.order.accepted";
        }
    }
}
