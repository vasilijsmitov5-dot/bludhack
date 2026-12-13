package com.example.mymenumod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class EspRenderer {
    public static boolean espEnabled = false;
    public static boolean showPlayers = true;
    public static boolean showPassive = false;
    public static boolean showHostile = true;
    public static boolean tracersEnabled = false;
    public static int tracerColor = 0; 
    public static boolean blockEspEnabled = false;
    public static int blockEspMode = 0;

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(EspRenderer::renderESP);
    }

    private static void renderESP(WorldRenderContext context) {
        if (!espEnabled && !blockEspEnabled) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        PoseStack matrices = context.matrixStack();
        Vec3 cameraPos = context.camera().getPosition();
        if (matrices == null) return;

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.lineWidth(2.0f);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

        int tr = 255, tg = 0, tb = 0;
        switch (tracerColor) {
            case 1 -> { tr = 150; tg = 0; tb = 255; }
            case 2 -> { tr = 0; tg = 0; tb = 255; }
            case 3 -> { tr = 0; tg = 0; tb = 0; }
            case 4 -> { tr = 255; tg = 255; tb = 255; }
        }

        if (espEnabled) {
            for (Entity entity : mc.level.entitiesForRendering()) {
                if (entity == mc.player || !(entity instanceof LivingEntity)) continue;
                boolean isPlayer = entity instanceof Player;
                boolean isHostile = entity instanceof Monster;
                boolean isPassive = !isPlayer && !isHostile;
                if (isPlayer && !showPlayers) continue;
                if (isHostile && !showHostile) continue;
                if (isPassive && !showPassive) continue;

                AABB box = entity.getBoundingBox().inflate(0.1);
                int r = isPlayer ? 255 : 255;
                int g = isPlayer ? 0 : 165;
                drawBox(buffer, matrices.last().pose(), box, cameraPos, r, g, 0);

                if (tracersEnabled) {
                    Vec3 playerPos = mc.player.getEyePosition(context.tickDelta());
                    float px = (float) (playerPos.x - cameraPos.x);
                    float py = (float) (playerPos.y - cameraPos.y);
                    float pz = (float) (playerPos.z - cameraPos.z);
                    float tx = (float) (entity.getX() - cameraPos.x);
                    float ty = (float) (entity.getY() + entity.getBbHeight() / 2 - cameraPos.y);
                    float tz = (float) (entity.getZ() - cameraPos.z);
                    buffer.addVertex(matrices.last().pose(), px, py - 0.5f, pz).setColor(tr, tg, tb, 255);
                    buffer.addVertex(matrices.last().pose(), tx, ty, tz).setColor(tr, tg, tb, 255);
                }
            }
        }

        if (blockEspEnabled) {
            int radius = 30; 
            BlockPos playerPos = mc.player.blockPosition();
            for (int x = -radius; x <= radius; x++) {
                for (int y = -radius; y <= radius; y++) {
                    for (int z = -radius; z <= radius; z++) {
                        BlockPos pos = playerPos.offset(x, y, z);
                        BlockState state = mc.level.getBlockState(pos);
                        if (isTargetBlock(state)) {
                            AABB box = new AABB(pos).inflate(0.05);
                            drawBox(buffer, matrices.last().pose(), box, cameraPos, 0, 255, 0);
                        }
                    }
                }
            }
        }

        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static boolean isTargetBlock(BlockState state) {
        if (blockEspMode == 0) return state.is(Blocks.CHEST) || state.is(Blocks.ENDER_CHEST) || state.is(Blocks.BARREL);
        else if (blockEspMode == 1) return state.is(Blocks.FURNACE) || state.is(Blocks.BLAST_FURNACE) || state.is(Blocks.SMOKER) || state.is(Blocks.SHULKER_BOX) || state.is(Blocks.CRAFTING_TABLE);
        else if (blockEspMode == 2) return state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE) || state.is(Blocks.ANCIENT_DEBRIS) || state.is(Blocks.EMERALD_ORE);
        else if (blockEspMode == 3) return state.is(Blocks.RED_BED) || state.is(Blocks.OAK_DOOR) || state.is(Blocks.IRON_DOOR) || state.is(Blocks.ANVIL);
        return false;
    }

    private static void drawBox(BufferBuilder buffer, Matrix4f matrix, AABB box, Vec3 cameraPos, int r, int g, int b) {
        float x1 = (float) (box.minX - cameraPos.x);
        float y1 = (float) (box.minY - cameraPos.y);
        float z1 = (float) (box.minZ - cameraPos.z);
        float x2 = (float) (box.maxX - cameraPos.x);
        float y2 = (float) (box.maxY - cameraPos.y);
        float z2 = (float) (box.maxZ - cameraPos.z);
        int a = 255;
        buffer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a); buffer.addVertex(matrix, x2, y1, z1).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2, y1, z1).setColor(r, g, b, a); buffer.addVertex(matrix, x2, y1, z2).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2, y1, z2).setColor(r, g, b, a); buffer.addVertex(matrix, x1, y1, z2).setColor(r, g, b, a);
        buffer.addVertex(matrix, x1, y1, z2).setColor(r, g, b, a); buffer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);
        buffer.addVertex(matrix, x1, y2, z1).setColor(r, g, b, a); buffer.addVertex(matrix, x2, y2, z1).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2, y2, z1).setColor(r, g, b, a); buffer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a); buffer.addVertex(matrix, x1, y2, z2).setColor(r, g, b, a);
        buffer.addVertex(matrix, x1, y2, z2).setColor(r, g, b, a); buffer.addVertex(matrix, x1, y2, z1).setColor(r, g, b, a);
        buffer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a); buffer.addVertex(matrix, x1, y2, z1).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2, y1, z1).setColor(r, g, b, a); buffer.addVertex(matrix, x2, y2, z1).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2, y1, z2).setColor(r, g, b, a); buffer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a);
        buffer.addVertex(matrix, x1, y1, z2).setColor(r, g, b, a); buffer.addVertex(matrix, x1, y2, z2).setColor(r, g, b, a);
    }
}