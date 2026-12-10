package com.danilo.aura.menu;

/** Uma opção configurável de um módulo (slider numérico ou liga/desliga). */
public class Setting {
    public final String name;
    public final float min, max;
    public final boolean isBool;
    public float value;

    private Setting(String name, float min, float max, float def, boolean isBool) {
        this.name = name;
        this.min = min;
        this.max = max;
        this.value = def;
        this.isBool = isBool;
    }

    public static Setting number(String name, float min, float max, float def) {
        return new Setting(name, min, max, def, false);
    }

    public static Setting bool(String name, boolean def) {
        return new Setting(name, 0, 1, def ? 1 : 0, true);
    }

    public boolean on() {
        return value >= 0.5f;
    }
}
