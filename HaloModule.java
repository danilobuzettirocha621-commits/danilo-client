package com.danilo.aura.menu.modules;

import com.danilo.aura.menu.Module;
import com.danilo.aura.menu.Setting;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;

/** Cosmetico: aureola de particulas girando acima da sua cabeca (visivel na 3a pessoa). */
public class HaloModule extends Module {
    private final Setting radius = num("Raio", 0.2f, 0.8f, 0.4f);
    private final Setting height = num("Altura", 0f, 1f, 0.35f);
    private final Setting speed = num("Velocidade", 0.5f, 5f, 2f);
    private double angle = 0;

    public HaloModule() {
        super("Aureola", "Aureola de particulas na cabeca", false);
    }

    @Override
    public void tick(MinecraftClient mc) {
        angle += speed.value * 0.15;
        for (int i = 0; i < 3; i++) {
            double a = angle + i * (Math.PI * 2 / 3);
            double x = mc.player.getX() + Math.cos(a) * radius.value;
            double z = mc.player.getZ() + Math.sin(a) * radius.value;
            double y = mc.player.getY() + mc.player.getHeight() + height.value;
            mc.world.addParticle(ParticleTypes.END_ROD, x, y, z, 0, 0, 0);
        }
    }
}
