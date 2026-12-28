package com.voidbound.client;

import net.fabricmc.api.ClientModInitializer;
import com.voidbound.Voidbound;

public final class VoidboundClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Voidbound.LOGGER.info("Voidbound client systems are initializing.");
    }
}
