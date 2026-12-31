package com.navericleint67aura.client.mixin;

import com.navericleint67aura.client.ClientInit;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class HitboxMixin {
    // The targeting margin is how far the crosshair can miss an entity and still select it.
    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void naveriHitbox(CallbackInfoReturnable<Float> cir) {
        Entity self = (Entity)(Object)this;
        if (ClientInit.hitbox && self.getEntityWorld().isClient() && ClientInit.soloWorld())
            cir.setReturnValue(cir.getReturnValueF() + ClientInit.hitboxSize);
    }
}
