package com.example.mymenumod.client.gui;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public class CustomMenuScreen extends Screen {
    private static final int MENU_WIDTH = 400;
    private static final int MENU_HEIGHT = 250;
    private static final int LEFT_PANEL_WIDTH = 120;

    private int selectedTab = 0;
    private MenuTab currentTab;
    private final KillauraTab killauraTab = new KillauraTab();
    private final SpeedTab speedTab = new SpeedTab();
    private final EspTab espTab = new EspTab();

    private record Anchored(AbstractWidget widget, int baseX, int baseY) {}
    private final List<Anchored> anchoredWidgets = new ArrayList<>();

    private float openProgress = 0f;
    private long lastFrameMillis = 0L;

    public CustomMenuScreen() { super(Component.literal("Bludhack")); }

    @Override
    protected void init() {
        super.init();
        anchoredWidgets.clear();
        int x = (this.width - MENU_WIDTH) / 2;
        int y = (this.height - MENU_HEIGHT) / 2;

        killauraTab.init(x, y);
        speedTab.init(x, y);
        espTab.init(x, y);
        updateCurrentTab();

        int buttonY = y + 30;
        int buttonWidth = LEFT_PANEL_WIDTH - 20;

        addAnchored(new MenuButton(x + 10, buttonY, buttonWidth, 20, Component.literal("Killaura"), b -> switchTab(0), selectedTab == 0));
        addAnchored(new MenuButton(x + 10, buttonY + 25, buttonWidth, 20, Component.literal("Speed hack"), b -> switchTab(1), selectedTab == 1));
        addAnchored(new MenuButton(x + 10, buttonY + 50, buttonWidth, 20, Component.literal("Esp"), b -> switchTab(2), selectedTab == 2));

        if (currentTab != null) {
            for (AbstractWidget w : currentTab.getWidgets()) addAnchored(w);
        }
    }

    private void addAnchored(AbstractWidget widget) {
        anchoredWidgets.add(new Anchored(widget, widget.getX(), widget.getY()));
        this.addRenderableWidget(widget);
    }

    private void switchTab(int tab) {
        if (selectedTab == tab) return;
        selectedTab = tab;
        updateCurrentTab();
        this.rebuildWidgets();
    }

    private void updateCurrentTab() {
        currentTab = switch (selectedTab) {
            case 0 -> killauraTab;
            case 1 -> speedTab;
            case 2 -> espTab;
            default -> killauraTab;
        };
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        long now = Util.getMillis();
        float dt = lastFrameMillis == 0L ? 0f : Math.min(0.1f, (now - lastFrameMillis) / 1000f);
        lastFrameMillis = now;
        openProgress = Math.min(1.0f, openProgress + dt * 6f);

        graphics.fill(0, 0, this.width, this.height, withAlpha(0xCC000000, openProgress));

        int x = (this.width - MENU_WIDTH) / 2;
        int y = (this.height - MENU_HEIGHT) / 2;
        int offsetY = Math.round((1.0f - openProgress) * 50f);
        y += offsetY;

        for (Anchored a : anchoredWidgets) a.widget().setY(a.baseY() + offsetY);

        for (int i = 10; i > 0; i--) {
            int alpha = Math.round(45f * openProgress * (11 - i) / 10f);
            graphics.fill(x - i, y - i, x + MENU_WIDTH + i, y + MENU_HEIGHT + i, withAlpha(0xFF3A7BD5, alpha / 255f));
        }

        int top = withAlpha(0xEE000000, openProgress);
        int bottom = withAlpha(0xEE1A1A1A, openProgress);
        graphics.fillGradient(x, y, x + MENU_WIDTH, y + MENU_HEIGHT / 2, top, bottom);
        graphics.fillGradient(x, y + MENU_HEIGHT / 2, x + MENU_WIDTH, y + MENU_HEIGHT, bottom, top);
        graphics.fill(x + LEFT_PANEL_WIDTH, y + 10, x + LEFT_PANEL_WIDTH + 2, y + MENU_HEIGHT - 10, withAlpha(0xFF555555, openProgress));

        if (currentTab != null) {
            currentTab.render(graphics, mouseX, mouseY, partialTick, x + LEFT_PANEL_WIDTH + 10, y + 10, MENU_WIDTH - LEFT_PANEL_WIDTH - 20, MENU_HEIGHT - 20);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private static int withAlpha(int argb, float mul) {
        int a = Math.round(((argb >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, mul)));
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}