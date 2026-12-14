/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.proxy;

import java.util.UUID;

import net.minecraft.util.math.BlockPos;

public class CommonProxy {

    public void preInit() {}

    public void selectUnit(UUID unitId) {}

    public UUID getSelectedUnit() {
        return null;
    }

    public void clearSelectedUnit() {}

    public void showOrderResult(UUID unitId, String messageKey) {}

    public void showUnitStatus(UUID unitId, boolean allowed, float health, float maxHealth,
            boolean hasMoveTask, boolean taskActive, int dimension, BlockPos target, String messageKey) {}
}
