package com.danilo.aura.menu;

import java.io.IOException;
import java.io.InputStream;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

/**
 * Toca o "video" de fundo: quadros PNG em assets/danilo_aura/textures/gui/bg/f_1.png, f_2.png, ...
 * (gerados pelo converter_video.sh). Sem quadros, desenha so um fundo escuro.
 */
public final class BackgroundVideo {
    public static final int FPS = 15;

    private static int frames = -1;
    private static int w, h;
    private static long startMs;

    private BackgroundVideo() {}

    private static Identifier frame(int i) {
        return new Identifier("danilo_aura", "textures/gui/bg/f_" + i + ".png");
    }

    private static void load() {
        if (frames >= 0) return;
        frames = 0;
        ResourceManager rm = MinecraftClient.getInstance().getResourceManager();
        while (rm.getResource(frame(frames + 1)).isPresent()) frames++;
        if (frames > 0) {
            try (InputStream in = rm.getResource(frame(1)).get().getInputStream();
                 NativeImage img = NativeImage.read(in)) {
                w = img.getWidth();
                h = img.getHeight();
            } catch (IOException e) {
                frames = 0;
            }
        }
    }

    public static void restart() {
        startMs = System.currentTimeMillis();
    }

    public static void draw(DrawContext ctx, int sw, int sh, float dim) {
        load();
        ctx.fill(0, 0, sw, sh, 0xFF0A0A0D);
        if (frames > 0) {
            int i = (int) (((System.currentTimeMillis() - startMs) * FPS / 1000L) % frames) + 1;
            // 1) "cover" bem escurecido: preenche a tela toda (sobra do video vertical)
            float cover = Math.max(sw / (float) w, sh / (float) h);
            int cw = Math.round(w * cover), ch = Math.round(h * cover);
            ctx.drawTexture(frame(i), (sw - cw) / 2, (sh - ch) / 2, cw, ch, 0f, 0f, w, h, w, h);
            ctx.fill(0, 0, sw, sh, 0xBB000000);
            // 2) "contain": o video inteiro, sem cortar, no centro
            float fit = Math.min(sw / (float) w, sh / (float) h);
            int fw = Math.round(w * fit), fh = Math.round(h * fit);
            if (fw < sw - 2 || fh < sh - 2) {
                ctx.drawTexture(frame(i), (sw - fw) / 2, (sh - fh) / 2, fw, fh, 0f, 0f, w, h, w, h);
            }
        }
        ctx.fill(0, 0, sw, sh, ((int) (dim * 255) << 24));
    }
}
