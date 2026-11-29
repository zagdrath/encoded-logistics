/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.menu;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.zagdrath.encodedlogistics.item.HandheldLinkState;
import net.zagdrath.encodedlogistics.item.HandheldTerminalItem;
import net.zagdrath.encodedlogistics.multiblock.NetworkIndex;
import net.zagdrath.encodedlogistics.registry.ModMenuTypes;

// A Handheld Terminal's screen: the Access Terminal's, reaching the network as HandheldLink says (an antenna in range,
// else its Wireless Controller), on its battery.
public class HandheldTerminalMenu extends AccessTerminalMenu implements HandheldMenu {
    // The off hand's slot, as the menu names the terminal's place in the inventory.
    public static final int OFFHAND_SLOT = HandheldLink.OFFHAND_SLOT;

    private final HandheldLink link;

    public static void open(ServerPlayer player, int slot, BlockPos relay) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new HandheldTerminalMenu(id, inventory, slot, relay),
                Component.translatable("gui.encodedlogistics.handheld_terminal")), buf -> {
                    buf.writeVarInt(slot);
                    buf.writeBlockPos(relay);
                });
    }

    // Client constructor, with the terminal's inventory slot and the antenna it opened through.
    public HandheldTerminalMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf extraData) {
        int slot = extraData.readVarInt();
        BlockPos relay = extraData.readBlockPos();
        super(ModMenuTypes.HANDHELD_TERMINAL.get(), containerId, inventory, relay, Direction.NORTH, clientRows.applyAsInt(0), 0);
        this.link = HandheldLink.client(this, slot, HandheldTerminalItem.class);
        addDataSlots(link.data());
    }

    private HandheldTerminalMenu(int containerId, Inventory inventory, int slot, BlockPos relay) {
        super(ModMenuTypes.HANDHELD_TERMINAL.get(), containerId, inventory, relay, Direction.NORTH, DEFAULT_ROWS, 0);
        this.link = HandheldLink.server(this, slot, HandheldTerminalItem.class);
        addDataSlots(link.data());
    }

    @Override
    public HandheldLink link() {
        return link;
    }

    @Override
    public NetworkIndex.@Nullable NetworkRef homeNetwork() {
        return link != null ? link.homeNetwork() : null;
    }

    @Override
    public NetworkIndex.@Nullable NetworkRef network() {
        return link != null ? link.network() : null;
    }

    public @Nullable UUID wireless() {
        return link.wireless();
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
    public boolean stillValid(Player player) {
        return link.stillValid();
    }

    // --- Client ---

    public HandheldLinkState linkState() {
        return link.linkState();
    }

    public int signal() {
        return link.signal();
    }

    public int energy() {
        return link.energy();
    }

    public int capacity() {
        return link.capacity();
    }
}
