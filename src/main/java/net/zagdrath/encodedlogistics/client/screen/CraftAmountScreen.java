/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.client.screen;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.zagdrath.encodedlogistics.EncodedLogistics;
import net.zagdrath.encodedlogistics.client.ResourceRender;
import net.zagdrath.encodedlogistics.crafting.CraftRequests;
import net.zagdrath.encodedlogistics.menu.AccessTerminalMenu;
import net.zagdrath.encodedlogistics.net.CraftPlanPayload;
import net.zagdrath.encodedlogistics.net.CraftRequestPayload;
import net.zagdrath.encodedlogistics.storage.StorageKey;

// How many to craft (screens/craft_amount.json): the item, the amount (typed, or stepped by the +/- buttons), and Next,
// which asks the server for the plan (Enter too). Escape goes back to the terminal. Under the buttons, whether that
// amount can be crafted: a moment after the amount stops changing the screen quietly asks for the plan (the same
// request as Next) and shows its verdict - craftable, how many items are missing, or why it can't start.
public class CraftAmountScreen extends Screen {
    private static final Identifier BACKGROUND = EncodedLogistics.id("textures/gui/craft_amount.png");
    private static final int WIDTH = 176, HEIGHT = 92, ITEM_X = 13, ITEM_Y = 31, FIELD_X = 41, FIELD_Y = 37, FIELD_W = 72;
    private static final int[][] STEPS = { { 1, 40, 18 }, { 10, 66, 18 }, { 64, 92, 18 }, { -1, 40, 54 }, { -10, 66, 54 }, { -64, 92, 54 } };
    private static final int STEP_W = 24, STEP_H = 14, NEXT_X = 124, NEXT_Y = 34, NEXT_W = 44, NEXT_H = 18, STATUS_Y = 76;
    // Ticks the amount must stay put before the preview is asked for, and how long to wait for the answer (none comes
    // without the Craft permission) before showing nothing.
    private static final int SETTLE = 6, TIMEOUT = 60;

    private final Screen terminal;
    private final AccessTerminalMenu menu;
    private final StorageKey key;
    private final long initial;
    private @Nullable EditBox amount;
    private int left, top;
    // The preview: the amount last seen in the box and for how many ticks, the amount last asked about (-1: none) and
    // for how many ticks, and the latest answer. next: the amount Next asked for (-1: none), whose answer opens the plan.
    private long seen = -1, asked = -1, next = -1;
    private int settled, waited;
    private @Nullable CraftPlanPayload preview;

    public CraftAmountScreen(Screen terminal, AccessTerminalMenu menu, StorageKey key) {
        this(terminal, menu, key, 1);
    }

    // Back from the plan screen: the amount it was for.
    public CraftAmountScreen(Screen terminal, AccessTerminalMenu menu, StorageKey key, long amount) {
        super(Component.translatable("gui.encodedlogistics.craft.amount"));
        this.terminal = terminal;
        this.menu = menu;
        this.key = key;
        this.initial = Math.clamp(amount, 1, CraftRequests.MAX_AMOUNT);
    }

    public int containerId() {
        return menu.containerId;
    }

    public Screen terminal() {
        return terminal;
    }

    public AccessTerminalMenu menu() {
        return menu;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        String value = amount != null ? amount.getValue() : Long.toString(initial);
        amount = new EditBox(font, left + FIELD_X + 4, top + FIELD_Y + 2, FIELD_W - 6, 9, Component.translatable("gui.encodedlogistics.craft.amount"));
        amount.setBordered(false);
        amount.setMaxLength(Long.toString(CraftRequests.MAX_AMOUNT).length());
        amount.setTextColor(PartScreens.TEXT);
        PartScreens.numeric(amount, false);
        amount.setValue(value);
        addRenderableWidget(amount);
        setInitialFocus(amount);
    }

