package com.danilo.aura.menu;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public class AuraMenu implements ClientModInitializer {
    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        init();
    }

    /** Se você já tem um ClientModInitializer, chame AuraMenu.init() dele em vez de registrar outro. */
    public static void init() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.danilo_aura.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.danilo_aura"));

        MenuAudio.register();
        Config.load();
        for (Module m : Modules.ALL) m.init();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openMenuKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ModMenuScreen());
            }
            if (mc.world == null || mc.player == null) return;
            for (Module m : Modules.ALL) {
                if (m.enabled) m.tick(mc);
            }
        });
    }
}
