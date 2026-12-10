package com.danilo.aura.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Menu principal estilo Lunar: cards com botão Enabled/Disabled e engrenagem de configurações. */
public class ModMenuScreen extends Screen {
    private static final int CARD_W = 140, CARD_H = 70, GAP = 8, COLS = 3;
    private static final int GREEN = 0xFF86D12A, GRAY = 0xFF2A2A2E, ORANGE = 0xFFFF7A12;

    private int panelX, panelY, panelW, panelH;
    private double scroll = 0;

    public ModMenuScreen() {
        super(Text.literal("Danilo Aura"));
    }

    @Override
    protected void init() {
        panelW = COLS * CARD_W + (COLS + 1) * GAP;
        panelH = Math.min(height - 40, 300);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        BackgroundVideo.restart();
        MenuAudio.ensure();
    }

    @Override
    public void close() {
        MenuAudio.stop();
        super.close();
    }

    private int cardX(int i) { return panelX + GAP + (i % COLS) * (CARD_W + GAP); }
    private int cardY(int i) { return panelY + 34 + (i / COLS) * (CARD_H + GAP) - (int) scroll; }

    private int maxScroll() {
        int rows = (Modules.ALL.size() + COLS - 1) / COLS;
        int content = rows * (CARD_H + GAP);
        return Math.max(0, content - (panelH - 40));
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        if (Modules.VIDEO.enabled) {
            BackgroundVideo.draw(ctx, width, height, Modules.VIDEO.dim.value);
        } else {
            renderBackground(ctx);
        }

        // painel
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xEE111114);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 26, 0xFF18181C);
        ctx.drawTextWithShadow(textRenderer, "DANILO AURA BOXPVP", panelX + 10, panelY + 9, ORANGE);
        // botao rapido de som
        boolean snd = Modules.VIDEO.sound.on();
        int sx = panelX + panelW - 78, sy = panelY + 5;
        ctx.fill(sx, sy, sx + 70, sy + 16, snd ? GREEN : GRAY);
        ctx.drawCenteredTextWithShadow(textRenderer, snd ? "Som: ON" : "Som: OFF", sx + 35, sy + 4,
                snd ? 0xFF000000 : 0xFF999999);

        ctx.enableScissor(panelX, panelY + 28, panelX + panelW, panelY + panelH - 2);
        for (int i = 0; i < Modules.ALL.size(); i++) {
            Module m = Modules.ALL.get(i);
            int x = cardX(i), y = cardY(i);
            ctx.fill(x, y, x + CARD_W, y + CARD_H, 0xFF1A1A1F);
            ctx.drawTextWithShadow(textRenderer, m.name, x + 8, y + 7, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, trim(m.description, CARD_W - 16), x + 8, y + 20, 0xFF8A8A92);

            // engrenagem (botão de config)
            int gx = x + 8, gy = y + CARD_H - 22;
            boolean overGear = inside(mx, my, gx, gy, 18, 16);
            ctx.fill(gx, gy, gx + 18, gy + 16, overGear ? 0xFF3A3A40 : GRAY);
            ctx.drawCenteredTextWithShadow(textRenderer, "*", gx + 9, gy + 4, 0xFFCCCCCC);

            // Enabled / Disabled
            int bx = x + 32, by = y + CARD_H - 22, bw = CARD_W - 40;
            ctx.fill(bx, by, bx + bw, by + 16, m.enabled ? GREEN : GRAY);
            ctx.drawCenteredTextWithShadow(textRenderer, m.enabled ? "Enabled" : "Disabled",
                    bx + bw / 2, by + 4, m.enabled ? 0xFF000000 : 0xFF999999);
        }
        ctx.disableScissor();

        super.render(ctx, mx, my, delta);
    }

    private String trim(String s, int maxPx) {
        if (textRenderer.getWidth(s) <= maxPx) return s;
        while (s.length() > 1 && textRenderer.getWidth(s + "...") > maxPx) s = s.substring(0, s.length() - 1);
        return s + "...";
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inside(mx, my, panelX + panelW - 78, panelY + 5, 70, 16)) {
            Modules.VIDEO.sound.value = Modules.VIDEO.sound.on() ? 0 : 1;
            Config.save();
            MenuAudio.restart();
            return true;
        }
        if (my > panelY + 28 && my < panelY + panelH - 2) {
            for (int i = 0; i < Modules.ALL.size(); i++) {
                Module m = Modules.ALL.get(i);
                int x = cardX(i), y = cardY(i);
                if (inside(mx, my, x + 8, y + CARD_H - 22, 18, 16)) {
                    client.setScreen(new ModuleSettingsScreen(this, m));
                    return true;
                }
                if (inside(mx, my, x + 32, y + CARD_H - 22, CARD_W - 40, 16)) {
                    m.enabled = !m.enabled;
                    Config.save();
                    if (m == Modules.VIDEO) MenuAudio.restart();
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - amount * 16));
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
