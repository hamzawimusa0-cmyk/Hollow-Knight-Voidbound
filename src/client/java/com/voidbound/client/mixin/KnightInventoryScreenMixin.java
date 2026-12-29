package com.voidbound.client.mixin;

import com.voidbound.client.KnightClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class KnightInventoryScreenMixin {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void voidbound$blockInventoryWhileTransformed(Screen screen, CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (screen instanceof InventoryScreen
                && minecraft.player != null
                && KnightClientState.isActive(minecraft.player.getUUID())) {
            ci.cancel();
        }
    }
}
