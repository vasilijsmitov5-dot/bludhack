package com.example.mymenumod.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class KillauraTab implements MenuTab {
    private CapsuleButton killauraButton;
    private ArrowButton killauraArrow;
    private SpeedSlider rangeSlider;
    private SliderButton wallHitButton;
    private SpeedSlider angleSlider;
    
    private CapsuleButton triggerButton;
    private ArrowButton triggerArrow;
    private SpeedSlider triggerDelaySlider;

    private final List<AbstractWidget> widgets = new ArrayList<>();
    private float killauraSlideProgress = 0.0f;
    private float triggerSlideProgress = 0.0f;
    private int killauraCooldown = 0;
    private int triggerCooldown = 0;

    @Override
    public void init(int x, int y) {
        widgets.clear();
        killauraButton = new CapsuleButton(x + 20, y + 20, 130, 25, Component.literal("KILLAURA"), false);
        widgets.add(killauraButton);
        killauraArrow = new ArrowButton(x + 160, y + 20, 20, 25, btn -> ((ArrowButton)btn).toggle());
        widgets.add(killauraArrow);
        rangeSlider = new SpeedSlider(x + 20, y + 60, 160, 20, 1.0f, 10.0f, 3.0f);
        wallHitButton = new SliderButton(x + 20, y + 90, 40, 20, Component.literal("Сквозь стены"), false);
        angleSlider = new SpeedSlider(x + 20, y + 120, 160, 20, 1.0f, 360.0f, 90.0f);

        triggerButton = new CapsuleButton(x + 20, y + 170, 130, 25, Component.literal("TRIGGERBOT"), false);
        widgets.add(triggerButton);
        triggerArrow = new ArrowButton(x + 160, y + 170, 20, 25, btn -> ((ArrowButton)btn).toggle());
        widgets.add(triggerArrow);
        triggerDelaySlider = new SpeedSlider(x + 20, y + 210, 160, 20, 1.0f, 10.0f, 3.0f);
    }

    @Override
    public List<AbstractWidget> getWidgets() {
        if (killauraArrow != null && killauraArrow.isOpen()) {
            if (!widgets.contains(rangeSlider)) widgets.add(rangeSlider);
            if (!widgets.contains(wallHitButton)) widgets.add(wallHitButton);
            if (!widgets.contains(angleSlider)) widgets.add(angleSlider);
        } else {
            widgets.remove(rangeSlider);
            widgets.remove(wallHitButton);
            widgets.remove(angleSlider);
        }
        if (triggerArrow != null && triggerArrow.isOpen()) {
            if (!widgets.contains(triggerDelaySlider)) widgets.add(triggerDelaySlider);
        } else {
            widgets.remove(triggerDelaySlider);
        }
        return widgets;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, int x, int y, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        float targetKillaura = (killauraArrow != null && killauraArrow.isOpen()) ? 1.0f : 0.0f;
        if (killauraSlideProgress < targetKillaura) killauraSlideProgress = Math.min(1.0f, killauraSlideProgress + 0.1f);
        else if (killauraSlideProgress > targetKillaura) killauraSlideProgress = Math.max(0.0f, killauraSlideProgress - 0.1f);
        
        rangeSlider.setY((int) (y + 60 - 20 + (20 * killauraSlideProgress)));
        wallHitButton.setY((int) (y + 90 - 20 + (20 * killauraSlideProgress)));
        angleSlider.setY((int) (y + 120 - 20 + (20 * killauraSlideProgress)));

        float targetTrigger = (triggerArrow != null && triggerArrow.isOpen()) ? 1.0f : 0.0f;
        if (triggerSlideProgress < targetTrigger) triggerSlideProgress = Math.min(1.0f, triggerSlideProgress + 0.1f);
        else if (triggerSlideProgress > targetTrigger) triggerSlideProgress = Math.max(0.0f, triggerSlideProgress - 0.1f);
        
        triggerDelaySlider.setY((int) (y + 210 - 20 + (20 * triggerSlideProgress)));

        if (killauraButton != null && killauraButton.isEnabled() && mc.player != null && mc.level != null) {
            if (killauraCooldown > 0) killauraCooldown--;
            else {
                double range = rangeSlider.getSpeedValue();
                boolean hitThroughWalls = wallHitButton.isEnabled();
                double maxAngle = angleSlider.getSpeedValue();
                Entity target = null;
                double closestAngle = 999;

                for (Entity entity : mc.level.getEntities(mc.player, mc.player.getBoundingBox().inflate(range))) {
                    if (entity instanceof LivingEntity && entity != mc.player) {
                        if (entity instanceof Player && ((Player) entity).isCreative()) continue;
                        if (!hitThroughWalls && !mc.player.hasLineOfSight(entity)) continue;
                        Vec3 lookVec = mc.player.getLookAngle();
                        Vec3 toEntity = entity.position().subtract(mc.player.position()).normalize();
                        double angle = Math.toDegrees(Math.acos(lookVec.dot(toEntity)));
                        if (angle <= maxAngle && angle < closestAngle) {
                            closestAngle = angle;
                            target = entity;
                        }
                    }
                }
                if (target != null) {
                    mc.player.attack(target);
                    mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                    killauraCooldown = 5 + (int)(Math.random() * 5);
                }
            }
        }

        if (triggerButton != null && triggerButton.isEnabled() && mc.player != null && mc.level != null) {
            if (triggerCooldown > 0) triggerCooldown--;
            else {
                int delay = (int) triggerDelaySlider.getSpeedValue();
                if (mc.hitResult instanceof EntityHitResult hitResult) {
                    Entity target = hitResult.getEntity();
                    if (target instanceof LivingEntity) {
                        mc.player.attack(target);
                        mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                        triggerCooldown = delay;
                    }
                }
            }
        }
    }
}