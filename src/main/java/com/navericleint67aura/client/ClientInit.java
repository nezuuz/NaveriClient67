package com.navericleint67aura.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ClientInit implements ClientModInitializer {
    public static boolean highlighter = false;
    public static int red = 171, green = 112, blue = 255;
    public static int color() { return (red << 16) | (green << 8) | blue; }
    private static KeyBinding open;
    @Override public void onInitializeClient() {
        open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.navericlient67.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_ALT,
            KeyBinding.Category.create(Identifier.of("navericlient67", "utilities"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new UtilityScreen(false));
                else if (client.currentScreen instanceof UtilityScreen) client.setScreen(null);
            }
        });
    }
}
