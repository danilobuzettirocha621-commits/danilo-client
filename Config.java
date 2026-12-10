package com.danilo.aura.menu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import net.fabricmc.loader.api.FabricLoader;

/** Salva/carrega o estado dos módulos em config/danilo_aura_menu.json. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("danilo_aura_menu.json");

    private Config() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Map<String, Map<String, Float>> data = GSON.fromJson(Files.readString(FILE),
                    new TypeToken<Map<String, Map<String, Float>>>() {}.getType());
            if (data == null) return;
            for (Module m : Modules.ALL) {
                Map<String, Float> saved = data.get(m.name);
                if (saved == null) continue;
                Float en = saved.get("__enabled");
                if (en != null) m.enabled = en >= 0.5f;
                for (Setting s : m.settings) {
                    Float v = saved.get(s.name);
                    if (v != null) s.value = Math.max(s.min, Math.min(s.max, v));
                }
            }
        } catch (Exception e) {
            System.err.println("[AuraMenu] Falha ao ler config: " + e);
        }
    }

    public static void save() {
        Map<String, Map<String, Float>> data = new HashMap<>();
        for (Module m : Modules.ALL) {
            Map<String, Float> saved = new HashMap<>();
            saved.put("__enabled", m.enabled ? 1f : 0f);
            for (Setting s : m.settings) saved.put(s.name, s.value);
            data.put(m.name, saved);
        }
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[AuraMenu] Falha ao salvar config: " + e);
        }
    }
}
