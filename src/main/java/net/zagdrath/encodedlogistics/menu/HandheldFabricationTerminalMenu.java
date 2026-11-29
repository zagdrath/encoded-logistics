/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.menu;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.zagdrath.encodedlogistics.item.HandheldFabricationTerminalItem;
import net.zagdrath.encodedlogistics.multiblock.NetworkIndex;
import net.zagdrath.encodedlogistics.registry.ModDataComponents;
import net.zagdrath.encodedlogistics.registry.ModMenuTypes;

// A Handheld Fabrication Terminal's screen (screens/handheld_fabrication_terminal.json): the Fabrication Terminal's,
// reaching the network as a Handheld Terminal does (HandheldLink), its crafting grid kept in the item
// (HANDHELD_GRID). While it's open the terminal can't be moved out of its slot, so the grid it carries can't be
// copied.
public class HandheldFabricationTerminalMenu extends FabricationTerminalMenu implements HandheldMenu {
    private final HandheldLink link;
    // Server: the grid as kept in the item, read once.
    private @Nullable NonNullList<ItemStack> grid;

    public static void open(ServerPlayer player, int slot, BlockPos relay) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new HandheldFabricationTerminalMenu(id, inventory, slot, relay),
                Component.translatable("gui.encodedlogistics.handheld_fabrication_terminal")), buf -> {
                    buf.writeVarInt(slot);
                    buf.writeBlockPos(relay);
                });
    }

    // Client constructor, with the terminal's inventory slot and the antenna it opened through.
    public HandheldFabricationTerminalMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf extraData) {
        int slot = extraData.readVarInt();
        BlockPos relay = extraData.readBlockPos();
        super(ModMenuTypes.HANDHELD_FABRICATION_TERMINAL.get(), containerId, inventory, relay, Direction.NORTH, clientRows.applyAsInt(SECTION));
        this.link = HandheldLink.client(this, slot, HandheldFabricationTerminalItem.class);
        addDataSlots(link.data());
    }

    private HandheldFabricationTerminalMenu(int containerId, Inventory inventory, int slot, BlockPos relay) {
        super(ModMenuTypes.HANDHELD_FABRICATION_TERMINAL.get(), containerId, inventory, relay, Direction.NORTH, DEFAULT_ROWS);
        this.link = HandheldLink.server(this, slot, HandheldFabricationTerminalItem.class);
        addDataSlots(link.data());
        // The super constructor ran before the link was there to find the item.
        loadGrid();
    }

    @Override
    public HandheldLink link() {
        return link;
    }

    // --- The grid, kept in the item ---

    @Override
    protected @Nullable NonNullList<ItemStack> savedGrid() {
        if (link == null || player.level().isClientSide() || !link.present()) {
            return null;
        }
        if (grid == null) {
            grid = NonNullList.withSize(9, ItemStack.EMPTY);
            link.stack().getOrDefault(ModDataComponents.HANDHELD_GRID.get(), ItemContainerContents.EMPTY).copyInto(grid);
        }
        return grid;
    }

    @Override
    protected void savedGridChanged() {
        if (grid != null && link.present()) {
            link.stack().set(ModDataComponents.HANDHELD_GRID.get(), ItemContainerContents.fromItems(grid));
        }
    }

    // --- The link ---

    @Override
    public NetworkIndex.@Nullable NetworkRef homeNetwork() {
        return link != null ? link.homeNetwork() : null;
    }

    @Override
    public NetworkIndex.@Nullable NetworkRef network() {
        return link != null ? link.network() : null;
    }

    @Override
    public void broadcastChanges() {
        link.tick();
        super.broadcastChanges();
    }

    @Override
    protected void moved(int items) {
        link.moved(items);
    }

    @Override
    public void clicked(int slotIndex, int buttonNum, ContainerInput input, Player player) {
        if (link.movesTerminal(slotIndex, buttonNum, input)) {
            return;
        }
        super.clicked(slotIndex, buttonNum, input, player);
    }

    @Override
    public boolean stillValid(Player player) {
        return link.stillValid();
    }
}
