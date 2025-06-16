/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2013 - 2014, AlgorithmX2, All rights reserved.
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

package appeng.core.sync.packets;

import java.util.List;

import io.netty.buffer.Unpooled;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import appeng.core.sync.BasePacket;
import appeng.menu.implementations.PatternAccessTermMenu;

/**
 * Used for the pattern access terminal when the client shift-clicks an item in the player inventory.
 */
public class QuickMovePatternPacket extends BasePacket {
    private int containerId;
    private int clickedSlot;
    private List<Long> allowedPatternContainers;

    public QuickMovePatternPacket(FriendlyByteBuf stream) {
        containerId = stream.readVarInt();
        clickedSlot = stream.readVarInt();
        allowedPatternContainers = stream.readList(FriendlyByteBuf::readVarLong);
    }

    /**
     * @param clickedSlot              Index of the slot in the menu.
     * @param allowedPatternContainers Server-side ids of the pattern containers that are visible to the player.
     */
    public QuickMovePatternPacket(int containerId, int clickedSlot, List<Long> allowedPatternContainers) {
        var data = new FriendlyByteBuf(Unpooled.buffer());
        data.writeInt(this.getPacketID());
        data.writeVarInt(containerId);
        data.writeVarInt(clickedSlot);
        data.writeCollection(allowedPatternContainers, FriendlyByteBuf::writeVarLong);
        this.configureWrite(data);
    }

    @Override
    public void serverPacketData(ServerPlayer player) {
        if (player.containerMenu.containerId == containerId
                && player.containerMenu instanceof PatternAccessTermMenu menu) {
            menu.quickMovePattern(player, clickedSlot, allowedPatternContainers);
        }
    }
}
