package com.voidbound;

import com.voidbound.network.KnightNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Voidbound implements ModInitializer {
    public static final String MOD_ID = "voidbound";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        VoidboundItems.register();
        KnightNetworking.register();

        // In Knight form the held item is presentation-only. Cancel interactions
        // on both logical sides so no item, block, or entity action can fire.
        UseItemCallback.EVENT.register((player, world, hand) ->
                KnightFormState.isActive(player.getUUID())
                        ? InteractionResultHolder.fail(player.getItemInHand(hand))
                        : InteractionResultHolder.pass(player.getItemInHand(hand)));

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) ->
                KnightFormState.isActive(player.getUUID()) ? InteractionResult.FAIL : InteractionResult.PASS);

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) ->
                KnightFormState.isActive(player.getUUID()) ? InteractionResult.FAIL : InteractionResult.PASS);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
                KnightFormState.isActive(player.getUUID()) ? InteractionResult.FAIL : InteractionResult.PASS);

        LOGGER.info("Hollow Knight: Voidbound is initializing.");
    }
}
