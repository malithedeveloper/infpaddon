package com.malidev.infiniteportalsfixes;

import com.malidev.infiniteportals.block.NeitherPortalBlock;
import com.malidev.infiniteportals.core.DimHash;
import com.malidev.infiniteportalsfixes.common.Phrases;
import com.malidev.infiniteportalsfixes.common.Playable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.component.WritableBookContent;
//?}
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The addon's checks inside a dedicated server: ./gradlew :TARGET:runSelftest. It runs only with
 * -Dinfiniteportalsfixes.selftest=true, writes PASS or the failures to selftest-result.txt in the server folder, and
 * stops the server.
 */
public final class SelfTest {
    public static final boolean ON = Boolean.getBoolean("infiniteportalsfixes.selftest");
    /** Far from spawn, so nothing else loads or changes these chunks. */
    private static final BlockPos BASE = new BlockPos(1600, 200, 1600);
    private static final int TIMEOUT = 400;

    private static final List<String> failures = new ArrayList<String>();
    /** Null once what it waits for has happened, else what is still missing. */
    private static Supplier<String> waiting = () -> null;
    private static int tick;
    private static boolean done;

    private SelfTest() {}

    private static void check(boolean condition, String message) {
        if (!condition) failures.add(message);
    }

    /** Called at the end of every server tick. */
    public static void tick(MinecraftServer server) {
        if (done) return;
        if (++tick == 1) {
            try {
                start(server);
            } catch (Throwable error) {
                failures.add("setup threw " + error);
                error.printStackTrace();
                finish(server);
            }
            return;
        }
        String missing = waiting.get();
        if (missing == null || tick > TIMEOUT) {
            if (missing != null) failures.add(missing);
            finish(server);
        }
    }

