package com.malidev.infiniteportalsfixes.flattened;

import com.mojang.brigadier.tree.CommandNode;
import java.lang.reflect.Field;
import java.util.function.Predicate;
import net.minecraft.command.CommandSource;
import net.minecraft.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerStartedEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Minecraft 1.13.2 on Forge, which loads the mod after Infinite Portals Port (see mods.toml). The port's books are
 * turned off by a coremod, META-INF/coremods.json.
 */
@Mod("infiniteportalsfixes")
public final class FlattenedEntry {
    public FlattenedEntry() {
        FMLJavaModLoadingContext.get().getModEventBus().addGenericListener(Item.class, (RegistryEvent.Register<Item> event) ->
            event.getRegistry().register(SeededFlintAndSteel.ITEM));
        MinecraftForge.EVENT_BUS.addListener(FlattenedEntry::serverStarting);
        MinecraftForge.EVENT_BUS.addListener(FlattenedEntry::serverStarted);
    }

    private static void serverStarting(FMLServerStartingEvent event) {
        if (SelfTest.ON) SelfTest.start(event.getServer());
    }

    /**
     * The port's /warp needed no permission, so anyone could go to any dimension, the ones a seeded flint and steel
     * never leads to included. Here it asks for the permission level of /tp. Brigadier keeps a command's requirement in
     * a final field, set when the port registered it.
     */
    private static void serverStarted(FMLServerStartedEvent event) {
        CommandNode<CommandSource> warp = event.getServer().getCommandManager().getDispatcher().getRoot().getChild("warp");
        if (warp == null) return;
        try {
            Field requirement = CommandNode.class.getDeclaredField("requirement");
            requirement.setAccessible(true);
            requirement.set(warp, (Predicate<CommandSource>) source -> source.hasPermissionLevel(2));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Brigadier changed: no CommandNode.requirement", e);
        }
    }
}
