/*
 * Copyright (c) 2026 hytabc
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.hytabc.army.item;

import java.util.UUID;

import com.hytabc.army.ArmyMod;
import com.hytabc.army.data.ArmyWorldData;
import com.hytabc.army.entity.ArmySoldier;
import com.hytabc.army.network.ArmyNetwork;
import net.minecraft.entity.EntityLivingBase;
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
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player,
            EntityLivingBase target, EnumHand hand) {
        if (!(target instanceof ArmySoldier)) {
            return false;
        }
        if (player.world.isRemote) {
            ArmyMod.proxy.selectUnit(target.getUniqueID());
            ArmyNetwork.requestUnitStatus(target.getUniqueID());
        }
        return true;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos,
            EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSneaking()) {
            if (world.isRemote) {
                UUID selectedUnit = ArmyMod.proxy.getSelectedUnit();
                if (selectedUnit == null) {
                    return EnumActionResult.FAIL;
                }
                ArmyNetwork.issueMoveOrder(selectedUnit, player.dimension, pos.offset(facing));
                ArmyMod.proxy.clearSelectedUnit();
            }
            return EnumActionResult.SUCCESS;
        }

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
            ArmyWorldData armyData = ArmyWorldData.get(world);
            UUID factionId = armyData.getOrCreateFaction(player.getUniqueID());
            armyData.claimUnit(soldier.getUniqueID(), factionId);
            soldier.setArmyOwnership(player.getUniqueID(), factionId);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return EnumActionResult.SUCCESS;
    }
}