    private static void start(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        long seed = overworld.getSeed();
        check(BuiltInRegistries.ITEM.getKey(SeededFlintAndSteel.ITEM).equals(Fixes.id("seeded_flint_and_steel")), "item not registered");
        // The port registers the box and its item only in the method the addon empties.
        check(com.malidev.infiniteportals.Content.bookBox == null && com.malidev.infiniteportals.Content.bookBoxItem == null && com.malidev.infiniteportals.Content.cursor != null,
            "the book box is still there");
        // A world of TNT under lava, and one of leaves that decay.
        check(!Playable.test(2135794418, seed) && !Playable.test(274681443, seed), "unplayable dimension let through");
        String phrase = Phrases.random(new Random(1), seed);
        check(Playable.test(DimHash.of(phrase), seed), "name with an unplayable dimension: " + phrase);
        //? if >=26.4 {
        /*// 26.4 parses commands against a tree of its own, which leaves out a node the source may not use.
        java.util.function.Predicate<net.minecraft.commands.CommandSourceStack> canWarp = source ->
            !server.getCommands().parseBox().parse("warp a", net.minecraft.commands.ParseContext.of(source)).isEmpty();
        *///?} else {
        com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.CommandSourceStack> warp = server.getCommands().getDispatcher().getRoot().getChild("warp");
        java.util.function.Predicate<net.minecraft.commands.CommandSourceStack> canWarp = source -> warp != null && warp.canUse(source);
        //?}
        //? if >=1.21.11 {
        /*net.minecraft.commands.CommandSourceStack player = server.createCommandSourceStack().withPermission(net.minecraft.server.permissions.PermissionSet.NO_PERMISSIONS);
        net.minecraft.commands.CommandSourceStack operator = server.createCommandSourceStack().withPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.GAMEMASTER);
        *///?} else {
        net.minecraft.commands.CommandSourceStack player = server.createCommandSourceStack().withPermission(0);
        net.minecraft.commands.CommandSourceStack operator = server.createCommandSourceStack().withPermission(2);
        //?}
        check(!canWarp.test(player) && canWarp.test(operator), "/warp not for operators only");
        // The recipe's folder and format depend on the version (see build.gradle).
        //? if >=1.21.2 {
        check(server.getRecipeManager().byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, Fixes.id("seeded_flint_and_steel"))).isPresent(), "no recipe");
        //?} else {
        /*check(server.getRecipeManager().byKey(Fixes.id("seeded_flint_and_steel")).isPresent(), "no recipe");
        *///?}
        overworld.setChunkForced(BASE.getX() >> 4, BASE.getZ() >> 4, true);
        overworld.setChunkForced(BASE.getX() >> 4, (BASE.getZ() >> 4) + 1, true);

        // Lighting an obsidian frame with a seeded flint and steel makes a neither portal to its seed.
        frame(overworld, BASE, Blocks.AIR.defaultBlockState());
        ItemStack stack = new ItemStack(SeededFlintAndSteel.ITEM);
        SeededFlintAndSteel.setPhrase(stack, phrase);
        // The seed is written below the name, and only a stack with a seed shines.
        check(!stack.getHoverName().getString().equals(phrase), "the seed took the item's name");
        // Through the addon's class: before 1.15 Item.isFoil exists on the client only.
        SeededFlintAndSteel item = (SeededFlintAndSteel) SeededFlintAndSteel.ITEM;
        check(item.isFoil(stack) && !item.isFoil(new ItemStack(item)), "shine does not follow the seed");
        BlockPos floor = BASE.offset(1, 0, 0);
        SeededFlintAndSteel.ITEM.useOn(new UseOnContext(overworld, null, InteractionHand.MAIN_HAND, stack,
            new BlockHitResult(new Vec3(floor.getX() + 0.5, floor.getY() + 1.0, floor.getZ() + 0.5), Direction.UP, floor, false)) {});
        for (int x = 1; x < 3; x++) for (int y = 1; y < 4; y++) {
            BlockPos pos = BASE.offset(x, y, 0);
            check(overworld.getBlockState(pos).is(NeitherPortalBlock.BLOCK) && NeitherPortalBlock.dimension(overworld, pos) == DimHash.of(phrase),
                "no neither portal to " + phrase + " at " + pos + ": " + overworld.getBlockState(pos));
        }

        // A book thrown into a nether portal goes through like any item, and the portal stays as it was.
        final BlockPos nether = BASE.offset(0, 0, 16);
        frame(overworld, nether, Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, Direction.Axis.X));
        ItemStack book = new ItemStack(Items.WRITABLE_BOOK);
        //? if >=1.20.5 {
        book.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(java.util.Collections.singletonList(Filterable.passThrough("hello world"))));
        //?} else {
        /*net.minecraft.nbt.ListTag pages = new net.minecraft.nbt.ListTag();
        pages.add(net.minecraft.nbt.StringTag.valueOf("hello world"));
        book.getOrCreateTag().put("pages", pages);
        *///?}
        //? if >=1.17 {
        final ItemEntity thrown = new ItemEntity(overworld, nether.getX() + 1.5, nether.getY() + 1.2, nether.getZ() + 0.5, book, 0, 0, 0);
        //?} else {
        /*final ItemEntity thrown = new ItemEntity(overworld, nether.getX() + 1.5, nether.getY() + 1.2, nether.getZ() + 0.5, book);
        thrown.setDeltaMovement(Vec3.ZERO);
        *///?}
        overworld.addFreshEntity(thrown);
        // Before 1.21 only players build an exit portal, so the book gets one where the game looks for it.
        //? if >=1.16 && <1.21 {
        /*ServerLevel netherLevel = server.getLevel(net.minecraft.world.level.Level.NETHER);
        *///?} else if <1.16 {
        /*ServerLevel netherLevel = server.getLevel(net.minecraft.world.level.dimension.DimensionType.NETHER);
        *///?}
        //? if <1.21 {
        /*BlockPos exit = new BlockPos(nether.getX() >> 3, 100, nether.getZ() >> 3);
        netherLevel.setChunkForced(exit.getX() >> 4, exit.getZ() >> 4, true);
        frame(netherLevel, exit, Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, Direction.Axis.X));
        *///?}
        waiting = () -> {
            for (int x = 1; x < 3; x++) for (int y = 1; y < 4; y++) {
                if (!overworld.getBlockState(nether.offset(x, y, 0)).is(Blocks.NETHER_PORTAL)) return "a book changed the nether portal";
            }
            // Before 1.17 an entity that changed dimension was only flagged as removed.
            //? if >=1.17 {
            return thrown.getRemovalReason() == net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION ? null : "book did not go through the portal: " + thrown;
            //?} else {
            /*return thrown.removed ? null : "book did not go through the portal: " + thrown;
            *///?}
        };
    }

    /** An obsidian frame with a two by three opening along x, filled with {@code inside}. */
    private static void frame(ServerLevel level, BlockPos base, BlockState inside) {
        for (int x = 0; x < 4; x++) for (int y = 0; y < 5; y++) {
            boolean edge = x == 0 || x == 3 || y == 0 || y == 4;
            level.setBlock(base.offset(x, y, 0), edge ? Blocks.OBSIDIAN.defaultBlockState() : inside, 18);
        }
    }

    private static void finish(MinecraftServer server) {
        done = true;
        String result = failures.isEmpty() ? "PASS" : "FAIL\n" + String.join("\n", failures);
        System.out.println("infiniteportalsfixes self test: " + result);
        try {
            Files.write(Paths.get("selftest-result.txt"), (result + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException error) {
            error.printStackTrace();
        }
        server.halt(false);
    }
}
