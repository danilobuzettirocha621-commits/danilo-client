package com.danilo.aura.menu.modules;

import com.danilo.aura.menu.Module;
import com.danilo.aura.menu.Setting;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

/** Mostra uma barrinha com o número da vida do jogador que você está mirando (fica 3s após tirar a mira). */
public class HealthBarModule extends Module {
    private final Setting scale = num("Tamanho", 0.5f, 2.5f, 1.0f);
    private final Setting offsetY = num("Posicao Y", -100f, 150f, 30f);
    private final Setting offsetX = num("Posicao X", -150f, 150f, 0f);

    private LivingEntity last;
    private long lastSeen;

    public HealthBarModule() {
        super("Vida do Alvo", "Barra com a vida de quem voce mira", true);
    }

    @Override
    public void init() {
        HudRenderCallback.EVENT.register(this::render);
    }

    private void render(DrawContext ctx, float tickDelta) {
        if (!enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        Entity target = mc.targetedEntity;
        long now = System.currentTimeMillis();
        if (target instanceof LivingEntity le && le != mc.player) {
            last = le;
            lastSeen = now;
        }
        if (last == null || !last.isAlive() || now - lastSeen > 3000) return;

        float hp = last.getHealth();
        float max = Math.max(1f, last.getMaxHealth());
        float abs = last.getAbsorptionAmount();
        float frac = Math.max(0f, Math.min(1f, hp / max));

        int barW = 100, barH = 9;
        int cx = ctx.getScaledWindowWidth() / 2 + (int) offsetX.value;
        int cy = ctx.getScaledWindowHeight() / 2 + (int) offsetY.value;

        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx, cy, 0);
        ctx.getMatrices().scale(scale.value, scale.value, 1f);

        int x = -barW / 2;
        String name = last.getName().getString();
        ctx.drawCenteredTextWithShadow(mc.textRenderer, name, 0, -11, 0xFFFFFFFF);

        ctx.fill(x - 1, -1, x + barW + 1, barH + 1, 0xCC000000);
        ctx.fill(x, 0, x + barW, barH, 0xFF2A2A2E);
        ctx.fill(x, 0, x + (int) (barW * frac), barH, color(frac));

        String txt = String.format("%.1f", hp) + (abs > 0 ? " +" + String.format("%.0f", abs) : "");
        ctx.drawCenteredTextWithShadow(mc.textRenderer, txt, 0, 1, 0xFFFFFFFF);

        ctx.getMatrices().pop();
    }

    /** Verde -> amarelo -> vermelho conforme a vida cai. */
    private static int color(float f) {
        int r, g;
        if (f > 0.5f) {
            r = (int) (255 * (1f - f) * 2);
            g = 220;
        } else {
            r = 235;
            g = (int) (220 * f * 2);
        }
        return 0xFF000000 | (r << 16) | (g << 8) | 0x20;
    }
}
