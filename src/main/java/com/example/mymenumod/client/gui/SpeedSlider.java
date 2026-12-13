package com.example.mymenumod.client.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

public class SpeedSlider extends AbstractSliderButton {
    private final float minValue;
    private final float maxValue;

    public SpeedSlider(int x, int y, int width, int height, float minValue, float maxValue, float initialValue) {
        super(x, y, width, height, Component.empty(), (initialValue - minValue) / (maxValue - minValue));
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.updateMessage();
    }

    public float getSpeedValue() { return minValue + (float)(this.value * (maxValue - minValue)); }

    @Override
    protected void updateMessage() { this.setMessage(Component.literal("Скорость: " + String.format("%.1f", getSpeedValue()))); }

    @Override
    protected void applyValue() {}
}