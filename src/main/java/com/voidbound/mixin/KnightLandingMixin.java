package com.voidbound.mixin;

import com.voidbound.KnightFormState;
import com.voidbound.KnightLandingState;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Knight form is immune to fall damage. A fall of seven blocks or more
 * starts a short server-authoritative landing recovery instead.
 */
@Mixin(LivingEntity.class)
public abstract class KnightLandingMixin {
    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void voidbound$cancelKnightFallDamage(
            float fallDistance,
            float damageMultiplier,
            DamageSource damageSource,
            CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof Player player && KnightFormState.isActive(player.getUUID())) {
            if (!player.level().isClientSide
                    && fallDistance >= KnightLandingState.HEAVY_LANDING_DISTANCE
                    && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                KnightLandingState.start(serverPlayer);
            }
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void voidbound$holdKnightDuringLandingRecovery(Vec3 travelVector, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof Player player
                && !player.level().isClientSide
                && KnightLandingState.isStunned(player.getUUID())) {
            Vec3 velocity = player.getDeltaMovement();
            player.setDeltaMovement(0.0, velocity.y, 0.0);
            player.setSprinting(false);
            ci.cancel();
        }
    }
}
