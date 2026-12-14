/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.network;

import java.util.UUID;

import com.hytabc.army.ArmyMod;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class OrderResultMessage implements IMessage {

    private UUID unitId;
    private String messageKey;

    public OrderResultMessage() {}

    public OrderResultMessage(UUID unitId, String messageKey) {
        this.unitId = unitId;
        this.messageKey = messageKey;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        unitId = PacketUtils.readUuid(buffer);
        messageKey = ByteBufUtils.readUTF8String(buffer);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        PacketUtils.writeUuid(buffer, unitId);
        ByteBufUtils.writeUTF8String(buffer, messageKey);
    }

    public static final class Handler implements IMessageHandler<OrderResultMessage, IMessage> {

        @Override
        public IMessage onMessage(OrderResultMessage message, MessageContext context) {
            ArmyMod.proxy.showOrderResult(message.unitId, message.messageKey);
            return null;
        }
    }
}
