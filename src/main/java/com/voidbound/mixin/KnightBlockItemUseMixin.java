package com.voidbound.mixin;

import com.voidbound.KnightFormState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Enforces Knight-form item-use restrictions on the server for both hands.
 * This also closes the timing gap where an offhand use packet can arrive
 * after the client has switched to Knight form.
 */
@Mixin(LivingEntity.class)
public abstract class KnightBlockItemUseMixin {
    @Inject(method = "startUsingItem", at = @At("HEAD"), cancellable = true)
    private void voidbound$blockVanillaItemUseInKnightForm(InteractionHand hand, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof Player player && KnightFormState.isActive(player.getUUID())) {
            ci.cancel();
        }
    }
}
