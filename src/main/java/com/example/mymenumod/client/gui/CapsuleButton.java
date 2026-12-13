package com.example.mymenumod.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class CapsuleButton extends AbstractWidget {
    private boolean enabled;
    private final Component label;

    public CapsuleButton(int x, int y, int width, int height, Component label, boolean initialState) {
        super(x, y, width, height, label);
        this.label = label;
        this.enabled = initialState;
    }

    public boolean isEnabled() { return enabled; }

    @Override
    public void onClick(double mouseX, double mouseY) { this.enabled = !this.enabled; }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int bgColor = 0xFF000000; 
        int borderColor = 0xFF555555; 

        graphics.fill(getX() + height / 2, getY(), getX() + width - height / 2, getY() + height, bgColor);
        graphics.fill(getX(), getY() + height / 2, getX() + width, getY() + height - height / 2, bgColor);
        drawCircle(graphics, getX(), getY(), height, bgColor);
        drawCircle(graphics, getX() + width - height, getY(), height, bgColor);
        drawCircleBorder(graphics, getX(), getY(), height, borderColor);
        drawCircleBorder(graphics, getX() + width - height, getY(), height, borderColor);
        
        Minecraft mc = Minecraft.getInstance();
        graphics.drawCenteredString(mc.font, label, getX() + width / 2, getY() + (height - 8) / 2, this.enabled ? 0x55FF55 : 0xAAAAAA);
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

    private void drawCircleBorder(GuiGraphics graphics, int x, int y, int size, int color) {
        int radius = size / 2;
        int centerX = x + radius;
        int centerY = y + radius;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int dx = i - radius, dy = j - radius;
                if (dx * dx + dy * dy <= radius * radius && dx * dx + dy * dy >= (radius - 1) * (radius - 1)) graphics.fill(centerX + dx, centerY + dy, centerX + dx + 1, centerY + dy + 1, color);
            }
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}
}