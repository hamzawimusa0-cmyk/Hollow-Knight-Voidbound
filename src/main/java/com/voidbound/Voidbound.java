package com.voidbound;

import com.voidbound.network.KnightNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Voidbound implements ModInitializer {
    public static final String MOD_ID = "voidbound";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        VoidboundItems.register();
        KnightNetworking.register();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            KnightLandingState.trackLandings(server);
            KnightLandingState.tick(server);
        });

        LOGGER.info("Hollow Knight: Voidbound is initializing.");
    }
}
