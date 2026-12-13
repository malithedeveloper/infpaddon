package com.malidev.infiniteportalsfixes.mixin;

import com.malidev.infiniteportalsfixes.SelfTest;
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {
    /** Runs the self test when asked for (see SelfTest); nothing otherwise. */
    @Inject(method = "tickServer", at = @At("TAIL"))
    private void infiniteportalsfixes$selfTest(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        if (SelfTest.ON) SelfTest.tick((MinecraftServer) (Object) this);
    }
}
