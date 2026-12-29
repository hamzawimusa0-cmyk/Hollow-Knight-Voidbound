package com.voidbound.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.voidbound.KnightFormState;
import com.voidbound.Voidbound;
import com.voidbound.VoidboundItems;
import com.voidbound.client.renderer.KnightRenderLayer;
import com.voidbound.client.mixin.KeyMappingAccessor;
import com.voidbound.network.KnightFormRequestPayload;
import com.voidbound.network.KnightFormStatePayload;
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
    private static final KeyMapping MODE_NAIL = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.voidbound.mode_nail", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_1, "category.voidbound")
    );
    private static final KeyMapping MODE_SOUL = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.voidbound.mode_soul", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_2, "category.voidbound")
    );
    private static final KeyMapping MODE_DREAM = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.voidbound.mode_dream", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_3, "category.voidbound")
    );
    private static final KeyMapping MODE_FOCUS = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.voidbound.mode_focus", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_4, "category.voidbound")
    );

    private static InputConstants.Key[] originalHotbarKeys;
    private static boolean hotbarBindingsOverridden;

    @Override
    public void onInitializeClient() {
        Minecraft minecraft = Minecraft.getInstance();
        originalHotbarKeys = new InputConstants.Key[4];
        for (int i = 0; i < originalHotbarKeys.length; i++) {
            originalHotbarKeys[i] = ((KeyMappingAccessor) (Object) minecraft.options.keyHotbarSlots[i]).voidbound$getKey();
        }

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
            setHotbarBindingsOverridden(false);
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                registrationHelper.register(new KnightRenderLayer(playerRenderer));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                while (TOGGLE_FORM.consumeClick()) { }
                while (MODE_NAIL.consumeClick()) { }
                while (MODE_SOUL.consumeClick()) { }
                while (MODE_DREAM.consumeClick()) { }
                while (MODE_FOCUS.consumeClick()) { }
                setHotbarBindingsOverridden(false);
                return;
            }

            boolean knightActive = KnightClientState.isActive(client.player.getUUID());
            setHotbarBindingsOverridden(knightActive);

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

            if (knightActive) {
                while (MODE_NAIL.consumeClick()) KnightModeState.select(KnightModeState.NAIL);
                while (MODE_SOUL.consumeClick()) KnightModeState.select(KnightModeState.SOUL);
                while (MODE_DREAM.consumeClick()) KnightModeState.select(KnightModeState.DREAM_NAIL);
                while (MODE_FOCUS.consumeClick()) KnightModeState.select(KnightModeState.FOCUS);
            } else {
                while (MODE_NAIL.consumeClick()) { }
                while (MODE_SOUL.consumeClick()) { }
                while (MODE_DREAM.consumeClick()) { }
                while (MODE_FOCUS.consumeClick()) { }
            }
        });

        Voidbound.LOGGER.info("Voidbound synchronized Knight renderer initialized.");
    }

    private static void setHotbarBindingsOverridden(boolean overridden) {
        if (hotbarBindingsOverridden == overridden || originalHotbarKeys == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        for (int i = 0; i < originalHotbarKeys.length; i++) {
            minecraft.options.keyHotbarSlots[i].setKey(
                    overridden ? InputConstants.UNKNOWN : originalHotbarKeys[i]
            );
        }
        KeyMapping.resetMapping();
        hotbarBindingsOverridden = overridden;
    }
}
