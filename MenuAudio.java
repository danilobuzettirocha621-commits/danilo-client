package com.danilo.aura.menu;

import com.danilo.aura.menu.modules.VideoBackgroundModule;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

/** Musica/som do menu em loop (assets/danilo_aura/sounds/menu_music.ogg). */
public final class MenuAudio {
    public static final Identifier ID = new Identifier("danilo_aura", "menu_music");
    public static final SoundEvent MENU_MUSIC = SoundEvent.of(ID);

    private static LoopingSound current;

    private MenuAudio() {}

    static void register() {
        Registry.register(Registries.SOUND_EVENT, ID, MENU_MUSIC);
    }

    private static boolean available(MinecraftClient mc) {
        return mc.getResourceManager().getResource(new Identifier("danilo_aura", "sounds/menu_music.ogg")).isPresent();
    }

    /** Garante que o som toca (se estiver ligado e o arquivo existir). */
    public static void ensure() {
        MinecraftClient mc = MinecraftClient.getInstance();
        VideoBackgroundModule v = Modules.VIDEO;
        if (!v.enabled || !v.sound.on() || !available(mc)) {
            stop();
            return;
        }
        if (current != null && mc.getSoundManager().isPlaying(current)) return;
        current = new LoopingSound(v.volume.value);
        mc.getSoundManager().play(current);
    }

    public static void stop() {
        if (current != null) {
            MinecraftClient.getInstance().getSoundManager().stop(current);
            current = null;
        }
    }

    public static void restart() {
        stop();
        ensure();
    }

    private static class LoopingSound extends AbstractSoundInstance {
        LoopingSound(float vol) {
            super(MENU_MUSIC, SoundCategory.MASTER, Random.create());
            this.repeat = true;
            this.repeatDelay = 0;
            this.volume = vol;
            this.relative = true;
            this.attenuationType = SoundInstance.AttenuationType.NONE;
        }
    }
}
