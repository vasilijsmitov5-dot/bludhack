package com.example.mymenumod.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.ArrayList;
import java.util.List;

public class SpeedTab implements MenuTab {
    private CapsuleButton speedButton;
    private ArrowButton arrowButton;
    private SpeedSlider speedSlider;
    private final List<AbstractWidget> widgets = new ArrayList<>();
    private float slideProgress = 0.0f;

    @Override
    public void init(int x, int y) {
        widgets.clear();
        speedButton = new CapsuleButton(x + 20, y + 30, 150, 25, Component.literal("SPEEDHACK"), false);
        widgets.add(speedButton);
        arrowButton = new ArrowButton(x + 180, y + 30, 20, 25, btn -> ((ArrowButton)btn).toggle());
        widgets.add(arrowButton);
        speedSlider = new SpeedSlider(x + 20, y + 70, 180, 20, 0.1f, 3.0f, 1.0f);
    }

    @Override
    public List<AbstractWidget> getWidgets() {
        if (arrowButton != null && arrowButton.isOpen()) {
            if (!widgets.contains(speedSlider)) widgets.add(speedSlider);
        } else {
            widgets.remove(speedSlider);
        }
        return widgets;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, int x, int y, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        float targetProgress = (arrowButton != null && arrowButton.isOpen()) ? 1.0f : 0.0f;
        if (slideProgress < targetProgress) slideProgress = Math.min(1.0f, slideProgress + 0.1f);
        else if (slideProgress > targetProgress) slideProgress = Math.max(0.0f, slideProgress - 0.1f);
        speedSlider.setY((int) (y + 70 - 20 + (20 * slideProgress)));

        if (mc.player != null) {
            if (speedButton != null && speedButton.isEnabled()) {
                var speedAttr = mc.player.getAttribute(Attributes.MOVEMENT_SPEED);
                if (speedAttr != null) speedAttr.setBaseValue(speedSlider.getSpeedValue());
            } else {
                var speedAttr = mc.player.getAttribute(Attributes.MOVEMENT_SPEED);
                if (speedAttr != null) speedAttr.setBaseValue(0.1); 
            }
        }
    }
}