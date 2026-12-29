package com.voidbound.mixin;

import com.voidbound.KnightFormState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps the first-person camera aligned with the Knight's shorter body. */
@Mixin(Entity.class)
public abstract class PlayerEyeHeightMixin {
    @Inject(method = "getEyeHeight", at = @At("HEAD"), cancellable = true)
    private void voidbound$useKnightEyeHeight(
            Pose pose,
            CallbackInfoReturnable<Float> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof Player player && KnightFormState.isActive(player.getUUID())) {
            cir.setReturnValue(1.05F);
        }
    }
}
