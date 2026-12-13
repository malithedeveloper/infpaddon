package com.malidev.infiniteportalsfixes.legacy;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
//? if >=1.10 {
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
//?}

/**
 * Name and version come from mcmod.info. Forge loads it after Infinite Portals Port and not without it. The changes to
 * the port itself are made by Coremod, which the same jar holds.
 */
@Mod(modid = "infiniteportalsfixes", useMetadata = true, dependencies = "required-after:infiniteportals")
public final class LegacyEntry {
    // Forge 1.10.2 and 1.11.2 fire the registry events before preInit, so the listener is in place from the start.
    //? if >=1.10 {
    public LegacyEntry() {
        MinecraftForge.EVENT_BUS.register(this);
    }
    //?}

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        //? if >=1.9 && <1.10 {
        /*GameRegistry.register(SeededFlintAndSteel.ITEM);
        *///?} else if <1.9 {
        /*GameRegistry.registerItem(SeededFlintAndSteel.ITEM, "seeded_flint_and_steel");
        *///?}
        // From 1.12 the recipe is a file (see build.gradle).
        //? if <1.12 {
        /*GameRegistry.addShapelessRecipe(new ItemStack(SeededFlintAndSteel.ITEM), Items.IRON_INGOT, Items.FLINT, Items.ENDER_PEARL);
        *///?}
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (event.getSide().isClient()) LegacyClient.init();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        if (SelfTest.ON) SelfTest.start(event.getServer());
    }

    //? if >=1.10 {
    @SubscribeEvent
    public void items(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(SeededFlintAndSteel.ITEM);
    }
    //?}
}
