package com.voidbound.client.mixin;

import com.voidbound.client.VoidboundClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Unique
    private PlayerModel<?> voidbound$self() {
        return (PlayerModel<?>)(Object)this;
    }

    @Inject(method = "setupAnim", at = @At("HEAD"))
    private void voidbound$restorePlayerParts(
            AbstractClientPlayer player,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci) {
        if (player == Minecraft.getInstance().player && !player.isSpectator())
            voidbound$self().setAllVisible(true);
    }

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void voidbound$hidePlayerPartsInKnightForm(
            AbstractClientPlayer player,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci) {
        if (player == Minecraft.getInstance().player
                && !player.isSpectator()
                && VoidboundClient.isKnightModeActive()) {
            voidbound$self().setAllVisible(false);
        }
    }
}
