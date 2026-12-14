/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.network;

import java.util.UUID;

import com.hytabc.army.ArmyMod;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;

public final class ArmyNetwork {

    public static final net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper CHANNEL =
        NetworkRegistry.INSTANCE.newSimpleChannel(ArmyMod.MOD_ID);

    private ArmyNetwork() {}

    public static void registerMessages() {
        CHANNEL.registerMessage(StatusRequestMessage.Handler.class, StatusRequestMessage.class, 0, Side.SERVER);
        CHANNEL.registerMessage(UnitStatusMessage.Handler.class, UnitStatusMessage.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(MoveOrderMessage.Handler.class, MoveOrderMessage.class, 2, Side.SERVER);
        CHANNEL.registerMessage(OrderResultMessage.Handler.class, OrderResultMessage.class, 3, Side.CLIENT);
    }

    public static void requestUnitStatus(UUID unitId) {
        CHANNEL.sendToServer(new StatusRequestMessage(unitId));
    }

    public static void issueMoveOrder(UUID unitId, int dimension, BlockPos target) {
        CHANNEL.sendToServer(new MoveOrderMessage(unitId, dimension, target));
    }
}
