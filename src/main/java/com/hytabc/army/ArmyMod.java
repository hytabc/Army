/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army;

import com.hytabc.army.entity.ArmySoldier;
import com.hytabc.army.entity.ArmyBuilding;
import com.hytabc.army.item.CommandSealItem;
import com.hytabc.army.item.MainCoreItem;
import com.hytabc.army.network.ArmyNetwork;
import com.hytabc.army.proxy.CommonProxy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.minecraft.item.Item;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityRegistry;

@Mod(modid = ArmyMod.MOD_ID, name = ArmyMod.MOD_NAME, version = ArmyMod.VERSION)
public final class ArmyMod {

    public static final String MOD_ID = "army";
    public static final String MOD_NAME = "Army";
    public static final String VERSION = "@{MOD_VERSION}";
    public static final Item COMMAND_SEAL = new CommandSealItem()
        .setRegistryName(new ResourceLocation(MOD_ID, "command_seal"))
        .setTranslationKey(MOD_ID + ".command_seal")
        .setCreativeTab(CreativeTabs.TOOLS);
    public static final Item MAIN_CORE = new MainCoreItem()
        .setRegistryName(new ResourceLocation(MOD_ID, "main_core"))
        .setTranslationKey(MOD_ID + ".main_core")
        .setCreativeTab(CreativeTabs.TOOLS);

    private static final Logger LOGGER = LogManager.getLogger(MOD_NAME);

    @SidedProxy(clientSide = "com.hytabc.army.proxy.ClientProxy", serverSide = "com.hytabc.army.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ArmyNetwork.registerMessages();
        proxy.preInit();
        LOGGER.info("Army mod initialized");
    }

    @EventBusSubscriber(modid = MOD_ID)
    public static final class RegistryEvents {

        private RegistryEvents() {}

        @SubscribeEvent
        public static void registerItems(RegistryEvent.Register<Item> event) {
            event.getRegistry().register(COMMAND_SEAL);
            event.getRegistry().register(MAIN_CORE);
            LOGGER.info("Registered item {}", COMMAND_SEAL.getRegistryName());
            LOGGER.info("Registered item {}", MAIN_CORE.getRegistryName());
        }

        @SubscribeEvent
        public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
            EntityEntry soldier = EntityEntryBuilder.create()
                .entity(ArmySoldier.class)
                .id(new ResourceLocation(MOD_ID, "soldier"), 1)
                .name("army_soldier")
                .tracker(64, 1, true)
                .build();
            EntityEntry building = EntityEntryBuilder.create()
                .entity(ArmyBuilding.class)
                .id(new ResourceLocation(MOD_ID, "building"), 2)
                .name("army_building")
                .tracker(64, 1, true)
                .build();
            event.getRegistry().register(soldier);
            event.getRegistry().register(building);
            LOGGER.info("Registered entity {}", soldier.getRegistryName());
            LOGGER.info("Registered entity {}", building.getRegistryName());
        }
    }
}
