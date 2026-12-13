package com.example.mymenumod.client.gui;

import com.example.mymenumod.client.EspRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public class EspTab implements MenuTab {
    private CapsuleButton espButton;
    private ArrowButton arrowButton;
    private SliderButton playersToggle, passiveToggle, hostileToggle, tracersToggle;
    private SpeedSlider tracerColorSlider;
    private SliderButton blockEspToggle;
    private SpeedSlider blockModeSlider;

    private final List<AbstractWidget> widgets = new ArrayList<>();
    private float slideProgress = 0.0f;

    @Override
    public void init(int x, int y) {
        widgets.clear();
        espButton = new CapsuleButton(x + 20, y + 20, 130, 25, Component.literal("ESP"), false);
        widgets.add(espButton);
        arrowButton = new ArrowButton(x + 160, y + 20, 20, 25, btn -> ((ArrowButton)btn).toggle());
        widgets.add(arrowButton);

        playersToggle = new SliderButton(x + 20, y + 60, 40, 20, Component.literal("Игроки"), true);
        passiveToggle = new SliderButton(x + 20, y + 85, 40, 20, Component.literal("Мирные"), false);
        hostileToggle = new SliderButton(x + 20, y + 110, 40, 20, Component.literal("Враждебные"), true);
        tracersToggle = new SliderButton(x + 20, y + 135, 40, 20, Component.literal("Tracers"), false);
        tracerColorSlider = new SpeedSlider(x + 20, y + 165, 160, 20, 0.0f, 4.0f, 0.0f);
        blockEspToggle = new SliderButton(x + 20, y + 200, 40, 20, Component.literal("Block ESP"), false);
        blockModeSlider = new SpeedSlider(x + 20, y + 230, 160, 20, 0.0f, 3.0f, 0.0f);
    }

    @Override
    public List<AbstractWidget> getWidgets() {
        if (arrowButton != null && arrowButton.isOpen()) {
            if (!widgets.contains(playersToggle)) widgets.add(playersToggle);
            if (!widgets.contains(passiveToggle)) widgets.add(passiveToggle);
            if (!widgets.contains(hostileToggle)) widgets.add(hostileToggle);
            if (!widgets.contains(tracersToggle)) widgets.add(tracersToggle);
            if (!widgets.contains(tracerColorSlider)) widgets.add(tracerColorSlider);
            if (!widgets.contains(blockEspToggle)) widgets.add(blockEspToggle);
            if (!widgets.contains(blockModeSlider)) widgets.add(blockModeSlider);
        } else {
            widgets.remove(playersToggle);
            widgets.remove(passiveToggle);
            widgets.remove(hostileToggle);
            widgets.remove(tracersToggle);
            widgets.remove(tracerColorSlider);
            widgets.remove(blockEspToggle);
            widgets.remove(blockModeSlider);
        }
        return widgets;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, int x, int y, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        float targetProgress = (arrowButton != null && arrowButton.isOpen()) ? 1.0f : 0.0f;
        if (slideProgress < targetProgress) slideProgress = Math.min(1.0f, slideProgress + 0.1f);
        else if (slideProgress > targetProgress) slideProgress = Math.max(0.0f, slideProgress - 0.1f);
        
        playersToggle.setY((int) (y + 60 - 20 + (20 * slideProgress)));
        passiveToggle.setY((int) (y + 85 - 20 + (20 * slideProgress)));
        hostileToggle.setY((int) (y + 110 - 20 + (20 * slideProgress)));
        tracersToggle.setY((int) (y + 135 - 20 + (20 * slideProgress)));
        tracerColorSlider.setY((int) (y + 165 - 20 + (20 * slideProgress)));
        blockEspToggle.setY((int) (y + 200 - 20 + (20 * slideProgress)));
        blockModeSlider.setY((int) (y + 230 - 20 + (20 * slideProgress)));

        EspRenderer.espEnabled = espButton != null && espButton.isEnabled();
        if (EspRenderer.espEnabled) {
            EspRenderer.showPlayers = playersToggle.isEnabled();
            EspRenderer.showPassive = passiveToggle.isEnabled();
            EspRenderer.showHostile = hostileToggle.isEnabled();
            EspRenderer.tracersEnabled = tracersToggle.isEnabled();
            EspRenderer.tracerColor = (int) tracerColorSlider.getSpeedValue();
            EspRenderer.blockEspEnabled = blockEspToggle.isEnabled();
            EspRenderer.blockEspMode = (int) blockModeSlider.getSpeedValue();
        }
    }
}