package com.malidev.infiniteportalsfixes.legacy;

import com.malidev.infiniteportals.core.DimHash;
import com.malidev.infiniteportalsfixes.common.Phrases;
import java.lang.reflect.Method;
import java.util.Random;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
//? if >=1.8 {
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
//?}
//? if >=1.9 {
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
//?}

/**
 * A flint and steel with a seed of its own, written below its name, as in the main build. It lights fires like any
 * other, and a nether portal it lights becomes a neither portal to the dimension of its seed. Each one gets its seed
 * when it is crafted, or when it first turns up in an inventory, one whose dimension is fit to visit (see Phrases),
 * and then shines like an enchanted item.
 */
public final class SeededFlintAndSteel extends ItemFlintAndSteel {
    static final SeededFlintAndSteel ITEM = new SeededFlintAndSteel();
    private static final String PHRASE = "phrase";
    private static Method fill;

    private SeededFlintAndSteel() {
        setTranslationKey("infiniteportalsfixes.seeded_flint_and_steel");
        setCreativeTab(CreativeTabs.TOOLS);
        //? if >=1.9 {
        setRegistryName(new ResourceLocation("infiniteportalsfixes", "seeded_flint_and_steel"));
        //?}
        //? if <1.8 {
        /*setTextureName("infiniteportalsfixes:seeded_flint_and_steel");
        *///?}
    }

    /** The stack's seed, or null before it has one. */
    static String phrase(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        String phrase = tag == null ? "" : tag.getString(PHRASE);
        return phrase.isEmpty() ? null : phrase;
    }

    static void setPhrase(ItemStack stack, String phrase) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound().setString(PHRASE, phrase);
    }

    /** Gives the stack a seed on the server if it has none yet. */
    private static void named(ItemStack stack, World world) {
        if (!world.isRemote && phrase(stack) == null) setPhrase(stack, Phrases.random(new Random(world.rand.nextLong()), world.getSeed()));
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return phrase(stack) != null;
    }

    // The seed, below the name, in gray.
    //? if >=1.12 {
    @Override
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public void addInformation(ItemStack stack, World world, java.util.List<String> lines, net.minecraft.client.util.ITooltipFlag flag) {
        if (phrase(stack) != null) lines.add("\u00a77" + phrase(stack));
    }
    //?} else if >=1.8 {
    /*@Override
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List<String> lines, boolean advanced) {
        if (phrase(stack) != null) lines.add("\u00a77" + phrase(stack));
    }
    *///?} else {
    /*@Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List lines, boolean advanced) {
        if (phrase(stack) != null) lines.add("\u00a77" + phrase(stack));
    }
    *///?}

    @Override
    public void onCreated(ItemStack stack, World world, EntityPlayer player) {
        named(stack, world);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        named(stack, world);
    }

    // The seed is read before lighting: the last use breaks the stack.
    //? if >=1.11 {
    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        String phrase = phrase(player.getHeldItem(hand));
        EnumActionResult result = super.onItemUse(player, world, pos, hand, facing, hitX, hitY, hitZ);
        light(world, pos.offset(facing), phrase);
        return result;
    }
    //?} else if >=1.9 {
    /*@Override
    public EnumActionResult onItemUse(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        String phrase = phrase(stack);
        EnumActionResult result = super.onItemUse(stack, player, world, pos, hand, facing, hitX, hitY, hitZ);
        light(world, pos.offset(facing), phrase);
        return result;
    }
    *///?} else if >=1.8 {
    /*@Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ) {
        String phrase = phrase(stack);
        boolean result = super.onItemUse(stack, player, world, pos, side, hitX, hitY, hitZ);
        light(world, pos.offset(side), phrase);
        return result;
    }
    *///?} else {
    /*@Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        String phrase = phrase(stack);
        boolean result = super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
        // The fire goes beside the clicked face: down, up, north, south, west or east.
        int[][] beside = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
        int[] to = beside[side];
        if (!world.isRemote && phrase != null && world.getBlock(x + to[0], y + to[1], z + to[2]) == Blocks.PORTAL) {
            fill(world, x + to[0], y + to[1], z + to[2], DimHash.of(phrase));
        }
        return result;
    }
    *///?}
    //? if >=1.8 {

    private static void light(World world, BlockPos fire, String phrase) {
        if (world.isRemote || phrase == null) return;
        IBlockState lit = world.getBlockState(fire);
        if (lit.getBlock() == Blocks.PORTAL) fill(world, fire, lit, DimHash.of(phrase));
    }
    //?}

    /** The port's flood fill that turns a nether portal into a neither portal. It is not public, so it is looked up. */
    private static void fill(Object... arguments) {
        try {
            if (fill == null) {
                for (Method method : Class.forName("com.malidev.infiniteportals.legacy.NeitherPortal").getDeclaredMethods()) {
                    if (method.getName().equals("fill")) fill = method;
                }
                if (fill == null) throw new NoSuchMethodException("NeitherPortal.fill");
                fill.setAccessible(true);
            }
            fill.invoke(null, arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("This Infinite Portals Port has no NeitherPortal.fill", e);
        }
    }
}
