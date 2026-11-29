/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.client.screen;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.ValueInput;
import net.zagdrath.encodedlogistics.EncodedLogistics;
import net.zagdrath.encodedlogistics.blockentity.HdAccessPointBlockEntity;

// The High-Density Access Point's panel (screens/hd_access_point.json): the Wireless Controller panel's frame, tabs, dots
// and list rows (gui/rack/wireless_controller.png). Clients: each client it carries - a dot lit while it's reachable,
// its name (dimmed when not), type, distance from the AP and "ok" or "wait" - with the count against its slots and its
// controller under them; the wheel scrolls past eight. Settings: its name (click to rename: Enter keeps it, Escape
// doesn't; needs Build on its network) and its controller, uplink, clients and status.
final class HdAccessPointPanel implements PanelBody {
    private static final Identifier FRAME = EncodedLogistics.id("textures/gui/rack/wireless_controller.png");
    private static final Identifier TAB_ACTIVE = EncodedLogistics.id("rack/switch/tab_active"), TAB_INACTIVE = EncodedLogistics.id("rack/switch/tab_inactive"),
            DOT_ON = EncodedLogistics.id("hud/dot_online"), DOT_OFF = EncodedLogistics.id("hud/dot_offline");
    private static final int TABS_X = 8, TABS_Y = 17, TAB_STEP = 53, TAB_W = 52, LIST_X = 10, LIST_Y = 31, ROWS = 8, ROW_H = 14, NAME_X = 20, NAME_W = 43,
            TYPE_X = 65, DISTANCE_RIGHT = 128, STATUS_RIGHT = 152, SUMMARY_X = 12, SUMMARY_Y = 148, LABEL_X = 12, SETTINGS_Y = 34,
            BOX_X = 86, BOX_W = 66, BOX_H = 12;
    private static final String[] TABS = { "gui.encodedlogistics.hd_access_point.tab.clients", "gui.encodedlogistics.hd_access_point.tab.settings" };
    private static final int MAX_NAME = 10;

    private record Row(String name, String kind, String distance, boolean connected) {}

    private final Context context;
    private int tab, scroll;
    private @Nullable EditBox rename;

    HdAccessPointPanel(Context context) {
        this.context = context;
    }

