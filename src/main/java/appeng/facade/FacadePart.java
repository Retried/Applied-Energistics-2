/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2013 - 2015, AlgorithmX2, All rights reserved.
 *
 * Applied Energistics 2 is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Applied Energistics 2 is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Applied Energistics 2.  If not, see <http://www.gnu.org/licenses/lgpl>.
 */

package appeng.facade;

import java.util.Objects;

import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import appeng.api.implementations.items.IFacadeItem;
import appeng.api.parts.IFacadePart;
import appeng.api.parts.IPartCollisionHelper;
import appeng.core.localization.PlayerMessages;
import appeng.util.InteractionUtil;

public class FacadePart implements IFacadePart {
    /**
     * Stores which property of a facade block state a wrench is currently cycling through.
     */
    private static final String TAG_CYCLE_PROPERTY = "ae2FacadeCycleProperty";

    private final ItemStack facade;
    private final Direction side;
    private BlockState blockState;

    public FacadePart(ItemStack facade, Direction side) {
        Objects.requireNonNull(side, "side");
        Objects.requireNonNull(facade, "facade");
        this.facade = facade.copy();
        this.facade.setCount(1);
        this.side = side;
        this.blockState = getDefaultBlockState();
    }

    @Override
    public ItemStack getItemStack() {
        return this.facade;
    }

    @Override
    public void getBoxes(IPartCollisionHelper ch, boolean itemEntity) {
        if (itemEntity) {
            // the box is 15.9 for annihilation planes to pick up collision events.
            ch.addBox(0.0, 0.0, 15, 16.0, 16.0, 15.9);
        } else {
            // prevent weird snag behavior
            ch.addBox(0.0, 0.0, 15, 16.0, 16.0, 16.0);
        }
    }

    @Override
    public Direction getSide() {
        return this.side;
    }

    @Override
    public Item getItem() {
        var is = this.getTextureItem();
        if (is.isEmpty()) {
            return Items.AIR;
        }
        return is.getItem();
    }

    @Override
    public ItemStack getTextureItem() {
        final Item maybeFacade = this.facade.getItem();

        // AE Facade
        if (maybeFacade instanceof IFacadeItem facade) {

            return facade.getTextureItem(this.facade);
        }

        return ItemStack.EMPTY;
    }

    @Override
    public BlockState getBlockState() {
        return blockState;
    }

    /**
     * Changes the block state shown by this facade. Ignores states of blocks other than the one the facade is made of.
     */
    public void setBlockState(BlockState blockState) {
        if (blockState.is(this.blockState.getBlock())) {
            this.blockState = blockState;
        }
    }

    private BlockState getDefaultBlockState() {
        if (this.facade.getItem() instanceof IFacadeItem facadeItem) {
            return facadeItem.getTextureBlockState(this.facade);
        }

        return Blocks.GLASS.defaultBlockState();
    }

    @Override
    public boolean onActivate(Player player, InteractionHand hand, Vec3 pos) {
        var heldItem = player.getItemInHand(hand);
        return InteractionUtil.canWrenchRotate(heldItem) && handleInteraction(player, true, heldItem);
    }

    @Override
    public boolean onClicked(Player player, Vec3 pos) {
        var heldItem = player.getMainHandItem();
        return InteractionUtil.canWrenchRotate(heldItem) && handleInteraction(player, false, heldItem);
    }

    private boolean handleInteraction(Player player, boolean cycleState, ItemStack heldItem) {
        var stateDefinition = blockState.getBlock().getStateDefinition();
        var properties = stateDefinition.getProperties();
        if (properties.isEmpty()) {
            return false;
        }

        var firstProperty = properties.iterator().next();
        var property = firstProperty;
        var tag = heldItem.getTag();
        if (tag != null && tag.contains(TAG_CYCLE_PROPERTY, Tag.TAG_STRING)) {
            property = stateDefinition.getProperty(tag.getString(TAG_CYCLE_PROPERTY));
            if (property == null) {
                // Fall back to the first property if the wrench was set to a property that does not exist on this
                // facade
                property = firstProperty;
            }
        }

        if (cycleState) {
            setBlockState(blockState.cycle(property));

            // If we reached the default value of the property, we consider that wrapping and show
            // a message indicating to the player that they can left-click to change which property is cycled
            var defaultValue = blockState.getBlock().defaultBlockState().getValue(property);
            if (Objects.equals(blockState.getValue(property), defaultValue)) {
                message(player, PlayerMessages.FacadePropertyWrapped.text(property.getName()));
            }
        } else {
            property = Util.findNextInIterable(properties, property);
            if (property == firstProperty) {
                heldItem.removeTagKey(TAG_CYCLE_PROPERTY);
            } else {
                heldItem.getOrCreateTag().putString(TAG_CYCLE_PROPERTY, property.getName());
            }
            message(player, PlayerMessages.FacadePropertySelected.text(property.getName()));
        }
        return true;
    }

    private static void message(Player player, Component messageComponent) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(messageComponent, true);
        }
    }
}
