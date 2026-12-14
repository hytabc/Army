/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.item;

import com.hytabc.army.entity.ArmySoldier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CommandSealItem extends Item {

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos,
            EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            BlockPos spawnPos = pos.offset(facing);
            if (!player.canPlayerEdit(spawnPos, facing, stack)) {
                return EnumActionResult.FAIL;
            }

            ArmySoldier soldier = new ArmySoldier(world);
            soldier.setPosition(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
            if (!world.getCollisionBoxes(soldier, soldier.getEntityBoundingBox()).isEmpty()
                    || !world.checkNoEntityCollision(soldier.getEntityBoundingBox())) {
                return EnumActionResult.FAIL;
            }

            if (!world.spawnEntity(soldier)) {
                return EnumActionResult.FAIL;
            }
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return EnumActionResult.SUCCESS;
    }
}
