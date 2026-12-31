package com.navericleint67aura.client;

import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** Adds blocks to the game's own reach attributes, in solo worlds only. */
public final class Reach {
    private static final Identifier ID = Identifier.of("navericlient67", "reach");

    public static void tick(MinecraftServer server) {
        double extra = ClientInit.reach && !server.isRemote() ? ClientInit.extraReach : 0;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            apply(player, EntityAttributes.ENTITY_INTERACTION_RANGE, extra);
            apply(player, EntityAttributes.BLOCK_INTERACTION_RANGE, extra);
        }
    }

    private static void apply(ServerPlayerEntity player, RegistryEntry<EntityAttribute> attribute, double extra) {
        EntityAttributeInstance instance = player.getAttributeInstance(attribute);
        if (instance == null) return;
        EntityAttributeModifier current = instance.getModifier(ID);
        if ((current == null ? 0 : current.value()) == extra) return;
        instance.removeModifier(ID);
        // Temporary modifiers are not written to the save file.
        if (extra > 0) instance.addTemporaryModifier(
            new EntityAttributeModifier(ID, extra, EntityAttributeModifier.Operation.ADD_VALUE));
    }
}
