/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.menu;

// A handheld terminal's menu (HandheldTerminalMenu, HandheldFabricationTerminalMenu): the link it reaches its network by.
public interface HandheldMenu {
    HandheldLink link();
}
