/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.proxy;

import java.util.UUID;

import com.hytabc.army.client.render.RenderArmySoldier;
import com.hytabc.army.client.render.RenderArmyBuilding;
import com.hytabc.army.entity.ArmySoldier;
import com.hytabc.army.entity.ArmyBuilding;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public class ClientProxy extends CommonProxy {

    private UUID selectedUnit;

    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(ArmySoldier.class, RenderArmySoldier::new);
        RenderingRegistry.registerEntityRenderingHandler(ArmyBuilding.class, RenderArmyBuilding::new);
    }

    @Override
    public void showOrderResult(UUID unitId, String messageKey) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            if (Minecraft.getMinecraft().player != null) {
                Minecraft.getMinecraft().player.sendMessage(new TextComponentTranslation(messageKey));
            }
        });
    }

    @Override
    public void selectUnit(UUID unitId) {
        selectedUnit = unitId;
        Minecraft.getMinecraft().addScheduledTask(() -> {
            if (Minecraft.getMinecraft().player != null) {
                Minecraft.getMinecraft().player.sendMessage(new TextComponentTranslation(
                    "message.army.unit_selected", unitId.toString()));
            }
        });
    }

    @Override
    public UUID getSelectedUnit() {
        return selectedUnit;
    }

    @Override
    public void clearSelectedUnit() {
        selectedUnit = null;
    }

    @Override
    public void showUnitStatus(UUID unitId, boolean allowed, float health, float maxHealth,
            boolean hasMoveTask, boolean taskActive, int dimension, BlockPos target, String messageKey) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            if (Minecraft.getMinecraft().player == null) {
                return;
            }
            Minecraft.getMinecraft().player.sendMessage(new TextComponentTranslation(messageKey));
            if (allowed) {
                Minecraft.getMinecraft().player.sendMessage(new TextComponentTranslation(
                    "message.army.status.details", unitId.toString(), health, maxHealth,
                    hasMoveTask && taskActive ? "MOVE" : "IDLE", dimension, target));
            }
        });
    }
}
