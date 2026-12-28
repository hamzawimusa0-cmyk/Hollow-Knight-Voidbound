package com.voidbound;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTabs;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;

public final class VoidboundItems {
    public static final Item HOLLOW_MASK = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Voidbound.MOD_ID, "hollow_mask"),
            new Item(new Item.Properties().stacksTo(1))
    );

    private VoidboundItems() {
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register(entries -> entries.accept(HOLLOW_MASK));
        Voidbound.LOGGER.info("Registered the Hollow Mask item.");
    }
}
