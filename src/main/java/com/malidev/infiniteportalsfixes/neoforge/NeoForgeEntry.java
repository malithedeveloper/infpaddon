package com.malidev.infiniteportalsfixes.neoforge;

import com.malidev.infiniteportalsfixes.Fixes;
import com.malidev.infiniteportalsfixes.SeededFlintAndSteel;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge loads a mod only through a class like this. Most fixes are mixins (see README.md). */
@Mod(Fixes.MOD_ID)
public final class NeoForgeEntry {
    public NeoForgeEntry(IEventBus bus) {
        // The event only registers the entries of the registry it is filling at the time.
        bus.addListener(RegisterEvent.class, event -> event.register(Registries.ITEM, helper -> Fixes.registerItems(helper::register)));
        bus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                //? if >=1.21 {
                event.insertAfter(new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(SeededFlintAndSteel.ITEM), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                //?} else {
                /*event.getEntries().putAfter(new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(SeededFlintAndSteel.ITEM), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                *///?}
            }
        });
    }
}
