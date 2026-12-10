package com.danilo.aura.menu.modules;

import com.danilo.aura.menu.Module;
import com.danilo.aura.menu.Setting;

/** Fundo animado (video em quadros) com som na tela do menu. Aparece como card para ligar/desligar. */
public class VideoBackgroundModule extends Module {
    public final Setting sound = bool("Som", true);
    public final Setting volume = num("Volume", 0f, 1f, 0.6f);
    public final Setting dim = num("Escurecer fundo", 0f, 0.9f, 0.45f);

    public VideoBackgroundModule() {
        super("Fundo do Menu", "Video de fundo com som", true);
    }
}
