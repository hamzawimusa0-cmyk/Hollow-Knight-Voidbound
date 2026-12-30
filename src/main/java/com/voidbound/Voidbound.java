package com.voidbound;

import com.voidbound.network.KnightNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Voidbound implements ModInitializer {
    public static final String MOD_ID = "voidbound";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        VoidboundItems.register();
        KnightNetworking.register();

        // Preserve the existing entity-attack restriction, but do not suppress
        // normal block use, block breaking, or held-item use in Knight form.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
                KnightFormState.isActive(player.getUUID()) ? InteractionResult.FAIL : InteractionResult.PASS);

        LOGGER.info("Hollow Knight: Voidbound is initializing.");
    }
}
