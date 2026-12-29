package com.voidbound.mixin;

import com.voidbound.KnightFormState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class PlayerDimensionsMixin {
    /*
     * Use a genuinely smaller collision box while transformed. The same
     * synced form state is present on the logical server and each client.
     */
    @Inject(method = "getDimensions", at = @At("HEAD"), cancellable = true)
    private void voidbound$useKnightDimensions(
            Pose pose,
            CallbackInfoReturnable<EntityDimensions> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof Player player && KnightFormState.isActive(player.getUUID())) {
            cir.setReturnValue(EntityDimensions.scalable(0.45F, 1.25F));
        }
    }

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
