package com.voidbound.client.mixin;

import com.voidbound.client.KnightClientState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The held Wind Charge is a visual prop in Knight form, never an usable item.
 * Block/entity attacks and item use are both blocked at the client input entry points.
 */
@Mixin(Minecraft.class)
public abstract class KnightDisableHeldItemUseMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void voidbound$disableLeftClickActions(CallbackInfoReturnable<Boolean> cir) {
        Minecraft client = (Minecraft) (Object) this;
        if (client.player != null && KnightClientState.isActive(client.player.getUUID())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void voidbound$disableRightClickActions(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        if (client.player != null && KnightClientState.isActive(client.player.getUUID())) {
            ci.cancel();
        }
    }
}