    private List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        ValueInput data = context.data();
        if (data != null) {
            for (ValueInput client : data.childrenListOrEmpty("clients")) {
                rows.add(new Row(client.getStringOr("name", "?"), client.getStringOr("kind", "bridge"), client.getStringOr("distance", ""),
                        client.getBooleanOr("connected", false)));
            }
        }
        return rows;
    }

    private String text(String key, String fallback) {
        ValueInput data = context.data();
        return data != null ? data.getStringOr(key, fallback) : fallback;
    }

    private int number(String key) {
        ValueInput data = context.data();
        return data != null ? data.getIntOr(key, 0) : 0;
    }

    private Component clients() {
        return Component.translatable("gui.encodedlogistics.hd_access_point.clients_of", number("count"), number("capacity"));
    }

    // Its status, and its colour.
    private Component status() {
        return Component.translatable("gui.encodedlogistics.hd_access_point.state." + text("state", "off"));
    }

    private int statusColor() {
        return switch (text("state", "off")) {
            case "idle", "active" -> PartScreens.ACCENT;
            case "off" -> PartScreens.ERROR;
            default -> PartScreens.WARNING;
        };
    }

    // --- Drawing ---

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = context.left(), y = context.top();
        graphics.blit(RenderPipelines.GUI_TEXTURED, FRAME, x, y, 0.0F, 0.0F, 176, 166, 256, 256);
        for (int i = 0; i < TABS.length; i++) {
            boolean active = i == tab;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, active ? TAB_ACTIVE : TAB_INACTIVE, x + TABS_X + i * TAB_STEP, y + TABS_Y, TAB_W, active ? 13 : 12);
        }
        if (tab == 0) {
            List<Row> rows = rows();
            scroll = Math.max(0, Math.min(scroll, rows.size() - ROWS));
            for (int i = 0; i < ROWS && scroll + i < rows.size(); i++) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, rows.get(scroll + i).connected() ? DOT_ON : DOT_OFF, x + LIST_X + 2,
                        y + LIST_Y + i * ROW_H + 4, 5, 5);
            }
        } else {
            // The name's box.
            int bx = x + BOX_X, by = y + SETTINGS_Y - 2;
            graphics.fill(bx, by, bx + BOX_W, by + BOX_H, rename != null ? 0xFFA0A0A0 : 0xFF6A6A6A);
            graphics.fill(bx + 1, by + 1, bx + BOX_W - 1, by + BOX_H - 1, 0xFF000000);
        }
    }

    private void right(GuiGraphicsExtractor graphics, String text, int right, int y, int color) {
        graphics.text(context.font(), text, right - context.font().width(text), y, color, false);
    }

    @Override
    public void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        for (int i = 0; i < TABS.length; i++) {
            graphics.centeredText(context.font(), Component.translatable(TABS[i]), TABS_X + i * TAB_STEP + TAB_W / 2, TABS_Y + 3,
                    i == tab ? RackScreen.TEXT : RackScreen.TEXT_MUTED);
        }
        if (tab == 0) {
            List<Row> rows = rows();
            for (int i = 0; i < ROWS && scroll + i < rows.size(); i++) {
                Row row = rows.get(scroll + i);
                int y = LIST_Y + i * ROW_H + 3;
                graphics.text(context.font(), PanelBody.fit(context.font(), row.name(), NAME_W), NAME_X, y, row.connected() ? RackScreen.TEXT : RackScreen.TEXT_DISABLED,
                        false);
                graphics.text(context.font(), Component.translatable("gui.encodedlogistics.hd_access_point.kind." + row.kind()), TYPE_X, y, RackScreen.TEXT_MUTED, false);
                String distance = row.distance().equals("dim") ? Component.translatable("gui.encodedlogistics.hd_access_point.other_dimension").getString()
                        : row.distance().isEmpty() ? "-" : row.distance();
                right(graphics, distance, DISTANCE_RIGHT, y, RackScreen.TEXT_MUTED);
                right(graphics, Component.translatable("gui.encodedlogistics.hd_access_point." + (row.connected() ? "ok" : "wait")).getString(), STATUS_RIGHT, y,
                        row.connected() ? PartScreens.ACCENT : PartScreens.WARNING);
            }
            if (rows.isEmpty()) {
                graphics.text(context.font(), Component.translatable("gui.encodedlogistics.hd_access_point.no_clients"), LIST_X + 4, LIST_Y + 3,
                        RackScreen.TEXT_DISABLED, false);
            }
            graphics.text(context.font(), clients(), SUMMARY_X, SUMMARY_Y, RackScreen.TEXT, false);
            String controller = text("controller", "");
            right(graphics, PanelBody.fit(context.font(), controller.isEmpty() ? "-" : controller, 60), STATUS_RIGHT, SUMMARY_Y, RackScreen.TEXT_MUTED);
            return;
        }
        String[] labels = { "name", "controller", "uplink", "clients", "status" };
        for (int i = 0; i < labels.length; i++) {
            graphics.text(context.font(), Component.translatable("gui.encodedlogistics.hd_access_point.setting." + labels[i]), LABEL_X, SETTINGS_Y + i * ROW_H,
                    RackScreen.TEXT_MUTED, false);
        }
        if (rename == null) {
            graphics.text(context.font(), PanelBody.fit(context.font(), text("name", ""), BOX_W - 6), BOX_X + 3, SETTINGS_Y, RackScreen.TEXT, false);
        }
        String controller = text("controller", "");
        right(graphics, PanelBody.fit(context.font(), controller.isEmpty() ? "-" : controller, 90), STATUS_RIGHT, SETTINGS_Y + ROW_H, RackScreen.TEXT);
        right(graphics, PanelBody.fit(context.font(), text("uplink", "-"), 90), STATUS_RIGHT, SETTINGS_Y + 2 * ROW_H, RackScreen.TEXT);
        right(graphics, number("count") + " / " + number("capacity"), STATUS_RIGHT, SETTINGS_Y + 3 * ROW_H, RackScreen.TEXT);
        right(graphics, status().getString(), STATUS_RIGHT, SETTINGS_Y + 4 * ROW_H, statusColor());
    }

    @Override
    public void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = mouseX - context.left(), y = mouseY - context.top();
        if (tab == 1 && rename == null && PartScreens.over(x, y, BOX_X, SETTINGS_Y - 2, BOX_W, BOX_H)) {
            Tooltips.show(graphics, context.font(), Component.translatable("gui.encodedlogistics.hd_access_point.rename"), mouseX, mouseY);
        } else if (tab == 0) {
            List<Row> rows = rows();
            for (int i = 0; i < ROWS && scroll + i < rows.size(); i++) {
                if (PartScreens.over(x, y, LIST_X + 1, LIST_Y + i * ROW_H + 3, 7, 7)) {
                    Tooltips.show(graphics, context.font(), Component.translatable(rows.get(scroll + i).connected() ? "gui.encodedlogistics.wireless.connected"
                            : "gui.encodedlogistics.wireless.away"), mouseX, mouseY);
                }
            }
        }
    }

    // --- Input ---

    @Override
    public boolean mouseClicked(double x, double y, int button, boolean shift) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        for (int i = 0; i < TABS.length; i++) {
            if (x >= TABS_X + i * TAB_STEP && x < TABS_X + i * TAB_STEP + TAB_W && y >= TABS_Y && y < TABS_Y + 13) {
                if (i != tab) {
                    cancelRename();
                }
                tab = i;
                scroll = 0;
                return true;
            }
        }
        if (tab == 1 && rename == null && PartScreens.over(x, y, BOX_X, SETTINGS_Y - 2, BOX_W, BOX_H)) {
            startRename();
            return true;
        }
        return false;
    }

    private void startRename() {
        rename = new EditBox(context.font(), context.left() + BOX_X + 3, context.top() + SETTINGS_Y, BOX_W - 6, 9,
                Component.translatable("gui.encodedlogistics.hd_access_point.setting.name"));
        rename.setBordered(false);
        rename.setMaxLength(MAX_NAME);
        rename.setTextColor(RackScreen.TEXT);
        rename.setValue(text("name", ""));
        context.addWidget(rename);
    }

    private void submitRename() {
        if (rename != null) {
            if (!rename.getValue().isBlank() && !rename.getValue().equals(text("name", ""))) {
                context.send(HdAccessPointBlockEntity.ACTION_RENAME, 0, rename.getValue());
            }
            cancelRename();
        }
    }

    private void cancelRename() {
        if (rename != null) {
            context.removeWidget(rename);
            rename = null;
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (rename == null) {
            return false;
        }
        if (event.isConfirmation()) {
            submitRename();
            return true;
        }
        if (event.isEscape()) {
            cancelRename();
            return true;
        }
        return rename.keyPressed(event) || rename.canConsumeInput();
    }

    @Override
    public boolean mouseScrolled(double amount) {
        if (tab == 0) {
            scroll = Math.max(0, Math.min(scroll - (int) Math.signum(amount), rows().size() - ROWS));
            return true;
        }
        return false;
    }

    @Override
    public void removed() {
        cancelRename();
    }
}
