package com.malidev.infiniteportalsfixes.flattened;

import com.malidev.infiniteportals.core.DimHash;
import com.malidev.infiniteportalsfixes.common.Phrases;
import java.lang.reflect.Method;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

/** The seeded flint and steel of the legacy package, for Minecraft 1.13.2. */
public final class SeededFlintAndSteel extends ItemFlintAndSteel {
    static final SeededFlintAndSteel ITEM = new SeededFlintAndSteel();
    private static final String PHRASE = "phrase";
    private static Method fill;

    private SeededFlintAndSteel() {
        super(new Item.Properties().defaultMaxDamage(64).group(ItemGroup.TOOLS));
        setRegistryName("infiniteportalsfixes", "seeded_flint_and_steel");
    }

    /** The stack's seed, or null before it has one. */
    static String phrase(ItemStack stack) {
        NBTTagCompound tag = stack.getTag();
        String phrase = tag == null ? "" : tag.getString(PHRASE);
        return phrase.isEmpty() ? null : phrase;
    }

    static void setPhrase(ItemStack stack, String phrase) {
        stack.getOrCreateTag().putString(PHRASE, phrase);
    }

    /** Gives the stack a seed on the server if it has none yet. */
    private static void named(ItemStack stack, World world) {
        if (!world.isRemote && phrase(stack) == null) setPhrase(stack, Phrases.random(new Random(world.rand.nextLong()), world.getSeed()));
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return phrase(stack) != null;
    }

    /** The seed, below the name, in gray. */
    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void addInformation(ItemStack stack, World world, java.util.List<ITextComponent> lines, net.minecraft.client.util.ITooltipFlag flag) {
        if (phrase(stack) != null) lines.add(new TextComponentString("\u00a77" + phrase(stack)));
    }

    @Override
    public void onCreated(ItemStack stack, World world, EntityPlayer player) {
        named(stack, world);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        named(stack, world);
    }

    @Override
    public EnumActionResult onItemUse(ItemUseContext context) {
        World world = context.getWorld();
        // Read before lighting: the last use breaks the stack.
        String phrase = phrase(context.getItem());
        BlockPos fire = context.getPos().offset(context.getFace());
        EnumActionResult result = super.onItemUse(context);
        IBlockState lit = world.getBlockState(fire);
        if (!world.isRemote && phrase != null && lit.getBlock() == Blocks.NETHER_PORTAL) fill(world, fire, lit, DimHash.of(phrase));
        return result;
    }

    /** The port's flood fill that turns a nether portal into a neither portal. It is not public, so it is looked up. */
    private static void fill(Object... arguments) {
        try {
            if (fill == null) {
                for (Method method : Class.forName("com.malidev.infiniteportals.flattened.NeitherPortal").getDeclaredMethods()) {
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