    private long value() {
        try {
            return amount == null || amount.getValue().isEmpty() ? 0 : Long.parseLong(amount.getValue());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private long requested() {
        return Math.min(value(), CraftRequests.MAX_AMOUNT);
    }

    private void next() {
        if (value() >= 1) {
            next = requested();
            ClientPacketDistributor.sendToServer(new CraftRequestPayload(menu.containerId, key, next, -1, false));
        }
    }

    // A plan came for this screen: true when it answers Next (the caller opens the plan screen), else it's the preview.
    public boolean receive(CraftPlanPayload plan) {
        if (next >= 0 && plan.amount() == next) {
            return true;
        }
        if (plan.amount() == asked) {
            preview = plan;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        long value = value() >= 1 ? requested() : -1;
        if (value != seen) {
            seen = value;
            settled = 0;
        } else {
            settled++;
        }
        // The first amount is asked about at once, later ones once they settle.
        if (value >= 1 && value != asked && (asked < 0 || settled >= SETTLE)) {
            asked = value;
            waited = 0;
            ClientPacketDistributor.sendToServer(new CraftRequestPayload(menu.containerId, key, value, -1, false));
        }
        waited++;
    }

    // The verdict on the amount in the box; null for nothing to show.
    private @Nullable Component status() {
        long value = value() >= 1 ? requested() : -1;
        if (value < 1) {
            return null;
        }
        CraftPlanPayload plan = preview;
        if (plan == null || plan.amount() != value) {
            return value == asked && waited > TIMEOUT ? null : Component.translatable("gui.encodedlogistics.craft.checking");
        }
        if (plan.lines().isEmpty()) {
            return Component.translatable("gui.encodedlogistics.terminal.offline");
        }
        if (plan.missing() > 0) {
            return Component.translatable("gui.encodedlogistics.craft.cannot", plan.missing());
        }
        if (plan.canStart()) {
            return Component.translatable("gui.encodedlogistics.craft.can");
        }
        // Craftable, but it can't start: why (no Scheduler, none with room...).
        return CraftPlanScreen.status(plan);
    }

    private int statusColor() {
        CraftPlanPayload plan = preview;
        if (plan == null || plan.amount() != requested()) {
            return PartScreens.TEXT_MUTED;
        }
        if (plan.lines().isEmpty() || plan.missing() > 0) {
            return PartScreens.ERROR;
        }
        return plan.canStart() ? PartScreens.ACCENT : PartScreens.WARNING;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top, 0.0F, 0.0F, WIDTH, HEIGHT, 256, 256);
        ResourceRender.icon(graphics, key, left + ITEM_X, top + ITEM_Y);
        for (int[] step : STEPS) {
            PartScreens.wideButton(graphics, font, left + step[1], top + step[2], STEP_W, STEP_H, Component.literal((step[0] > 0 ? "+" : "") + step[0]),
                    true, mouseX, mouseY);
        }
        PartScreens.wideButton(graphics, font, left + NEXT_X, top + NEXT_Y, NEXT_W, NEXT_H, Component.translatable("gui.encodedlogistics.craft.next"),
                value() >= 1, mouseX, mouseY);
        graphics.text(font, title, left + 8, top + 5, PartScreens.TEXT, false);
        Component status = status();
        if (status != null) {
            graphics.text(font, font.plainSubstrByWidth(status.getString(), WIDTH - 16), left + 8, top + STATUS_Y, statusColor(), false);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        if (PartScreens.over(mouseX, mouseY, left + ITEM_X, top + ITEM_Y, 16, 16)) {
            graphics.setTooltipForNextFrame(font, key.stack(), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            for (int[] step : STEPS) {
                if (PartScreens.over(event.x(), event.y(), left + step[1], top + step[2], STEP_W, STEP_H) && amount != null) {
                    long value = Math.clamp(value() + step[0], 1, CraftRequests.MAX_AMOUNT);
                    // From 1, +10 and +64 give round numbers.
                    if (value() == 1 && step[0] > 1) {
                        value = step[0];
                    }
                    amount.setValue(Long.toString(value));
                    return true;
                }
            }
            if (PartScreens.over(event.x(), event.y(), left + NEXT_X, top + NEXT_Y, NEXT_W, NEXT_H)) {
                next();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation()) {
            next();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(terminal);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
