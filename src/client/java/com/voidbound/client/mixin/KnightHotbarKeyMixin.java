package com.voidbound.client.mixin;

import com.voidbound.client.KnightClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KnightHotbarKeyMixin {
    @Inject(method = "consumeClick", at = @At("HEAD"), cancellable = true)
    private void voidbound$consumeHotbarKeysForKnight(CallbackInfoReturnable<Boolean> cir) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null
                || !KnightClientState.isActive(minecraft.player.getUUID())) {
            return;
        }

        KeyMapping pressed = (KeyMapping) (Object) this;
        for (KeyMapping hotbarKey : minecraft.options.keyHotbarSlots) {
            if (pressed == hotbarKey) {
                // Number keys are mode selectors while transformed; never let
                // vanilla consume them as hotbar-slot selection.
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
