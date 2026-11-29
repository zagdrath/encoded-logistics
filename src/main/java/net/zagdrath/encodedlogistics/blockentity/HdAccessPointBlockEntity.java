/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.blockentity;

import java.util.List;
import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.zagdrath.encodedlogistics.Config;
import net.zagdrath.encodedlogistics.block.HdAccessPointBlock;
import net.zagdrath.encodedlogistics.elcl.ElclException;
import net.zagdrath.encodedlogistics.elcl.exec.ElclDevices;
import net.zagdrath.encodedlogistics.menu.PanelHost;
import net.zagdrath.encodedlogistics.multiblock.NetworkIndex.NetworkRef;
import net.zagdrath.encodedlogistics.network.NodePos;
import net.zagdrath.encodedlogistics.rack.NetworkAccess;
import net.zagdrath.encodedlogistics.rack.RackPermission;
import net.zagdrath.encodedlogistics.rack.device.WirelessControllerDevice;
import net.zagdrath.encodedlogistics.registry.ModBlockEntityTypes;
import net.zagdrath.encodedlogistics.wireless.HdApState;
import net.zagdrath.encodedlogistics.wireless.Wireless;
import net.zagdrath.encodedlogistics.wireless.WirelessClient;
import net.zagdrath.encodedlogistics.wireless.WirelessDevice;

// A High-Density Access Point: an Access Point (every lookup of Access Points finds it) giving its controller
// wirelessHdApClients slots instead of wirelessApClients. Its ring shows HdApState. Its screen is a panel
// (BlockPanelMenu, kind "hd_access_point": client/screen/HdAccessPointPanel): the clients it carries and its settings.
public class HdAccessPointBlockEntity extends AccessPointBlockEntity implements PanelHost {
    public static final String PANEL = "hd_access_point";
    public static final int ACTION_RENAME = 0;

    public HdAccessPointBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.HD_ACCESS_POINT.get(), pos, state);
    }

    @Override
    public int capacity() {
        return Config.WIRELESS_HD_AP_CLIENTS.getAsInt();
    }

    // The ring: off without an uplink, linking without a controller, then idle, active or full by the clients carried.
    @Override
    protected void updateState(ServerLevel level) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof HdAccessPointBlock)) {
            return;
        }
        HdApState shown;
        if (!isOnline()) {
            shown = HdApState.OFF;
        } else if (!Wireless.hasController(level.getServer(), network(level))) {
            shown = HdApState.LINKING;
        } else {
            int clients = clients(level.getServer());
            shown = clients <= 0 ? HdApState.IDLE : clients >= capacity() ? HdApState.FULL : HdApState.ACTIVE;
        }
        if (state.getValue(HdAccessPointBlock.STATE) != shown) {
            level.setBlock(worldPosition, state.setValue(HdAccessPointBlock.STATE, shown), Block.UPDATE_CLIENTS);
        }
    }

    // --- Panel ---

    // The name scripts know it by (AP04), as Work with Devices lists it.
    private String listedName(MinecraftServer server) {
        if (level instanceof ServerLevel serverLevel) {
            String name = ElclDevices.nameAt(ElclDevices.list(server, network(serverLevel)), NodePos.of(GlobalPos.of(serverLevel.dimension(), worldPosition)), null);
            if (!name.isEmpty()) {
                return name;
            }
        }
        return deviceName();
    }

    @Override
    public String panelKind() {
        return PANEL;
    }

    @Override
    public Component panelTitle() {
        String name = level instanceof ServerLevel serverLevel ? listedName(serverLevel.getServer()) : deviceName();
        return name.isEmpty() ? Component.translatable("gui.encodedlogistics.hd_access_point.title")
                : Component.translatable("gui.encodedlogistics.hd_access_point.title_named", name);
    }

    // Its name, controller, uplink, status and slots, then each client it carries: name, kind, distance from it, and
    // whether it's reachable (its block loaded).
    @Override
    public void writePanel(ValueOutput output, ServerPlayer viewer) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        MinecraftServer server = serverLevel.getServer();
        NetworkRef network = network(serverLevel);
        WirelessControllerDevice controller = Wireless.firstController(server, network);
        List<WirelessControllerDevice.Client> carried = controller != null ? controller.carriedBy(this) : List.of();
        output.putString("name", listedName(server));
        output.putString("controller", controllerName(server));
        output.putString("uplink", uplink().getString());
        output.putString("state", getBlockState().getValue(HdAccessPointBlock.STATE).getSerializedName());
        output.putInt("capacity", capacity());
        output.putInt("count", carried.size());
        List<ElclDevices.Device> named = ElclDevices.list(server, network);
        ValueOutput.ValueOutputList list = output.childrenList("clients");
        for (WirelessControllerDevice.Client client : carried) {
            ValueOutput child = list.addChild();
            NodePos at = NodePos.of(client.pos());
            String name = ElclDevices.nameAt(named, at, null);
            if (name.isEmpty() && Wireless.deviceAt(server, at) instanceof WirelessDevice device) {
                name = device.deviceName();
            }
            ServerLevel there = server.getLevel(client.pos().dimension());
            boolean reached = client.kind() == WirelessClient.Kind.MACHINE || there != null && there.isLoaded(client.pos().pos());
            child.putString("name", name.isEmpty() ? client.kind().getSerializedName().toUpperCase(Locale.ROOT) : name);
            child.putString("kind", client.kind().getSerializedName());
            child.putBoolean("connected", reached);
            if (!client.pos().dimension().equals(serverLevel.dimension())) {
                child.putString("distance", "dim");
            } else if (reached) {
                child.putString("distance", distance(Math.sqrt(client.pos().pos().distSqr(worldPosition))));
            }
        }
    }

    // "42m", "1.2k" past a thousand blocks.
    static String distance(double blocks) {
        return blocks < 1_000 ? Math.round(blocks) + "m" : String.format(Locale.ROOT, "%.1fk", blocks / 1_000);
    }

    // Rename (text: the new name): Build on its network, then as RNMDEV does (a valid name not held by another device).
    @Override
    public void handlePanelAction(ServerPlayer player, int action, int value, String text) {
        if (action != ACTION_RENAME || !(level instanceof ServerLevel serverLevel)
                || !NetworkAccess.check(serverLevel, worldPosition, player, RackPermission.BUILD)) {
            return;
        }
        String current = listedName(serverLevel.getServer());
        try {
            ElclDevices.rename(serverLevel.getServer(), network(serverLevel), current, text);
        } catch (ElclException e) {
            player.sendOverlayMessage(Component.literal(e.elclMessage().text()));
        }
    }
}
