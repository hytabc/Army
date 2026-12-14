/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.Item;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.ResourceLocation;

@Mod(modid = ArmyMod.MOD_ID, name = ArmyMod.MOD_NAME, version = ArmyMod.VERSION)
public final class ArmyMod {

    public static final String MOD_ID = "army";
    public static final String MOD_NAME = "Army";
    public static final String VERSION = "@{MOD_VERSION}";
    public static final Item COMMAND_SEAL = new Item()
        .setRegistryName(new ResourceLocation(MOD_ID, "command_seal"))
        .setTranslationKey(MOD_ID + ".command_seal")
        .setCreativeTab(CreativeTabs.TOOLS);

    private static final Logger LOGGER = LogManager.getLogger(MOD_NAME);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOGGER.info("Army mod initialized");
    }

    @EventBusSubscriber(modid = MOD_ID)
    public static final class RegistryEvents {

        private RegistryEvents() {}

        @SubscribeEvent
        public static void registerItems(RegistryEvent.Register<Item> event) {
            event.getRegistry().register(COMMAND_SEAL);
            LOGGER.info("Registered item {}", COMMAND_SEAL.getRegistryName());
        }
    }
}
