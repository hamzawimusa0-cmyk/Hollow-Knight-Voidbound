package com.voidbound.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.voidbound.KnightFormState;
import com.voidbound.Voidbound;
import com.voidbound.VoidboundItems;
import com.voidbound.client.renderer.KnightRenderLayer;
import com.voidbound.network.KnightFormRequestPayload;
import com.voidbound.network.KnightFormStatePayload;
import com.voidbound.network.KnightHeavyLandingPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

public final class VoidboundClient implements ClientModInitializer {
    private static final KeyMapping TOGGLE_FORM = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.voidbound.toggle_form", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_R, "category.voidbound")
    );

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(KnightFormStatePayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    try {
                        UUID playerId = UUID.fromString(payload.playerId());
                        KnightClientState.setActive(playerId, payload.active());
                        KnightFormState.setActive(playerId, payload.active());
                        if (payload.active() && context.client().player != null
                                && context.client().player.getUUID().equals(playerId)) {
                            // Stop client-predicted use already in progress, especially offhand items.
                            context.client().player.stopUsingItem();
                        }
                        if (context.client().level != null) {
                            context.client().level.players().stream()
                                    .filter(player -> player.getUUID().equals(playerId))
                                    .forEach(net.minecraft.client.player.AbstractClientPlayer::refreshDimensions);
                        }

                        if (context.client().player != null
                                && context.client().player.getUUID().equals(playerId)) {
                            context.client().player.displayClientMessage(
                                    Component.translatable(payload.active()
                                            ? "message.voidbound.form_enabled"
                                            : "message.voidbound.form_disabled"),
                                    true
                            );
                        }
                    } catch (IllegalArgumentException exception) {
                        Voidbound.LOGGER.warn("Received an invalid player UUID for Knight form state.");
                    }
                }));

        ClientPlayNetworking.registerGlobalReceiver(KnightHeavyLandingPayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    try {
                        KnightClientState.triggerHeavyLanding(UUID.fromString(payload.playerId()));
                    } catch (IllegalArgumentException exception) {
                        Voidbound.LOGGER.warn("Received an invalid player UUID for Knight heavy landing.");
                    }
                }));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            KnightClientState.clear();
            KnightFormState.clear();
            KnightModeState.select(KnightModeState.NAIL);
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                registrationHelper.register(new KnightRenderLayer(playerRenderer));
            }
        });

        // Runs before vanilla handles key presses. While transformed, the hotbar keys
        // select modes, and keys that would move items are swallowed.
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null
                    || !KnightClientState.isActive(client.player.getUUID())) {
                return;
            }

            KeyMapping[] slots = client.options.keyHotbarSlots;
            for (int slot = 0; slot < slots.length; slot++) {
                while (slots[slot].consumeClick()) {
                    KnightModeState.select(slot); // ignores slots outside the four modes
                }
            }
            while (client.options.keyDrop.consumeClick()) { }
            while (client.options.keySwapOffhand.consumeClick()) { }
            while (client.options.keyPickItem.consumeClick()) { }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                while (TOGGLE_FORM.consumeClick()) { }
                return;
            }

            boolean knightActive = KnightClientState.isActive(client.player.getUUID());

            if (knightActive && client.screen instanceof InventoryScreen) {
                client.setScreen(null);
            }

            while (TOGGLE_FORM.consumeClick()) {
                if (!knightActive) {
                    boolean holdingMask =
                            client.player.getMainHandItem().is(VoidboundItems.HOLLOW_MASK)
                            || client.player.getOffhandItem().is(VoidboundItems.HOLLOW_MASK);

                    if (!holdingMask) {
                        continue;
                    }
                }

                ClientPlayNetworking.send(new KnightFormRequestPayload(!knightActive));
            }
        });

        Voidbound.LOGGER.info("Voidbound synchronized Knight renderer initialized.");
    }

}
