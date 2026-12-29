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
    private static final KeyMapping SELECT_NAIL = registerModeKey("key.voidbound.mode_nail", GLFW.GLFW_KEY_1);
    private static final KeyMapping SELECT_SOUL = registerModeKey("key.voidbound.mode_soul", GLFW.GLFW_KEY_2);
    private static final KeyMapping SELECT_DREAM = registerModeKey("key.voidbound.mode_dream", GLFW.GLFW_KEY_3);
    private static final KeyMapping SELECT_FOCUS = registerModeKey("key.voidbound.mode_focus", GLFW.GLFW_KEY_4);

    private static KeyMapping registerModeKey(String translationKey, int key) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(translationKey, InputConstants.Type.KEYSYM, key, "category.voidbound")
        );
    }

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
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                registrationHelper.register(new KnightRenderLayer(playerRenderer));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                while (TOGGLE_FORM.consumeClick()) { }
                while (SELECT_NAIL.consumeClick()) { }
                while (SELECT_SOUL.consumeClick()) { }
                while (SELECT_DREAM.consumeClick()) { }
                while (SELECT_FOCUS.consumeClick()) { }
                return;
            }

            boolean knightActive = KnightClientState.isActive(client.player.getUUID());
            if (knightActive && client.screen instanceof InventoryScreen) {
                client.setScreen(null);
            }

            while (TOGGLE_FORM.consumeClick()) {
                boolean holdingMask =
                        client.player.getMainHandItem().is(VoidboundItems.HOLLOW_MASK)
                        || client.player.getOffhandItem().is(VoidboundItems.HOLLOW_MASK);

                if (!holdingMask) {
                    client.player.displayClientMessage(
                            Component.translatable("message.voidbound.hold_mask"), true);
                    continue;
                }

                ClientPlayNetworking.send(new KnightFormRequestPayload(!knightActive));
            }

            if (knightActive) {
                if (SELECT_NAIL.consumeClick()) KnightModeState.select(KnightModeState.NAIL);
                if (SELECT_SOUL.consumeClick()) KnightModeState.select(KnightModeState.SOUL);
                if (SELECT_DREAM.consumeClick()) KnightModeState.select(KnightModeState.DREAM_NAIL);
                if (SELECT_FOCUS.consumeClick()) KnightModeState.select(KnightModeState.FOCUS);
            } else {
                while (SELECT_NAIL.consumeClick()) { }
                while (SELECT_SOUL.consumeClick()) { }
                while (SELECT_DREAM.consumeClick()) { }
                while (SELECT_FOCUS.consumeClick()) { }
            }
        });

        Voidbound.LOGGER.info("Voidbound synchronized Knight renderer initialized.");
    }
}
