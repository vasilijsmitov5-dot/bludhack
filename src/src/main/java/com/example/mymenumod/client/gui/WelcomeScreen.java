package com.example.mymenumod.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public class WelcomeScreen extends Screen {
    private final List<SnowParticle> snowParticles = new ArrayList<>();

    public WelcomeScreen() { super(Component.literal("Bludhack")); }

    @Override
    protected void init() {
        super.init();
        snowParticles.clear();
        for (int i = 0; i < 200; i++) snowParticles.add(new SnowParticle(0, this.width, 0, this.height));

        this.addRenderableWidget(Button.builder(Component.literal("Далее"), button -> {
            Minecraft.getInstance().setScreen(new CustomMenuScreen());
        }).bounds(this.width / 2 - 50, this.height / 2 + 60, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (SnowParticle p : snowParticles) { p.update(); p.render(graphics); }
        graphics.fill(0, 0, this.width, this.height, 0x99000000);
        Minecraft mc = Minecraft.getInstance();
        graphics.drawCenteredString(mc.font, "Bludhack", this.width / 2, 30, 0xFF0000);
        graphics.drawCenteredString(mc.font, "v1.0.0", this.width / 2, 45, 0xAAAAAA);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean shouldPause() { return false; }
}