package com.voidbound.mixin;

import com.voidbound.KnightFormState;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerElytraMixin {
    @Inject(method = "tryToStartFallFlying", at = @At("HEAD"), cancellable = true)
    private void voidbound$denyElytraStart(CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (KnightFormState.isActive(player.getUUID())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "startFallFlying", at = @At("HEAD"), cancellable = true)
    private void voidbound$blockElytraFlight(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (KnightFormState.isActive(player.getUUID())) {
            ci.cancel();
        }
    }
}
