package com.danilo.aura.menu.modules;

import com.danilo.aura.menu.Module;
import com.danilo.aura.menu.Setting;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;

/** Cosmetico: brilhos de encantamento ao redor do corpo. */
public class SparklesModule extends Module {
    private final Setting amount = num("Quantidade", 1f, 8f, 3f);

    public SparklesModule() {
        super("Brilhos", "Brilhos magicos ao redor do corpo", false);
    }

    @Override
    public void tick(MinecraftClient mc) {
        var rnd = mc.player.getRandom();
        for (int i = 0; i < (int) amount.value; i++) {
            mc.world.addParticle(ParticleTypes.ENCHANT,
                    mc.player.getX() + (rnd.nextDouble() - 0.5) * 1.2,
                    mc.player.getY() + rnd.nextDouble() * 1.8,
                    mc.player.getZ() + (rnd.nextDouble() - 0.5) * 1.2,
                    0, 0.05, 0);
        }
    }
}
