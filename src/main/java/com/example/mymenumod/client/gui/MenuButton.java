package com.example.mymenumod.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class MenuButton extends Button {
    private final boolean isSelected;

    public MenuButton(int x, int y, int width, int height, Component message, OnPress onPress, boolean isSelected) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.isSelected = isSelected;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int bgColor = this.isSelected ? 0x44FFFFFF : (this.isHovered() ? 0x22FFFFFF : 0x00000000);
        graphics.fill(getX(), getY(), getX() + width, getY() + height, bgColor);
        graphics.drawCenteredString(Minecraft.getInstance().font, getMessage(), getX() + width / 2, getY() + (height - 8) / 2, this.isSelected ? 0x55FF55 : 0xFFFFFF);
    }
}