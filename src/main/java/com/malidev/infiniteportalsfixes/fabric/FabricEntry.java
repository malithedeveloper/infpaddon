package com.malidev.infiniteportalsfixes.fabric;

import com.malidev.infiniteportalsfixes.Fixes;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.19.3 {
import com.malidev.infiniteportalsfixes.SeededFlintAndSteel;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
//?}
//? if >=26.1 {
/*import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
*///?} else if >=1.19.3 {
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
//?}

public final class FabricEntry implements ModInitializer {
    @Override
    public void onInitialize() {
        Fixes.registerItems((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        // Before 1.19.3 the item names its tab itself (see Fixes).
        // Fabric API renamed its item group events after the game's creative tabs for 26.1.
        //? if >=26.1 {
        /*CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.insertAfter(Items.FLINT_AND_STEEL, SeededFlintAndSteel.ITEM));
        *///?} else if >=1.19.3 {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> entries.addAfter(Items.FLINT_AND_STEEL, SeededFlintAndSteel.ITEM));
        //?}
    }
}
