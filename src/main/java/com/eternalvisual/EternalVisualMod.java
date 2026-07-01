package com.eternalvisual;

import com.eternalvisual.config.ModConfig;
import com.eternalvisual.gui.EternalVisualScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class EternalVisualMod implements ClientModInitializer {
    private static final String MOD_ID = "eternalvisual";
    private static EternalVisualMod instance;
    private ModConfig config;
    private KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        instance = this;
        config = ModConfig.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.eternalvisual.open_menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.eternalvisual"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft client) {
        if (openMenuKey.consumeClick() && client.screen == null) {
            client.setScreen(new EternalVisualScreen());
        }
    }

    public static String MOD_ID() { return MOD_ID; }
    public static EternalVisualMod get() { return instance; }
    public ModConfig getConfig() { return config; }
}
