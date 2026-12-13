package com.malidev.infiniteportalsfixes.legacy;

//? if >=1.9 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
//?} else if >=1.8 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelResourceLocation;
*///?}

/** Kept apart so a dedicated server never loads a client class. */
final class LegacyClient {
    private LegacyClient() {}

    /** From 1.8 an item is drawn from a model, which the game has to be told about; 1.7.10 reads the item's icon. */
    static void init() {
        //? if >=1.8 {
        Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(SeededFlintAndSteel.ITEM, 0,
            new ModelResourceLocation("infiniteportalsfixes:seeded_flint_and_steel", "inventory"));
        //?}
    }
}
