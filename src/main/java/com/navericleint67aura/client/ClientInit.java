package com.navericleint67aura.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ClientInit implements ClientModInitializer {
    public static boolean highlighter = false;
    public static boolean mobHighlighter = false;
    // volatile: also read by the built-in server thread
    public static volatile boolean hitbox = false, reach = false, flight = false, noFall = false;
    // multiples of normal creative flight speed, 0.5 to 5
    public static volatile float horizontalSpeed = 1, verticalSpeed = 1;
    public static float hitboxSize = 0.5f;   // extra blocks on every side, 0.1 to 2.0
    public static volatile int extraReach = 3; // extra blocks, 1 to 10
    // one RGB color each
    public static int playerColor = 0xAB70FF, mobColor = 0xFF9F1C, hitboxColor = 0x3DDCFF;
    public static boolean shouldHighlight(Entity entity) {
        return (highlighter && entity instanceof PlayerEntity) || (mobHighlighter && entity instanceof MobEntity);
    }
    /** True in a singleplayer world that is not open to LAN. */
    public static boolean soloWorld() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.isIntegratedServerRunning() && client.getServer() != null && !client.getServer().isRemote();
    }
    static KeyBinding open;
    @Override public void onInitializeClient() {
        open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.navericlient67.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_ALT,
            KeyBinding.Category.create(Identifier.of("navericlient67", "utilities"))));
        ClientTickEvents.END_CLIENT_TICK.register(HitboxOutlines::tick);
        ServerTickEvents.END_SERVER_TICK.register(Reach::tick);
        ServerTickEvents.END_SERVER_TICK.register(Movement::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(Movement::reset);
        ClientTickEvents.END_CLIENT_TICK.register(Movement::clientTick);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new UtilityScreen());
                else if (client.currentScreen instanceof UtilityScreen) client.setScreen(null);
            }
        });
    }
}
