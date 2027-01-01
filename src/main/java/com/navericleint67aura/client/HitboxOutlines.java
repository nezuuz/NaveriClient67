package com.navericleint67aura.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.Entity;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/** Draws each enlarged hitbox while the Hitbox module is on (solo worlds only). */
public final class HitboxOutlines {
    public static void tick(MinecraftClient client) {
        if (!ClientInit.hitbox || client.world == null || client.player == null || !ClientInit.soloWorld()) return;
        try (var scope = client.newGizmoScope()) {
            for (Entity entity : client.world.getEntities()) {
                if (entity == client.player || !entity.canHit() || entity.squaredDistanceTo(client.player) > 64 * 64) continue;
                GizmoDrawing.box(entity.getBoundingBox().expand(entity.getTargetingMargin()),
                    DrawStyle.stroked(0xFF000000 | ClientInit.hitboxColor));
            }
        }
    }
}
