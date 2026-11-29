/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.menu;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.zagdrath.encodedlogistics.Config;
import net.zagdrath.encodedlogistics.blockentity.RelayAntennaBlockEntity;
import net.zagdrath.encodedlogistics.item.HandheldLinkState;
import net.zagdrath.encodedlogistics.item.HandheldTerminalItem;
import net.zagdrath.encodedlogistics.multiblock.NetworkIndex;
import net.zagdrath.encodedlogistics.rack.device.WirelessControllerDevice;
import net.zagdrath.encodedlogistics.registry.ModDataComponents;

// How a handheld terminal's menu (the Handheld Terminal's, the Handheld Fabrication Terminal's) reaches its network:
// through the nearest of its Relay Antennas covering the player (picked again every CHECK_INTERVAL ticks as they move),
// else through the Wireless Controller it's linked to (full signal, anywhere). It's offline while out of range or with
// an empty battery. The battery pays handheldDrainPerSecond each second and handheldEnergyPerItem per item moved.
// data (the menu adds it as data slots): 0 link state (HandheldLinkState), 1 signal bars, 2-3 energy and 4-5 capacity in
// 16-bit halves.
public final class HandheldLink {
    // The off hand's slot, as the menu names the terminal's place in the inventory.
    public static final int OFFHAND_SLOT = 40;
    private static final int CHECK_INTERVAL = 10, SECOND = 20, DATA = 6;

    private final AccessTerminalMenu menu;
    private final int slot;
    private final Class<? extends HandheldTerminalItem> item;
    private final NetworkIndex.@Nullable NetworkRef network;
    private final ContainerData data;
    private HandheldLinkState state = HandheldLinkState.LINKED;
    private int signal, checkTimer, secondTimer;
    // The Wireless Controller it goes through (its id), or null while it uses an antenna.
    private @Nullable UUID wireless;

    // Client: the data comes from the server.
    public static HandheldLink client(AccessTerminalMenu menu, int slot, Class<? extends HandheldTerminalItem> item) {
        return new HandheldLink(menu, slot, item, false);
    }

    // Server: picks its antenna at once.
    public static HandheldLink server(AccessTerminalMenu menu, int slot, Class<? extends HandheldTerminalItem> item) {
        HandheldLink link = new HandheldLink(menu, slot, item, true);
        link.refresh();
        return link;
    }

    private HandheldLink(AccessTerminalMenu menu, int slot, Class<? extends HandheldTerminalItem> item, boolean server) {
        this.menu = menu;
        this.slot = slot;
        this.item = item;
        this.network = server ? HandheldTerminalItem.network(stack()) : null;
        this.data = server ? new ContainerData() {
            @Override
            public int get(int index) {
                int energy = HandheldTerminalItem.energy(stack()), capacity = HandheldTerminalItem.capacity();
                return switch (index) {
                    case 0 -> state.ordinal();
                    case 1 -> signal;
                    case 2 -> PartMenus.low(energy);
                    case 3 -> PartMenus.high(energy);
                    case 4 -> PartMenus.low(capacity);
                    default -> PartMenus.high(capacity);
                };
            }

            @Override
            public void set(int index, int value) {}

            @Override
            public int getCount() {
                return DATA;
            }
        } : new SimpleContainerData(DATA);
    }

    public ContainerData data() {
        return data;
    }

    private Player player() {
        return menu.player;
    }

    // The terminal itself: what's in its inventory slot (something else once it's moved).
    public ItemStack stack() {
        return player().getInventory().getItem(slot);
    }

    // Whether the terminal is still in its slot.
    public boolean present() {
        return item.isInstance(stack().getItem());
    }

    // --- Server ---

    // Picks the antenna to go through (the menu's pos), and the link state and signal it gives.
    private void refresh() {
        Player player = player();
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        RelayAntennaBlockEntity relay = HandheldTerminalItem.access(level, player.position(), network);
        WirelessControllerDevice controller = relay == null ? HandheldTerminalItem.wireless(level.getServer(), player, stack()) : null;
        wireless = controller != null ? controller.id() : null;
        if (relay != null) {
            menu.pos = relay.getBlockPos();
        } else if (controller != null && controller.rack() != null) {
            menu.pos = controller.rack().getBlockPos();
        }
        boolean reached = relay != null || controller != null;
        state = network == null ? HandheldLinkState.UNLINKED : reached ? HandheldLinkState.LINKED : HandheldLinkState.OUT_OF_RANGE;
        signal = controller != null ? 4 : HandheldTerminalItem.signal(relay, player.position());
        ItemStack stack = stack();
        if (present() && stack.get(ModDataComponents.HANDHELD_LINK_STATE.get()) != state) {
            stack.set(ModDataComponents.HANDHELD_LINK_STATE.get(), state);
        }
    }

    // The network it's linked to.
    public NetworkIndex.@Nullable NetworkRef homeNetwork() {
        return network;
    }

    // The network it reaches: the one it's linked to, while it's in range and charged.
    public NetworkIndex.@Nullable NetworkRef network() {
        return state == HandheldLinkState.LINKED && HandheldTerminalItem.energy(stack()) > 0 ? network : null;
    }

    public @Nullable UUID wireless() {
        return wireless;
    }

    // Each broadcastChanges: the antenna picked again now and then, the battery drained each second.
    public void tick() {
        if (player() instanceof ServerPlayer) {
            if (++checkTimer >= CHECK_INTERVAL) {
                checkTimer = 0;
                refresh();
            }
            if (++secondTimer >= SECOND) {
                secondTimer = 0;
                pay(Config.HANDHELD_DRAIN_PER_SECOND.getAsInt());
            }
        }
    }

    // Items moved in or out of the network.
    public void moved(int items) {
        pay(items * Config.HANDHELD_ENERGY_PER_ITEM.getAsInt());
    }

    private void pay(int energy) {
        ItemStack stack = stack();
        if (energy > 0 && present()) {
            HandheldTerminalItem.setEnergy(stack, HandheldTerminalItem.energy(stack) - energy);
        }
    }

    // Open while the terminal is still where it was, linked to the same network.
    public boolean stillValid() {
        return present() && (network == null || network.equals(HandheldTerminalItem.network(stack())));
    }

    // Whether a click would move the terminal out of its slot (picking it up, dropping it, a number key or the off-hand
    // key swapping it): a terminal that keeps things in itself (the Handheld Fabrication Terminal's grid) stays put
    // while it's open. The menu's slots 0-26 are the inventory's 9-35, 27-35 the hotbar; the off hand has none.
    public boolean movesTerminal(int slotIndex, int buttonNum, ContainerInput input) {
        int menuSlot = slot < 9 ? 27 + slot : slot < AccessTerminalMenu.INVENTORY_SLOTS ? slot - 9 : -1;
        if (menuSlot >= 0 && slotIndex == menuSlot) {
            return true;
        }
        return input == ContainerInput.SWAP && buttonNum == slot;
    }

    // --- Client ---

    public HandheldLinkState linkState() {
        return HandheldLinkState.byId(data.get(0));
    }

    public int signal() {
        return data.get(1);
    }

    public int energy() {
        return PartMenus.join(data.get(2), data.get(3));
    }

    public int capacity() {
        return Math.max(1, PartMenus.join(data.get(4), data.get(5)));
    }
}
