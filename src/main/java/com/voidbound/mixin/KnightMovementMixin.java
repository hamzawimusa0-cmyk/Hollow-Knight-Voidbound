package com.voidbound.mixin;

import com.voidbound.KnightFormState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives the transformed Knight a modest running-speed advantage.
 * Walking speed remains unchanged; the bonus applies only while sprinting.
 */
@Mixin(LivingEntity.class)
public abstract class KnightMovementMixin {
    @Inject(method = "getSpeed", at = @At("RETURN"), cancellable = true)
    private void voidbound$boostKnightSprint(CallbackInfoReturnable<Float> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof Player player
                && player.isSprinting()
                && KnightFormState.isActive(player.getUUID())) {
            cir.setReturnValue(cir.getReturnValue() * 1.20F);
        }
    }
}
