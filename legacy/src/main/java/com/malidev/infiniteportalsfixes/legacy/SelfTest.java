package com.malidev.infiniteportalsfixes.legacy;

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
import net.minecraft.block.Block;
import net.minecraft.command.ICommand;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
//? if >=1.8 {
import net.minecraft.block.BlockPortal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
//?}
//? if >=1.9 {
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
//?}

/**
 * Run with -Dinfiniteportalsfixes.selftest=true on a dedicated server: checks the addon in a running game, writes PASS
 * or FAIL and the failures to selftest-result.txt and stops the server.
 * Public because the event bus of Forge 1.7.10 calls its listeners from a class of its own.
 */
public final class SelfTest {
    static final boolean ON = Boolean.getBoolean("infiniteportalsfixes.selftest");
    private static final int TIMEOUT = 400;
    private final List<String> failures = new ArrayList<String>();
    private final MinecraftServer server;
    /** Null once what it waits for has happened, else what is still missing. */
    private Wait waiting = () -> null;
    private int tick;

    private interface Wait {
        String missing();
    }

    private SelfTest(MinecraftServer server) {
        this.server = server;
    }

    static void start(MinecraftServer server) {
        MinecraftForge.EVENT_BUS.register(new SelfTest(server));
    }

    private void check(boolean condition, String message) {
        if (!condition) failures.add(message);
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || tick < 0) return;
        if (++tick == 1) {
            try {
                setup();
            } catch (Throwable error) {
                failures.add("setup threw " + error);
                error.printStackTrace();
            }
            return;
        }
        String missing = waiting.missing();
        if (missing == null || tick > TIMEOUT) {
            if (missing != null) failures.add(missing);
            tick = -1;
            String result = failures.isEmpty() ? "PASS" : "FAIL\n" + String.join("\n", failures);
            System.out.println("infiniteportalsfixes self test: " + result);
            try {
                Files.write(Paths.get("selftest-result.txt"), (result + "\n").getBytes(StandardCharsets.UTF_8));
            } catch (IOException error) {
                error.printStackTrace();
            }
            server.initiateShutdown();
        }
    }

    private void setup() {
        final WorldServer overworld = server.getWorld(0);
        long seed = overworld.getSeed();
        // A world of TNT under lava, and one of leaves that decay.
        check(net.minecraft.block.Block.getBlockFromName("infiniteportals:book_box") == null && net.minecraft.block.Block.getBlockFromName("infiniteportals:cursor") != null,
            "the book box is still there");
        check(!Playable.test(2135794418, seed) && !Playable.test(274681443, seed), "unplayable dimension let through");
        String phrase = Phrases.random(new Random(1), seed);
        check(Playable.test(DimHash.of(phrase), seed), "name with an unplayable dimension: " + phrase);
        //? if >=1.8 {
        check(Item.getByNameOrId("infiniteportalsfixes:seeded_flint_and_steel") == SeededFlintAndSteel.ITEM, "item not registered");
        //?} else
        /*check(Item.itemRegistry.getObject("infiniteportalsfixes:seeded_flint_and_steel") == SeededFlintAndSteel.ITEM, "item not registered");*/
        //? if >=1.12 {
        check(CraftingManager.getRecipe(new ResourceLocation("infiniteportalsfixes", "seeded_flint_and_steel")) != null, "no recipe");
        //?} else {
        /*boolean recipe = false;
        for (Object each : CraftingManager.getInstance().getRecipeList()) {
            ItemStack output = ((IRecipe) each).getRecipeOutput();
            if (output != null && output.getItem() == SeededFlintAndSteel.ITEM) recipe = true;
        }
        check(recipe, "no recipe");
        *///?}

        // A fake player may use no command that needs a permission; the console may use all.
        FakePlayer player = FakePlayerFactory.getMinecraft(overworld);
        ICommand warp = (ICommand) server.getCommandManager().getCommands().get("warp");
        //? if >=1.9 {
        check(warp != null && !warp.checkPermission(server, player) && warp.checkPermission(server, server), "/warp not for operators only");
        //?} else
        /*check(warp != null && !warp.canCommandSenderUseCommand(player) && warp.canCommandSenderUseCommand(server), "/warp not for operators only");*/

        ItemStack stack = new ItemStack(SeededFlintAndSteel.ITEM);
        SeededFlintAndSteel.setPhrase(stack, phrase);
        // The seed is written below the name, and only a stack with a seed shines.
        check(!stack.getDisplayName().equals(phrase), "the seed took the item's name");
        check(SeededFlintAndSteel.ITEM.hasEffect(stack) && !SeededFlintAndSteel.ITEM.hasEffect(new ItemStack(SeededFlintAndSteel.ITEM)), "shine does not follow the seed");
        player.inventory.setInventorySlotContents(player.inventory.currentItem, stack);
        Block neither = Block.getBlockFromName("infiniteportals:neither_portal");
        // Near spawn, whose chunks stay loaded.
        //? if >=1.8 {
        BlockPos base = overworld.getSpawnPoint().add(16, 0, 16).up(200 - overworld.getSpawnPoint().getY());
        // Lighting an obsidian frame with a seeded flint and steel makes a neither portal to its seed.
        frame(overworld, base, Blocks.AIR.getDefaultState());
        BlockPos floor = base.add(1, 0, 0);
        //? if >=1.11 {
        SeededFlintAndSteel.ITEM.onItemUse(player, overworld, floor, EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1.0F, 0.5F);
        //?} else if >=1.9 {
        /*SeededFlintAndSteel.ITEM.onItemUse(stack, player, overworld, floor, EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1.0F, 0.5F);
        *///?} else
        /*SeededFlintAndSteel.ITEM.onItemUse(stack, player, overworld, floor, EnumFacing.UP, 0.5F, 1.0F, 0.5F);*/
        for (int x = 1; x < 3; x++) for (int y = 1; y < 4; y++) {
            BlockPos pos = base.add(x, y, 0);
            check(overworld.getBlockState(pos).getBlock() == neither && dimension(overworld.getTileEntity(pos)) == DimHash.of(phrase),
                "no neither portal to " + phrase + " at " + pos + ": " + overworld.getBlockState(pos));
        }

        // A book thrown into a nether portal goes through like any item, and the portal stays as it was.
        final BlockPos nether = base.add(0, 0, 16);
        frame(overworld, nether, Blocks.PORTAL.getDefaultState().withProperty(BlockPortal.AXIS, EnumFacing.Axis.X));
        final EntityItem book = throwBook(overworld, nether.getX() + 1, nether.getY() + 1, nether.getZ());
        waiting = () -> {
            for (int x = 1; x < 3; x++) for (int y = 1; y < 4; y++) {
                if (overworld.getBlockState(nether.add(x, y, 0)).getBlock() != Blocks.PORTAL) return "a book changed the nether portal";
            }
            return book.isDead && inNether() ? null : "book did not go through the portal: " + book + (book.isDead ? ", gone" : "");
        };
        //?} else {
        /*final int x = overworld.getSpawnPoint().posX + 16, y = 200, z = overworld.getSpawnPoint().posZ + 16;
        frame(overworld, x, y, z, Blocks.AIR, 0);
        SeededFlintAndSteel.ITEM.onItemUse(stack, player, overworld, x + 1, y, z, 1, 0.5F, 1.0F, 0.5F);
        for (int i = 1; i < 3; i++) for (int j = 1; j < 4; j++) {
            check(overworld.getBlock(x + i, y + j, z) == neither && dimension(overworld.getTileEntity(x + i, y + j, z)) == DimHash.of(phrase),
                "no neither portal to " + phrase + " at " + (x + i) + " " + (y + j) + ": " + overworld.getBlock(x + i, y + j, z));
        }

        final int nether = z + 16;
        frame(overworld, x, y, nether, Blocks.PORTAL, 1);
        final EntityItem book = throwBook(overworld, x + 1, y + 1, nether);
        waiting = () -> {
            for (int i = 1; i < 3; i++) for (int j = 1; j < 4; j++) {
                if (overworld.getBlock(x + i, y + j, nether) != Blocks.PORTAL) return "a book changed the nether portal";
            }
            return book.isDead && inNether() ? null : "book did not go through the portal: " + book + (book.isDead ? ", gone" : "");
        };
        *///?}
    }

    /** The dimension a neither portal block leads to, as its block entity saves it. */
    private static int dimension(TileEntity tile) {
        if (tile == null) return -1;
        NBTTagCompound tag = new NBTTagCompound();
        tile.writeToNBT(tag);
        return tag.getInteger("Dimension");
    }

    /** Forge unloads a dimension nobody is in and loads it anew, so the nether is looked up each time. */
    private boolean inNether() {
        WorldServer nether = server.getWorld(-1);
        for (Object each : nether.loadedEntityList) {
            if (each instanceof EntityItem && ((EntityItem) each).getItem().getItem() == Items.WRITABLE_BOOK) return true;
        }
        return false;
    }

    //? if >=1.8 {
    /** An obsidian frame with a two by three opening along x, filled with {@code inside}. */
    private static void frame(World world, BlockPos base, IBlockState inside) {
        for (int x = 0; x < 4; x++) for (int y = 0; y < 5; y++) {
            boolean edge = x == 0 || x == 3 || y == 0 || y == 4;
            world.setBlockState(base.add(x, y, 0), edge ? Blocks.OBSIDIAN.getDefaultState() : inside, 18);
        }
    }
    //?} else {
    /*/^* An obsidian frame with a two by three opening along x, filled with this block and metadata. ^/
    private static void frame(World world, int x, int y, int z, Block inside, int meta) {
        for (int i = 0; i < 4; i++) for (int j = 0; j < 5; j++) {
            boolean edge = i == 0 || i == 3 || j == 0 || j == 4;
            world.setBlock(x + i, y + j, z, edge ? Blocks.OBSIDIAN : inside, edge ? 0 : meta, 2);
        }
    }
    *///?}

    private static EntityItem throwBook(World world, int x, int y, int z) {
        ItemStack book = new ItemStack(Items.WRITABLE_BOOK);
        NBTTagList pages = new NBTTagList();
        pages.appendTag(new NBTTagString("hello world"));
        book.setTagInfo("pages", pages);
        EntityItem item = new EntityItem(world, x + 0.5, y + 0.2, z + 0.5, book);
        item.motionX = item.motionY = item.motionZ = 0.0;
        world.spawnEntity(item);
        return item;
    }
}
