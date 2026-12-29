package com.voidbound.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.voidbound.KnightFormState;
import com.voidbound.Voidbound;
import com.voidbound.VoidboundItems;
import com.voidbound.client.renderer.KnightRenderLayer;
import com.voidbound.network.KnightFormRequestPayload;
import com.voidbound.network.KnightFormStatePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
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
    // Read the number keys directly: Minecraft already binds 1-4 to hotbar slots,
    // and duplicate KeyMappings can compete with those vanilla bindings.
    private static boolean was1Down;
    private static boolean was2Down;
    private static boolean was3Down;
    private static boolean was4Down;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(KnightFormStatePayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    try {
                        UUID playerId = UUID.fromString(payload.playerId());
                        KnightClientState.setActive(playerId, payload.active());
                        KnightFormState.setActive(playerId, payload.active());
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

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            KnightClientState.clear();
            KnightFormState.clear();
            KnightModeState.select(KnightModeState.NAIL);
            was1Down = was2Down = was3Down = was4Down = false;
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                registrationHelper.register(new KnightRenderLayer(playerRenderer));
            }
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
                        // The mask is required to enter the form, but not to leave it.
                        continue;
                    }
                }

                ClientPlayNetworking.send(new KnightFormRequestPayload(!knightActive));
            }

            long window = client.getWindow().getWindow();
            boolean key1 = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_1);
            boolean key2 = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_2);
            boolean key3 = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_3);
            boolean key4 = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_4);

            if (knightActive) {
                if (key1 && !was1Down) KnightModeState.select(KnightModeState.NAIL);
                if (key2 && !was2Down) KnightModeState.select(KnightModeState.SOUL);
                if (key3 && !was3Down) KnightModeState.select(KnightModeState.DREAM_NAIL);
                if (key4 && !was4Down) KnightModeState.select(KnightModeState.FOCUS);
            }
            was1Down = key1;
            was2Down = key2;
            was3Down = key3;
            was4Down = key4;
        });

        Voidbound.LOGGER.info("Voidbound synchronized Knight renderer initialized.");
    }
}
