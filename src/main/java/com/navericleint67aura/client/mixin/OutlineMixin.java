package com.navericleint67aura.client.mixin;

import com.navericleint67aura.client.ClientInit;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class OutlineMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void naveriOutline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (ClientInit.highlighter && entity instanceof PlayerEntity) cir.setReturnValue(true);
    }
}
