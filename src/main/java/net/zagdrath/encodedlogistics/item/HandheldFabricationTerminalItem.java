/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.zagdrath.encodedlogistics.menu.HandheldFabricationTerminalMenu;

// The Handheld Fabrication Terminal: a Handheld Terminal (linked, ranged, charged and drained the same way) whose screen
// is the Fabrication Terminal's, its 3x3 crafting grid kept in the item (HANDHELD_GRID) between uses.
public class HandheldFabricationTerminalItem extends HandheldTerminalItem {
    public HandheldFabricationTerminalItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    protected void open(ServerPlayer player, int slot, BlockPos pos) {
        HandheldFabricationTerminalMenu.open(player, slot, pos);
    }
}
