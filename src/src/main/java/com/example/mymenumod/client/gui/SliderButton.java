package com.example.mymenumod.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class SliderButton extends AbstractWidget {
    private boolean enabled;
    private final Component label;
    private float animationProgress = 0.0f;

    public SliderButton(int x, int y, int width, int height, Component label, boolean initialState) {
        super(x, y, width, height, label);
        this.label = label;
        this.enabled = initialState;
        this.animationProgress = initialState ? 1.0f : 0.0f;
    }

    public boolean isEnabled() { return enabled; }

    @Override
    public void onClick(double mouseX, double mouseY) { this.enabled = !this.enabled; }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float targetProgress = this.enabled ? 1.0f : 0.0f;
        if (animationProgress < targetProgress) animationProgress = Math.min(1.0f, animationProgress + 0.1f);
        else if (animationProgress > targetProgress) animationProgress = Math.max(0.0f, animationProgress - 0.1f);

        int bgColor = this.enabled ? 0xFF2E7D32 : 0xFF333333;
        int circleColor = 0xFFFFFFFF;

        drawRoundedRect(graphics, getX(), getY(), width, height, bgColor);
        int circleSize = height - 6;
        int circleY = getY() + 3;
        int startX = getX() + 3;
        int endX = getX() + width - circleSize - 3;
        int circleX = (int) (startX + (endX - startX) * animationProgress);
        drawCircle(graphics, circleX, circleY, circleSize, circleColor);

        Minecraft mc = Minecraft.getInstance();
        graphics.drawString(mc.font, label, getX() - mc.font.width(label) - 10, getY() + (height - 8) / 2, this.enabled ? 0x55FF55 : 0xAAAAAA, false);
    }

    private void drawRoundedRect(GuiGraphics graphics, int x, int y, int width, int height, int bgColor) {
        int radius = height / 2;
        graphics.fill(x + radius, y, x + width - radius, y + height, bgColor);
        graphics.fill(x, y + radius, x + width, y + height - radius, bgColor);
        drawCircle(graphics, x, y, height, bgColor);
        drawCircle(graphics, x + width - height, y, height, bgColor);
    }

    private void drawCircle(GuiGraphics graphics, int x, int y, int size, int color) {
        int radius = size / 2;
        int centerX = x + radius;
        int centerY = y + radius;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int dx = i - radius, dy = j - radius;
                if (dx * dx + dy * dy <= radius * radius) graphics.fill(centerX + dx, centerY + dy, centerX + dx + 1, centerY + dy + 1, color);
            }
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}
}