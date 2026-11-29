/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.wireless;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

// What a High-Density Access Point's ring shows (its blockstate's "state"): off (no uplink: no ring), linking (no
// running network or no Wireless Controller: yellow blink), idle (online, no clients: white), active (online, carrying
// clients below its capacity: light blue) or full (carrying wirelessHdApClients: red).
public enum HdApState implements StringRepresentable {
    OFF("off"),
    LINKING("linking"),
    IDLE("idle"),
    ACTIVE("active"),
    FULL("full");

    public static final EnumProperty<HdApState> STATE = EnumProperty.create("state", HdApState.class);

    private final String name;

    HdApState(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
