package com.navericleint67aura.client;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

/** Flight and No Fall, in solo worlds only. */
public final class Movement {
    // players this mod let fly, so creative and spectator flight are left alone
    private static final Set<UUID> granted = new HashSet<>();

    private static final float NORMAL_SPEED = 0.05f;

    /** Sideways speed is the game's own fly speed, which the server sends to the client. */
    private static void speed(ServerPlayerEntity player, float value) {
        if (player.getAbilities().getFlySpeed() == value) return;
        player.getAbilities().setFlySpeed(value);
        player.sendAbilitiesUpdate();
    }

    /** Fly speed is written to the save file, so put it back before the world saves. */
    public static void reset(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) speed(player, NORMAL_SPEED);
        granted.clear();
    }

    /** The game ties up/down speed to sideways speed; this adds the difference. */
    public static void clientTick(MinecraftClient client) {
        if (!ClientInit.flight || client.player == null || client.currentScreen != null
                || !ClientInit.soloWorld() || !client.player.getAbilities().flying) return;
        int direction = (client.player.input.playerInput.jump() ? 1 : 0) - (client.player.input.playerInput.sneak() ? 1 : 0);
        if (direction == 0) return;
        double extra = direction * 3 * NORMAL_SPEED * (ClientInit.verticalSpeed - ClientInit.horizontalSpeed);
        client.player.setVelocity(client.player.getVelocity().add(0, extra, 0));
    }

    public static void tick(MinecraftServer server) {
        boolean solo = !server.isRemote();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (solo && ClientInit.noFall) player.fallDistance = 0;
            speed(player, solo && ClientInit.flight ? NORMAL_SPEED * ClientInit.horizontalSpeed : NORMAL_SPEED);
            if (solo && ClientInit.flight) {
                if (!player.getAbilities().allowFlying) {
                    player.getAbilities().allowFlying = true;
                    player.sendAbilitiesUpdate();
                    granted.add(player.getUuid());
                }
            } else if (granted.remove(player.getUuid()) && !player.isCreative() && !player.isSpectator()) {
                player.getAbilities().allowFlying = false;
                player.getAbilities().flying = false;
                player.sendAbilitiesUpdate();
            }
        }
    }
}
