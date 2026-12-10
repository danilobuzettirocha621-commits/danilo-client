package com.danilo.aura.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/** Tela de configurações de um módulo (engrenagem do card). */
public class ModuleSettingsScreen extends Screen {
    private final Screen parent;
    private final Module module;

    public ModuleSettingsScreen(Screen parent, Module module) {
        super(Text.literal(module.name));
        this.parent = parent;
        this.module = module;
    }

    @Override
    protected void init() {
        int w = 200, x = (width - w) / 2;
        int y = height / 2 - (module.settings.size() * 24) / 2;

        for (Setting s : module.settings) {
            if (s.isBool) {
                addDrawableChild(ButtonWidget.builder(label(s), b -> {
                    s.value = s.on() ? 0 : 1;
                    b.setMessage(label(s));
                }).dimensions(x, y, w, 20).build());
            } else {
                addDrawableChild(new NumberSlider(x, y, w, 20, s));
            }
            y += 24;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Voltar"), b -> close())
                .dimensions(x, y + 8, w, 20).build());
    }

    private static Text label(Setting s) {
        return Text.literal(s.name + ": " + (s.on() ? "Ligado" : "Desligado"));
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx);
        ctx.drawCenteredTextWithShadow(textRenderer, module.name, width / 2, height / 2 - module.settings.size() * 12 - 24, 0xFFFF7A12);
        super.render(ctx, mx, my, delta);
    }

    @Override
    public void close() {
        Config.save();
        if (module == Modules.VIDEO) MenuAudio.restart();
        client.setScreen(parent);
    }

    private static class NumberSlider extends SliderWidget {
        private final Setting s;

        NumberSlider(int x, int y, int w, int h, Setting s) {
            super(x, y, w, h, Text.empty(), (s.value - s.min) / (s.max - s.min));
            this.s = s;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(s.name + ": " + String.format("%.2f", s.value)));
        }

        @Override
        protected void applyValue() {
            s.value = (float) (s.min + (s.max - s.min) * value);
        }
    }
}
