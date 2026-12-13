package com.example.mymenumod.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class ArrowButton extends Button {
    private boolean isOpen = false;

    public ArrowButton(int x, int y, int width, int height, OnPress onPress) {
        super(x, y, width, height, Component.literal("▼"), onPress, DEFAULT_NARRATION);
    }

    public boolean isOpen() { return isOpen; }

    public void toggle() {
        this.isOpen = !this.isOpen;
        this.setMessage(Component.literal(isOpen ? "▲" : "▼"));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int bgColor = this.isHovered() ? 0xFF555555 : 0xFF333333;
        graphics.fill(getX(), getY(), getX() + width, getY() + height, bgColor);
        graphics.drawCenteredString(Minecraft.getInstance().font, getMessage(), getX() + width / 2, getY() + (height - 8) / 2, 0xFFFFFF);
    }
}