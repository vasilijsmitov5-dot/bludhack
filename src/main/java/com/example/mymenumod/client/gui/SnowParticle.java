package com.example.mymenumod.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import java.util.Random;

public class SnowParticle {
    private float x, y;
    private float speedY, speedX, size;
    private int alpha;
    private final int minX, maxX, minY, maxY;
    private float swayAngle;

    public SnowParticle(int minX, int maxX, int minY, int maxY) {
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
        Random rand = new Random();
        this.x = minX + rand.nextInt(Math.max(1, maxX - minX));
        this.y = minY + rand.nextInt(Math.max(1, maxY - minY));
        this.speedY = 0.3f + rand.nextFloat() * 0.7f; 
        this.speedX = (rand.nextFloat() - 0.5f) * 0.2f; 
        this.size = 0.8f + rand.nextFloat() * 1.2f; 
        this.alpha = 80 + rand.nextInt(120); 
        this.swayAngle = rand.nextFloat() * 6.28f;
    }

    public void update() {
        y += speedY;
        swayAngle += 0.05f;
        x += speedX + (float)Math.sin(swayAngle) * 0.1f;
        if (y > maxY) {
            y = minY;
            x = minX + new Random().nextInt(Math.max(1, maxX - minX));
        }
        if (x < minX) x = maxX;
        if (x > maxX) x = minX;
    }

    public void render(GuiGraphics graphics) {
        int glowColor = (alpha / 2 << 24) | 0xBBCCFF; 
        int mainColor = (alpha << 24) | 0xFFFFFF;     
        graphics.fill((int)(x - size), (int)(y - size), (int)(x + size), (int)(y + size), glowColor);
        graphics.fill((int)x, (int)y, (int)(x + size), (int)(y + size), mainColor);
    }
}