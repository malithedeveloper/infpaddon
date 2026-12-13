package com.malidev.infiniteportalsfixes.forge;

import com.malidev.infiniteportalsfixes.Fixes;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//? if >=1.19.3 {
import com.malidev.infiniteportalsfixes.SeededFlintAndSteel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//?}
//? if >=1.20 {
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
//?} else if >=1.19.3 {
/*import net.minecraftforge.event.CreativeModeTabEvent;
*///?}
//? if >=1.19 {
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.RegisterEvent;
//?} else {
/*import net.minecraftforge.event.RegistryEvent;
*///?}
//? if >=1.21.6 {
/*import net.minecraftforge.eventbus.api.bus.BusGroup;
*///?} else {
import net.minecraftforge.eventbus.api.IEventBus;
//?}

/** Forge loads a mod only through a class like this. Most fixes are mixins (see README.md). */
@Mod(Fixes.MOD_ID)
public final class ForgeEntry {
    //? if <1.20.3 {
    /*// Forge before 1.20.4 calls a constructor without arguments. Forge 47.4 (Minecraft 1.20.1) takes the one below
    // when there is one; NeoForge for 1.20.1 does not.
    public ForgeEntry() {
        this(FMLJavaModLoadingContext.get());
    }
    *///?}

    public ForgeEntry(FMLJavaModLoadingContext context) {
        // Forge 56 (Minecraft 1.21.6) gave every event a bus of its own.
        //? if >=1.21.6 {
        /*BusGroup bus = context.getModBusGroup();
        RegisterEvent.getBus(bus).addListener(ForgeEntry::register);
        // From Forge 26.1 events not fired at loading time have one bus for all mods.
        //? if >=26.1 {
        BuildCreativeModeTabContentsEvent.BUS.addListener(ForgeEntry::tab);
        //?} else {
        BuildCreativeModeTabContentsEvent.getBus(bus).addListener(ForgeEntry::tab);
        //?}
        *///?} else {
        IEventBus bus = context.getModEventBus();
        //? if >=1.19 {
        bus.addListener(ForgeEntry::register);
        //?} else {
        /*// Forge 40 fires one event for each of its registries.
        bus.addGenericListener(net.minecraft.world.item.Item.class, (RegistryEvent.Register<net.minecraft.world.item.Item> event) ->
            Fixes.registerItems((id, item) -> event.getRegistry().register(item.setRegistryName(id))));
        *///?}
        // Before 1.19.3 the item names its tab itself (see Fixes).
        //? if >=1.19.3 {
        bus.addListener(ForgeEntry::tab);
        //?}
        //?}
    }

    //? if >=1.19 {
    /** The event only registers the entries of the registry it is filling at the time. */
    private static void register(RegisterEvent event) {
        event.register(Registries.ITEM, helper -> Fixes.registerItems(helper::register));
    }
    //?}

    //? if >=1.20 {
    private static void tab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.getEntries().putAfter(new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(SeededFlintAndSteel.ITEM), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }
    //?} else if >=1.19.3 {
    /*private static void tab(CreativeModeTabEvent.BuildContents event) {
        if (event.getTab() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.getEntries().putAfter(new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(SeededFlintAndSteel.ITEM), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }
    *///?}
}
