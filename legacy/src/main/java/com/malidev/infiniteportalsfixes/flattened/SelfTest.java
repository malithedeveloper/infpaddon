package com.malidev.infiniteportalsfixes.flattened;

import com.malidev.infiniteportals.core.DimHash;
import com.malidev.infiniteportalsfixes.common.Phrases;
import com.malidev.infiniteportalsfixes.common.Playable;
import com.mojang.brigadier.tree.CommandNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.dimension.DimensionType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Run with -Dinfiniteportalsfixes.selftest=true on a dedicated server: checks the addon in a running game, writes PASS
 * or FAIL and the failures to selftest-result.txt and stops the server.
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
        final WorldServer overworld = server.getWorld(DimensionType.OVERWORLD);
        long seed = overworld.getSeed();
        // A world of TNT under lava, and one of leaves that decay.
        check(!Playable.test(2135794418, seed) && !Playable.test(274681443, seed), "unplayable dimension let through");
        String phrase = Phrases.random(new Random(1), seed);
        check(Playable.test(DimHash.of(phrase), seed), "name with an unplayable dimension: " + phrase);
        ResourceLocation id = new ResourceLocation("infiniteportalsfixes", "seeded_flint_and_steel");
        check(ForgeRegistries.ITEMS.getValue(id) == SeededFlintAndSteel.ITEM, "item not registered");
        check(!ForgeRegistries.BLOCKS.containsKey(new net.minecraft.util.ResourceLocation("infiniteportals", "book_box"))
            && !ForgeRegistries.ITEMS.containsKey(new net.minecraft.util.ResourceLocation("infiniteportals", "book_box"))
            && ForgeRegistries.BLOCKS.containsKey(new net.minecraft.util.ResourceLocation("infiniteportals", "cursor")), "the book box is still there");
        check(server.getRecipeManager().getRecipe(id) != null, "no recipe");
        CommandNode<CommandSource> warp = server.getCommandManager().getDispatcher().getRoot().getChild("warp");
        check(warp != null && !warp.canUse(server.getCommandSource().withPermissionLevel(0)) && warp.canUse(server.getCommandSource().withPermissionLevel(2)),
            "/warp not for operators only");

        // Lighting an obsidian frame with a seeded flint and steel makes a neither portal to its seed. Near spawn,
        // whose chunks stay loaded.
        BlockPos base = overworld.getSpawnPoint().add(16, 0, 16).up(200 - overworld.getSpawnPoint().getY());
        frame(overworld, base, Blocks.AIR.getDefaultState());
        ItemStack stack = new ItemStack(SeededFlintAndSteel.ITEM);
        SeededFlintAndSteel.setPhrase(stack, phrase);
        // The seed is written below the name, and only a stack with a seed shines.
        check(!stack.getDisplayName().getString().equals(phrase), "the seed took the item's name");
        check(SeededFlintAndSteel.ITEM.hasEffect(stack) && !SeededFlintAndSteel.ITEM.hasEffect(new ItemStack(SeededFlintAndSteel.ITEM)), "shine does not follow the seed");
        FakePlayer player = FakePlayerFactory.getMinecraft(overworld);
        player.inventory.setInventorySlotContents(player.inventory.currentItem, stack);
        SeededFlintAndSteel.ITEM.onItemUse(new ItemUseContext(player, stack, base.add(1, 0, 0), EnumFacing.UP, 0.5F, 1.0F, 0.5F));
        for (int x = 1; x < 3; x++) for (int y = 1; y < 4; y++) {
            BlockPos pos = base.add(x, y, 0);
            IBlockState state = overworld.getBlockState(pos);
            check(state.getBlock().getRegistryName().toString().equals("infiniteportals:neither_portal") && dimension(overworld.getTileEntity(pos)) == DimHash.of(phrase),
                "no neither portal to " + phrase + " at " + pos + ": " + state);
        }

        // A book thrown into a nether portal goes through like any item, and the portal stays as it was.
        final BlockPos nether = base.add(0, 0, 16);
        frame(overworld, nether, Blocks.NETHER_PORTAL.getDefaultState().with(BlockPortal.AXIS, EnumFacing.Axis.X));
        final EntityItem book = throwBook(overworld, nether.add(1, 1, 0));
        final WorldServer netherWorld = server.getWorld(DimensionType.NETHER);
        waiting = () -> {
            for (int x = 1; x < 3; x++) for (int y = 1; y < 4; y++) {
                if (overworld.getBlockState(nether.add(x, y, 0)).getBlock() != Blocks.NETHER_PORTAL) return "a book changed the nether portal";
            }
            return !book.isAlive() && inNether(netherWorld) ? null : "book did not go through the portal";
        };
    }

    /** The dimension a neither portal block leads to, as its block entity saves it. */
    private static int dimension(TileEntity tile) {
        return tile == null ? -1 : tile.write(new NBTTagCompound()).getInt("Dimension");
    }

    private static boolean inNether(WorldServer nether) {
        for (Entity each : nether.loadedEntityList) {
            if (each instanceof EntityItem && ((EntityItem) each).getItem().getItem() == Items.WRITABLE_BOOK) return true;
        }
        return false;
    }

    /** An obsidian frame with a two by three opening along x, filled with {@code inside}. */
    private static void frame(World world, BlockPos base, IBlockState inside) {
        for (int x = 0; x < 4; x++) for (int y = 0; y < 5; y++) {
            boolean edge = x == 0 || x == 3 || y == 0 || y == 4;
            world.setBlockState(base.add(x, y, 0), edge ? Blocks.OBSIDIAN.getDefaultState() : inside, 18);
        }
    }

    private static EntityItem throwBook(World world, BlockPos at) {
        ItemStack book = new ItemStack(Items.WRITABLE_BOOK);
        NBTTagList pages = new NBTTagList();
        pages.add(new NBTTagString("hello world"));
        book.setTagInfo("pages", pages);
        EntityItem item = new EntityItem(world, at.getX() + 0.5, at.getY() + 0.2, at.getZ() + 0.5, book);
        item.motionX = item.motionY = item.motionZ = 0.0;
        world.spawnEntity(item);
        return item;
    }
}
