/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.zagdrath.encodedlogistics.menu.FabricationTerminalMenu;
import net.zagdrath.encodedlogistics.menu.HandheldLink;
import net.zagdrath.encodedlogistics.menu.HandheldMenu;

// The Handheld Fabrication Terminal: the Fabrication Terminal's screen as screens/handheld_fabrication_terminal.json
// lays it out, plus the handheld side panel on its right (HandheldPanel).
public class HandheldFabricationTerminalScreen extends FabricationTerminalScreen {
    public static final String LAYOUT = "handheld_fabrication_terminal";

    public HandheldFabricationTerminalScreen(FabricationTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, TerminalLayout.load(LAYOUT));
    }

    // The menu type is a FabricationTerminalMenu's (for JEI); its menu is always a HandheldMenu.
    private HandheldLink link() {
        return ((HandheldMenu) menu).link();
    }

    private int panelX() {
        return leftPos + imageWidth;
    }

    private int panelY() {
        return topPos + HandheldPanel.TOP;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        HandheldPanel.extract(graphics, link(), panelX(), panelY());
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        HandheldPanel.tooltip(graphics, font, link(), panelX(), panelY(), mouseX, mouseY);
    }

    @Override
    protected Component offlineMessage() {
        Component message = HandheldPanel.offlineMessage(link());
        return message != null ? message : super.offlineMessage();
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
        return super.hasClickedOutside(mouseX, mouseY, left, top) && !HandheldPanel.over(mouseX, mouseY, panelX(), panelY());
    }
}
