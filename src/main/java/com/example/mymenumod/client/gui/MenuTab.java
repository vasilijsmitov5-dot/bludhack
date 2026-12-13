package com.example.mymenumod.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import java.util.List;

public interface MenuTab {
    void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, int x, int y, int width, int height);
    void init(int x, int y);
    List<AbstractWidget> getWidgets(); 
}