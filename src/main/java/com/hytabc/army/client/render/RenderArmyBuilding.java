/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.client.render;

import com.hytabc.army.entity.ArmyBuilding;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderArmyBuilding extends RenderLiving<ArmyBuilding> {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/blocks/stonebrick.png");

    public RenderArmyBuilding(RenderManager renderManager) {
        super(renderManager, new CoreModel(), 0.1F);
    }

    @Override
    protected ResourceLocation getEntityTexture(ArmyBuilding building) {
        return TEXTURE;
    }

    private static final class CoreModel extends ModelBase {

        private final ModelRenderer core;

        private CoreModel() {
            textureWidth = 128;
            textureHeight = 128;
            core = new ModelRenderer(this, 0, 0);
            core.addBox(-12.0F, -12.0F, -12.0F, 24, 24, 24);
            core.setRotationPoint(0.0F, 12.0F, 0.0F);
        }

        @Override
        public void render(net.minecraft.entity.Entity entity, float limbSwing, float limbSwingAmount,
                float ageInTicks, float netHeadYaw, float headPitch, float scale) {
            core.render(scale);
        }
    }
}
