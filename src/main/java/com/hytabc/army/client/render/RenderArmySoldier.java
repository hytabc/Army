/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.client.render;

import com.hytabc.army.entity.ArmySoldier;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderArmySoldier extends RenderLiving<ArmySoldier> {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/steve.png");

    public RenderArmySoldier(RenderManager renderManager) {
        super(renderManager, new ModelBiped(), 0.25F);
    }

    @Override
    protected ResourceLocation getEntityTexture(ArmySoldier soldier) {
        return TEXTURE;
    }
}
