/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.client.screen;

import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.zagdrath.encodedlogistics.EncodedLogistics;
import net.zagdrath.encodedlogistics.item.HandheldLinkState;
import net.zagdrath.encodedlogistics.menu.HandheldLink;

// The handheld terminals' side panel, on the screen's right (gui/terminal/handheld_panel.png, the side_panel of
// screens/handheld_terminal.json): the battery's energy bar, the link light (linked, out of range, not linked) and
// signal bars for how far into its antenna's range the player is. Offline (out of range, or a flat battery) the grid
// says why.
final class HandheldPanel {
    private static final Identifier PANEL = EncodedLogistics.id("textures/gui/terminal/handheld_panel.png");
    private static final Identifier ENERGY_BAR = EncodedLogistics.id("controller/energy_bar");
    private static final Identifier[] SIGNAL = { EncodedLogistics.id("handheld/signal_0"), EncodedLogistics.id("handheld/signal_1"),
            EncodedLogistics.id("handheld/signal_2"), EncodedLogistics.id("handheld/signal_3"), EncodedLogistics.id("handheld/signal_4") };
    static final int WIDTH = 26, HEIGHT = 96, TOP = 4;
    private static final int BAR_X = 8, BAR_Y = 9, BAR_W = 10, BAR_H = 50, LIGHT_X = 10, LIGHT_Y = 70, SIGNAL_X = 7, SIGNAL_Y = 78;

    private HandheldPanel() {}

    // The panel at (x, y): its top left corner.
    static void extract(GuiGraphicsExtractor graphics, HandheldLink link, int x, int y) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, PANEL, x, y, 0.0F, 0.0F, WIDTH, HEIGHT, 64, 128);
        int height = (int) Math.round((double) link.energy() * BAR_H / link.capacity());
        if (height > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ENERGY_BAR, BAR_W, BAR_H, 0, BAR_H - height, x + BAR_X, y + BAR_Y + BAR_H - height, BAR_W,
                    height);
        }
        Identifier light = EncodedLogistics.id("handheld/link_" + link.linkState().getSerializedName());
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, light, x + LIGHT_X, y + LIGHT_Y, 6, 6);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SIGNAL[Math.clamp(link.signal(), 0, 4)], x + SIGNAL_X, y + SIGNAL_Y, 12, 10);
    }

    static void tooltip(GuiGraphicsExtractor graphics, Font font, HandheldLink link, int x, int y, int mouseX, int mouseY) {
        if (PartScreens.over(mouseX, mouseY, x + BAR_X, y + BAR_Y, BAR_W, BAR_H)) {
            Tooltips.show(graphics, font, Component.translatable("tooltip.encodedlogistics.handheld.energy",
                    String.format(Locale.ROOT, "%,d", link.energy()), String.format(Locale.ROOT, "%,d", link.capacity())), mouseX, mouseY);
        } else if (PartScreens.over(mouseX, mouseY, x + SIGNAL_X - 2, y + LIGHT_Y - 2, 16, 20)) {
            Tooltips.show(graphics, font, Component.translatable("gui.encodedlogistics.handheld." + link.linkState().getSerializedName()), mouseX,
                    mouseY);
        }
    }

    // Why the grid is offline, when it's the link's doing; null to leave it to the terminal.
    static @Nullable Component offlineMessage(HandheldLink link) {
        if (link.linkState() != HandheldLinkState.LINKED) {
            return Component.translatable("gui.encodedlogistics.handheld." + link.linkState().getSerializedName());
        }
        return link.energy() <= 0 ? Component.translatable("message.encodedlogistics.handheld.empty") : null;
    }

    static boolean over(double mouseX, double mouseY, int x, int y) {
        return PartScreens.over(mouseX, mouseY, x, y, WIDTH, HEIGHT);
    }
}
