package com.danilo.aura.menu;

import java.util.List;

import com.danilo.aura.menu.modules.HaloModule;
import com.danilo.aura.menu.modules.HealthBarModule;
import com.danilo.aura.menu.modules.HitboxModule;
import com.danilo.aura.menu.modules.SparklesModule;
import com.danilo.aura.menu.modules.TrailModule;
import com.danilo.aura.menu.modules.VideoBackgroundModule;

/** Lista de todos os módulos que aparecem no menu. Adicione os seus aqui. */
public final class Modules {
    public static final VideoBackgroundModule VIDEO = new VideoBackgroundModule();

    public static final List<Module> ALL = List.of(
            VIDEO,
            new HealthBarModule(),
            new HitboxModule(),
            new HaloModule(),
            new TrailModule(),
            new SparklesModule()
            // , new ViewmodelModule()   <- o seu viewmodel entra aqui (veja o README)
    );

    private Modules() {}
}
