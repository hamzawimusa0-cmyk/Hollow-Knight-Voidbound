package com.voidbound.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.voidbound.Voidbound;
import com.voidbound.VoidboundItems;
import com.voidbound.client.renderer.KnightRenderLayer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class VoidboundClient implements ClientModInitializer {
    private static final KeyMapping TOGGLE_FORM = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                    "key.voidbound.toggle_form",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_R,
                    "category.voidbound"
            )
    );

    private static boolean knightModeActive;

    @Override
    public void onInitializeClient() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                registrationHelper.register(new KnightRenderLayer(playerRenderer));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                knightModeActive = false;
                return;
            }

            boolean holdingMask =
                    client.player.getMainHandItem().is(VoidboundItems.HOLLOW_MASK)
                    || client.player.getOffhandItem().is(VoidboundItems.HOLLOW_MASK);

            // The Knight form is bound to the mask: removing it ends the form immediately.
            if (knightModeActive && !holdingMask) {
                knightModeActive = false;
                client.player.displayClientMessage(
                        Component.translatable("message.voidbound.form_disabled"),
                        true
                );
            }

            while (TOGGLE_FORM.consumeClick()) {
                if (!holdingMask) {
                    client.player.displayClientMessage(
                            Component.translatable("message.voidbound.hold_mask"),
                            true
                    );
                    continue;
                }

                knightModeActive = !knightModeActive;
                client.player.displayClientMessage(
                        Component.translatable(
                                knightModeActive
                                        ? "message.voidbound.form_enabled"
                                        : "message.voidbound.form_disabled"
                        ),
                        true
                );
            }
        });

        Voidbound.LOGGER.info("Voidbound player-attached Knight renderer initialized.");
    }

    public static boolean isKnightModeActive() {
        return knightModeActive;
    }
}
