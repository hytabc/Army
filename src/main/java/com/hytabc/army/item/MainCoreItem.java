/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.item;

import com.hytabc.army.entity.ArmyBuilding;
import com.hytabc.army.data.ArmyWorldData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MainCoreItem extends Item {

    public MainCoreItem() {
        setMaxStackSize(1);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos,
            EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        BlockPos placementPos = pos.offset(facing);
        if (!player.canPlayerEdit(placementPos, facing, stack)) {
            return EnumActionResult.FAIL;
        }

        if (world.isRemote) {
            return EnumActionResult.SUCCESS;
        }

        ArmyBuilding building = new ArmyBuilding(world);
        building.setPosition(placementPos.getX() + 0.5D, placementPos.getY(),
            placementPos.getZ() + 0.5D);
        if (!world.getCollisionBoxes(building, building.getEntityBoundingBox()).isEmpty()
                || !world.checkNoEntityCollision(building.getEntityBoundingBox())) {
            return EnumActionResult.FAIL;
        }
        if (!world.spawnEntity(building)) {
            return EnumActionResult.FAIL;
        }

        building.setOwnerId(player.getUniqueID());
        building.setFactionId(ArmyWorldData.get(world).getOrCreateFaction(player.getUniqueID()));

        if (!player.isCreative()) {
            stack.shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }
}
