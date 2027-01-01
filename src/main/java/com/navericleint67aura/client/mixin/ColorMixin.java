package com.navericleint67aura.client.mixin;

import com.navericleint67aura.client.ClientInit;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class ColorMixin {
    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void naveriColor(CallbackInfoReturnable<Integer> cir) {
        if (ClientInit.shouldHighlight((Entity)(Object)this)) cir.setReturnValue((Object)this instanceof PlayerEntity ? ClientInit.playerColor : ClientInit.mobColor);
    }
}
