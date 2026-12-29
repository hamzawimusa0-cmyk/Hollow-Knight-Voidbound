package com.voidbound.client.mixin;

import com.voidbound.client.KnightClientState;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public abstract class KnightThirdPersonItemMixin<T extends LivingEntity, M extends net.minecraft.client.model.EntityModel<T>> {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void voidbound$hideHeldMaskInThirdPerson(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci) {
        if (KnightClientState.isActive(entity.getUUID())) {
            ci.cancel();
        }
    }
}
