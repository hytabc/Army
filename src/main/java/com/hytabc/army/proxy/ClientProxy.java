/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.proxy;

import com.hytabc.army.client.render.RenderArmySoldier;
import com.hytabc.army.client.render.RenderArmyBuilding;
import com.hytabc.army.entity.ArmySoldier;
import com.hytabc.army.entity.ArmyBuilding;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(ArmySoldier.class, RenderArmySoldier::new);
        RenderingRegistry.registerEntityRenderingHandler(ArmyBuilding.class, RenderArmyBuilding::new);
    }
}
