package com.danilo.aura.menu;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.MinecraftClient;

/** Módulo base. Para colocar o seu viewmodel no menu, crie uma subclasse e registre em Modules. */
public abstract class Module {
    public final String name;
    public final String description;
    public boolean enabled;
    public final List<Setting> settings = new ArrayList<>();

    protected Module(String name, String description, boolean enabledByDefault) {
        this.name = name;
        this.description = description;
        this.enabled = enabledByDefault;
    }

    protected Setting num(String n, float min, float max, float def) {
        Setting s = Setting.number(n, min, max, def);
        settings.add(s);
        return s;
    }

    protected Setting bool(String n, boolean def) {
        Setting s = Setting.bool(n, def);
        settings.add(s);
        return s;
    }

    /** Chamado uma vez ao iniciar o cliente (registre eventos aqui). */
    public void init() {}

    /** Chamado todo tick do cliente enquanto o módulo está ativado e há mundo. */
    public void tick(MinecraftClient mc) {}
}
