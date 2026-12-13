package com.malidev.infiniteportalsfixes.mixin;

import com.malidev.infiniteportals.Content;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No box of infinite books: neither its block nor its item is registered, and the dimensions that had one get stone there. */
@Mixin(value = Content.class, remap = false)
abstract class BookBoxMixin {
    @Inject(method = "bookBox", at = @At("HEAD"), cancellable = true)
    private static void infiniteportalsfixes$noBookBox(Content.Registrar registrar, CallbackInfo ci) {
        ci.cancel();
    }
}
