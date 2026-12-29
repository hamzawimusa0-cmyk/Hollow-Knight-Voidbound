package com.voidbound.mixin;

import com.voidbound.KnightFormState;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * LivingEntity overrides Entity#getDimensions with a final implementation in
 * 1.21.1. Injecting into Entity therefore misses the actual player call path.
 */
@Mixin(LivingEntity.class)
public abstract class PlayerDimensionsMixin {
    @Inject(method = "getDimensions", at = @At("HEAD"), cancellable = true)
    private void voidbound$useKnightDimensions(
            Pose pose,
            CallbackInfoReturnable<EntityDimensions> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof Player player && KnightFormState.isActive(player.getUUID())) {
            // Crouching must still lower the Knight's collision box, like vanilla.
            float height = pose == Pose.CROUCHING ? 1.0F : 1.25F;
            cir.setReturnValue(EntityDimensions.scalable(0.68F, height));
        }
    }
}
