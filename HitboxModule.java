package com.danilo.aura.menu.modules;

import com.danilo.aura.menu.Module;
import com.danilo.aura.menu.Setting;
import com.mojang.blaze3d.systems.RenderSystem;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Desenha a hitbox dos jogadores com espessura de linha configuravel (so visual). */
public class HitboxModule extends Module {
    private final Setting thickness = num("Grossura", 1f, 10f, 4f);
    private final Setting red = num("Vermelho", 0f, 1f, 1f);
    private final Setting green = num("Verde", 0f, 1f, 1f);
    private final Setting blue = num("Azul", 0f, 1f, 1f);
    private final Setting throughWalls = bool("Ver pelas paredes", false);

    public HitboxModule() {
        super("Hitbox", "Hitbox com linha mais grossa", true);
    }

    @Override
    public void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            if (!enabled) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || mc.player == null) return;

            float td = ctx.tickDelta();
            MatrixStack ms = ctx.matrixStack();
            Vec3d cam = ctx.camera().getPos();

            RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
            RenderSystem.lineWidth(thickness.value);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (throughWalls.on()) RenderSystem.disableDepthTest();

            Tessellator tess = Tessellator.getInstance();
            BufferBuilder buf = tess.getBuffer();
            buf.begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);

            ms.push();
            ms.translate(-cam.x, -cam.y, -cam.z);
            boolean any = false;
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof PlayerEntity) || e == mc.player || e.isInvisible()) continue;
                double dx = MathHelper.lerp(td, e.lastRenderX, e.getX()) - e.getX();
                double dy = MathHelper.lerp(td, e.lastRenderY, e.getY()) - e.getY();
                double dz = MathHelper.lerp(td, e.lastRenderZ, e.getZ()) - e.getZ();
                Box box = e.getBoundingBox().offset(dx, dy, dz);
                WorldRenderer.drawBox(ms, buf, box, red.value, green.value, blue.value, 1f);
                any = true;
            }
            ms.pop();

            if (any) {
                tess.draw();
            } else {
                buf.end(); // descarta o buffer vazio
            }

            RenderSystem.lineWidth(1f);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        });
    }
}
