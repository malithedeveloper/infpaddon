package com.malidev.infiniteportalsfixes;

import java.util.function.BiConsumer;
//? if >=1.21.2 {
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/** What the addon adds to the game's registries; each loader hands it to its registry when it allows it. */
public final class Fixes {
    public static final String MOD_ID = "infiniteportalsfixes";

    private Fixes() {}

    // Before 1.21 this was the constructor.
    public static ResourceLocation id(String path) {
        //? if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
        //?} else {
        /*return new ResourceLocation(MOD_ID, path);
        *///?}
    }

    public static void registerItems(BiConsumer<ResourceLocation, Item> registry) {
        ResourceLocation id = id("seeded_flint_and_steel");
        // The durability of the game's own flint and steel. From 1.21.2 an item knows its id before it is registered;
        // before 1.19.3 it names its creative tab itself.
        //? if >=1.21.2 {
        Item.Properties properties = new Item.Properties().durability(64).setId(ResourceKey.create(Registries.ITEM, id));
        //?} else if >=1.19.3 {
        /*Item.Properties properties = new Item.Properties().durability(64);
        *///?} else {
        /*Item.Properties properties = new Item.Properties().durability(64).tab(net.minecraft.world.item.CreativeModeTab.TAB_TOOLS);
        *///?}
        SeededFlintAndSteel.ITEM = new SeededFlintAndSteel(properties);
        registry.accept(id, SeededFlintAndSteel.ITEM);
    }
}
