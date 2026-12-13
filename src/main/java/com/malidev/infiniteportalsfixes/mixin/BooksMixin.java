package com.malidev.infiniteportalsfixes.mixin;

import com.malidev.infiniteportals.block.NeitherPortalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Books no longer change portals; the seeded flint and steel lights neither portals instead. A book is an item like any other. */
@Mixin(value = NeitherPortalBlock.Hooks.class, remap = false)
abstract class BooksMixin {
    @Inject(method = "throwIn", at = @At("HEAD"), cancellable = true)
    private static void infiniteportalsfixes$noBooks(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
