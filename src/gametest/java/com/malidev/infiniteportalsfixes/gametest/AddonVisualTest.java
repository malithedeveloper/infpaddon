package com.malidev.infiniteportalsfixes.gametest;

import com.malidev.infiniteportals.block.NeitherPortalBlock;
import com.malidev.infiniteportals.core.DimHash;
import com.malidev.infiniteportalsfixes.SeededFlintAndSteel;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The addon's main path in a real client, with screenshots to look at: a player holding a seeded flint and steel,
 * which shows its name above the hotbar, lights an obsidian frame, and the portal takes the name's color. The last
 * screenshot, "icon", is the mod's icon before cropping, staged like the port's: the portal alone on the port's seed.
 */
public class AddonVisualTest implements FabricClientGameTest {
    private static final String PHRASE = "quiet river amber moon";

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            world.getClientWorld().waitForChunksRender();
            server.runCommand("time set 6000");
            server.runCommand("fill 0 -60 3 3 -56 3 minecraft:obsidian");
            server.runCommand("fill 1 -59 3 2 -57 3 minecraft:air");
            server.runCommand("tp @a 2.0 -60 -1.5 0 0");
            server.runOnServer(s -> {
                ItemStack stack = new ItemStack(SeededFlintAndSteel.ITEM);
                SeededFlintAndSteel.setPhrase(stack, PHRASE);
                s.getPlayerList().getPlayers().get(0).setItemInHand(InteractionHand.MAIN_HAND, stack);
            });
            context.waitTicks(5);
            context.takeScreenshot("held");

            // In the inventory the stack shines, and its seed is written under its name.
            context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
            context.waitTicks(5);
            double[] slot = context.computeOnClient(client -> {
                double scale = client.getWindow().getWidth() / (double) client.getWindow().getGuiScaledWidth();
                // The first hotbar slot's middle: 16 + 8 in, 142 + 8 down from the corner of the 176 by 166 inventory.
                double x = (client.getWindow().getGuiScaledWidth() - 176) / 2 + 16, y = (client.getWindow().getGuiScaledHeight() - 166) / 2 + 150;
                return new double[] {x * scale, y * scale};
            });
            context.getInput().setCursorPos(slot[0], slot[1]);
            context.waitTicks(5);
            context.takeScreenshot("tooltip");
            context.setScreen(() -> null);

            server.runOnServer(s -> {
                ServerPlayer player = s.getPlayerList().getPlayers().get(0);
                BlockPos floor = new BlockPos(1, -60, 3);
                player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
            });
            context.waitTicks(10);
            boolean lit = server.computeOnServer(s -> s.overworld().getBlockState(new BlockPos(1, -58, 3)).is(NeitherPortalBlock.BLOCK)
                && NeitherPortalBlock.dimension(s.overworld(), new BlockPos(1, -58, 3)) == DimHash.of(PHRASE));
            if (!lit) throw new AssertionError("the seeded flint and steel did not light a neither portal to its name");
            world.getClientWorld().waitForChunksRender();
            context.waitTicks(10);
            context.takeScreenshot("lit");
        }
        icon(context);
    }

    private static void icon(ClientGameTestContext context) {
        context.getInput().resizeWindow(1280, 720);
        context.runOnClient(client -> {
            //? if >=26.2 {
            /*if (!client.gui.hud.isHidden()) client.gui.hud.toggle();
            *///?} else {
            client.options.hideGui = true;
            //?}
            client.options.renderDistance().set(6);
        });
        try (TestSingleplayerContext world = context.worldBuilder().adjustSettings(creator -> {
            creator.setWorldType(new WorldCreationUiState.WorldTypeEntry(creator.getSettings().worldgenLoadContext()
                .lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL)));
            creator.setSeed("20w14infinite");
        }).create()) {
            TestServerContext server = world.getServer();
            server.runCommand("time set 6000");
            BlockPos frame = server.computeOnServer(s -> {
                //? if >=1.21.9 {
                /*BlockPos at = s.getRespawnData().pos();
                *///?} else {
                BlockPos at = s.overworld().getSharedSpawnPos();
                //?}
                int x = at.getX() + 44, z = at.getZ() + 6;
                return new BlockPos(x, s.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            });
            int x = frame.getX(), y = frame.getY(), z = frame.getZ();
            server.runCommand(String.format("fill %d %d %d %d %d %d air", x - 4, y, z - 8, x + 7, y + 12, z + 3));
            server.runCommand(String.format("fill %d %d %d %d %d %d dirt", x - 4, y - 4, z - 8, x + 7, y - 2, z + 3));
            server.runCommand(String.format("fill %d %d %d %d %d %d grass_block", x - 4, y - 1, z - 8, x + 7, y - 1, z + 3));
            server.runCommand(String.format("fill %d %d %d %d %d %d obsidian", x, y, z, x + 3, y + 4, z));
            server.runCommand(String.format("fill %d %d %d %d %d %d air", x + 1, y + 1, z, x + 2, y + 3, z));
            server.runOnServer(s -> {
                ServerPlayer player = s.getPlayerList().getPlayers().get(0);
                ItemStack stack = new ItemStack(SeededFlintAndSteel.ITEM);
                SeededFlintAndSteel.setPhrase(stack, PHRASE);
                player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(frame.east()), Direction.UP, frame.east(), false)));
            });
            server.runCommand("gamemode spectator @a");
            // Animals wander into the picture.
            server.runCommand("gamerule doMobLoot false");
            server.runCommand("kill @e[type=!player]");
            server.runCommand(String.format("summon item %d.0 %d.6 %d.8 {NoGravity:1b,PickupDelay:32767,Age:-32768,"
                + "Item:{id:\"infiniteportalsfixes:seeded_flint_and_steel\",count:1}}", x + 2, y + 1, z - 2));
            server.runCommand(String.format("tp @a %d.0 %d.9 %d.0 0 0", x + 2, y, z - 4));
            world.getClientWorld().waitForChunksRender(true, 6000);
            context.waitTicks(40);
            context.takeScreenshot(TestScreenshotOptions.of("icon").disableCounterPrefix());
        }
    }
}
