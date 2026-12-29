package com.voidbound.client.mixin;

import com.voidbound.client.KnightClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class KnightMouseScrollMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void voidbound$disableHotbarWheelScroll(long window, double horizontal, double vertical,
                                                    CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
                && minecraft.screen == null
                && KnightClientState.isActive(minecraft.player.getUUID())) {
            ci.cancel();
        }
    }
}
