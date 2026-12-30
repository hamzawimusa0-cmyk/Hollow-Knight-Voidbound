package com.voidbound.network;

import com.voidbound.KnightFormState;
import com.voidbound.KnightLandingState;
import com.voidbound.network.KnightHeavyLandingPayload;
import com.voidbound.VoidboundItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;
import java.util.UUID;

public final class KnightNetworking {
    private KnightNetworking() {
    }

    public static void register() {
        // Knight abilities replace ordinary held-item actions. Reject use on both hands
        // at the server interaction boundary, not only by hiding the item renderer.
        UseItemCallback.EVENT.register((player, world, hand) ->
                KnightFormState.isActive(player.getUUID())
                        ? InteractionResultHolder.fail(player.getItemInHand(hand))
                        : InteractionResultHolder.pass(player.getItemInHand(hand)));
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) ->
                KnightFormState.isActive(player.getUUID()) ? InteractionResult.FAIL : InteractionResult.PASS);

        PayloadTypeRegistry.playC2S().register(KnightFormRequestPayload.TYPE, KnightFormRequestPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(KnightFormStatePayload.TYPE, KnightFormStatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(KnightHeavyLandingPayload.TYPE, KnightHeavyLandingPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(KnightFormRequestPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            UUID playerId = player.getUUID();

            if (payload.active()) {
                if (!isHoldingMask(player) || player.isDeadOrDying()) {
                    setActive(context.server(), playerId, false);
                    return;
                }
                setActive(context.server(), playerId, true);
            } else {
                setActive(context.server(), playerId, false);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer joiningPlayer = handler.player;
            for (UUID activeId : getActivePlayers()) {
                ServerPlayNetworking.send(joiningPlayer,
                        new KnightFormStatePayload(activeId.toString(), true));
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            KnightLandingState.clear(handler.player.getUUID());
            setActive(server, handler.player.getUUID(), false);
        });

        // Tick recovery at the beginning of the next server tick, so the
        // landing tick itself does not consume one of the twenty recovery ticks.
        ServerTickEvents.START_SERVER_TICK.register(KnightLandingState::tick);

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            KnightLandingState.trackLandings(server);
            // Once transformed, the form is independent of the selected hotbar slot.
            // Switching 1-4 must never silently cancel the form or make R unusable.
            for (UUID activeId : getActivePlayers()) {
                ServerPlayer player = server.getPlayerList().getPlayer(activeId);
                if (player == null || player.isDeadOrDying()) {
                    KnightLandingState.clear(activeId);
                    setActive(server, activeId, false);
                }
            }
        });

        // A newly registered server starts with no active transformations.
        KnightFormState.clear();
    }

    private static boolean isHoldingMask(ServerPlayer player) {
        return player.getMainHandItem().is(VoidboundItems.HOLLOW_MASK)
                || player.getOffhandItem().is(VoidboundItems.HOLLOW_MASK);
    }

    private static Set<UUID> getActivePlayers() {
        return KnightFormState.activePlayersSnapshot();
    }

    private static void setActive(MinecraftServer server, UUID playerId, boolean active) {
        boolean changed = KnightFormState.setActive(playerId, active);
        if (!changed) {
            return;
        }

        ServerPlayer changedPlayer = server.getPlayerList().getPlayer(playerId);
        if (changedPlayer != null) {
            changedPlayer.refreshDimensions();
            if (active) {
                // Cancel any item already being used (including an offhand shield/food)
                // before the transformed input rules take over.
                changedPlayer.stopUsingItem();
                // End an Elytra glide immediately when the Knight form activates.
                changedPlayer.stopFallFlying();
            } else {
                KnightLandingState.clear(playerId);
            }
        }

        KnightFormStatePayload update = new KnightFormStatePayload(playerId.toString(), active);
        for (ServerPlayer viewer : PlayerLookup.all(server)) {
            ServerPlayNetworking.send(viewer, update);
        }
    }
}
