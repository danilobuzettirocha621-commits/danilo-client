package com.danilo.aura.menu.modules;

import com.danilo.aura.menu.Module;
import com.danilo.aura.menu.Setting;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;

/** Cosmetico: rastro de chamas azuis nos pes quando voce se move. */
public class TrailModule extends Module {
    private final Setting density = num("Densidade", 1f, 6f, 2f);

    public TrailModule() {
        super("Rastro", "Rastro de fogo azul nos pes", false);
    }

    @Override
    public void tick(MinecraftClient mc) {
        double vx = mc.player.getX() - mc.player.prevX;
        double vz = mc.player.getZ() - mc.player.prevZ;
        if (vx * vx + vz * vz < 0.0004) return;
        var rnd = mc.player.getRandom();
        for (int i = 0; i < (int) density.value; i++) {
            mc.world.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    mc.player.getX() + (rnd.nextDouble() - 0.5) * 0.4,
                    mc.player.getY() + 0.05,
                    mc.player.getZ() + (rnd.nextDouble() - 0.5) * 0.4,
                    0, 0.01, 0);
        }
    }
}
