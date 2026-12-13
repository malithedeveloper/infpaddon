package com.malidev.infiniteportalsfixes.mixin;

import com.malidev.infiniteportals.command.WarpCommand;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The snapshot's /warp needed no permission, so anyone could go to any dimension, the ones a seeded flint and steel
 * never leads to included. Here it is for operators only.
 */
@Mixin(value = WarpCommand.class, remap = false)
abstract class WarpCommandMixin {
    @Shadow
    private static int warp(CommandSourceStack source, String text) throws CommandSyntaxException {
        throw new AssertionError();
    }

    @Inject(method = "register", at = @At("HEAD"), cancellable = true)
    private static void infiniteportalsfixes$operatorsOnly(CommandDispatcher<CommandSourceStack> dispatcher, CallbackInfo ci) {
        // Permission levels became permission sets in 1.21.11.
        //? if >=1.21.11 {
        /*dispatcher.register(Commands.literal("warp").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
        *///?} else {
        dispatcher.register(Commands.literal("warp").requires(source -> source.hasPermission(2))
        //?}
            .then(Commands.argument("target", StringArgumentType.greedyString())
                .executes(context -> warp(context.getSource(), StringArgumentType.getString(context, "target")))));
        ci.cancel();
    }
}
