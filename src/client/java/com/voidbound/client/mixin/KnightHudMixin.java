package com.voidbound.client.mixin;

import com.voidbound.client.KnightClientState;
import com.voidbound.client.KnightModeState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class KnightHudMixin {
    private static final int SLOT_WIDTH = 68;
    private static final int SLOT_HEIGHT = 25;
    private static final int SLOT_GAP = 4;

    @Inject(method = "renderItemHotbar", at = @At("HEAD"), cancellable = true)
    private void voidbound$replaceHotbar(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null
                || !KnightClientState.isActive(minecraft.player.getUUID())) {
            return;
        }

        ci.cancel();
        int totalWidth = SLOT_WIDTH * 4 + SLOT_GAP * 3;
        int left = (minecraft.getWindow().getGuiScaledWidth() - totalWidth) / 2;
        // Keep the custom mode selector above the vanilla health, hunger and hotbar region.
        int top = minecraft.getWindow().getGuiScaledHeight() - 76;
        int selected = KnightModeState.selected();

        for (int i = 0; i < 4; i++) {
            int x = left + i * (SLOT_WIDTH + SLOT_GAP);
            boolean active = i == selected;
            int background = active ? 0xE0445264 : 0xC0181B22;
            int border = active ? 0xFFB9D8E8 : 0xFF555B65;
            graphics.fill(x, top, x + SLOT_WIDTH, top + SLOT_HEIGHT, background);
            graphics.fill(x, top, x + SLOT_WIDTH, top + 2, border);
            graphics.fill(x, top + SLOT_HEIGHT - 2, x + SLOT_WIDTH, top + SLOT_HEIGHT, border);
            graphics.fill(x, top, x + 2, top + SLOT_HEIGHT, border);
            graphics.fill(x + SLOT_WIDTH - 2, top, x + SLOT_WIDTH, top + SLOT_HEIGHT, border);

            String label = (i + 1) + " " + KnightModeState.label(i);
            int textWidth = minecraft.font.width(label);
            graphics.drawString(minecraft.font, Component.literal(label),
                    x + (SLOT_WIDTH - textWidth) / 2, top + 9,
                    active ? 0xFFFFFFFF : 0xFFB8BEC8, false);
        }
    }
}
