package com.malidev.infiniteportalsfixes;

import com.malidev.infiniteportals.core.DimHash;
import com.malidev.infiniteportalsfixes.common.Phrases;
import com.malidev.infiniteportals.block.NeitherPortalBlock;
import java.lang.reflect.Method;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
//?}

/**
 * A flint and steel with a seed of its own, written below its name. It lights fires like any other, and a nether
 * portal it lights becomes a neither portal to the dimension of its seed. Each one gets its seed when it is crafted,
 * or when it first turns up in an inventory, one whose dimension is fit to visit (see Phrases), and then shines like
 * an enchanted item.
 */
public class SeededFlintAndSteel extends FlintAndSteelItem {
    public static Item ITEM;
    private static final String PHRASE = "phrase";
    private static Method fill;

    public SeededFlintAndSteel(Item.Properties properties) {
        super(properties);
    }

    /** The stack's seed, or null before it has one. Item data moved from the stack's tag to its components in 1.20.5. */
    public static String phrase(ItemStack stack) {
        //? if >=1.21.5 {
        /*CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        String phrase = data == null ? "" : data.copyTag().getStringOr(PHRASE, "");
        *///?} else if >=1.20.5 {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        String phrase = data == null ? "" : data.copyTag().getString(PHRASE);
        //?} else {
        /*net.minecraft.nbt.CompoundTag tag = stack.getTag();
        String phrase = tag == null ? "" : tag.getString(PHRASE);
        *///?}
        return phrase.isEmpty() ? null : phrase;
    }

    public static void setPhrase(ItemStack stack, String phrase) {
        //? if >=1.20.5 {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(PHRASE, phrase));
        //?} else {
        /*stack.getOrCreateTag().putString(PHRASE, phrase);
        *///?}
    }

    /** Gives the stack a seed on the server if it has none yet. */
    private static void name(ItemStack stack, Level level) {
        if (level.isClientSide() || phrase(stack) != null) return;
        ServerLevel server = (ServerLevel) level;
        // The port builds a dimension from the overworld's seed; before 1.16 every level had that seed.
        //? if >=1.16 {
        long seed = server.getServer().overworld().getSeed();
        //?} else {
        /*long seed = server.getSeed();
        *///?}
        setPhrase(stack, Phrases.random(new Random(server.getRandom().nextLong()), seed));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        // Read before lighting: the last use breaks the stack.
        String phrase = phrase(context.getItemInHand());
        BlockPos fire = context.getClickedPos().relative(context.getClickedFace());
        InteractionResult result = super.useOn(context);
        BlockState lit = level.getBlockState(fire);
        if (!level.isClientSide() && phrase != null && lit.getBlock() == Blocks.NETHER_PORTAL) {
            fill(level, fire, lit, DimHash.of(phrase));
        }
        return result;
    }

    /**
     * The port's flood fill that turns a nether portal into a neither portal. It is private, so it is looked up; an
     * accessor mixin on the port's block would make Forge 1.14.4 load the game's nether portal block too early.
     */
    private static void fill(Object... arguments) {
        try {
            if (fill == null) {
                for (Method method : NeitherPortalBlock.class.getDeclaredMethods()) {
                    if (method.getName().equals("fill")) fill = method;
                }
                if (fill == null) throw new NoSuchMethodException("NeitherPortalBlock.fill");
                fill.setAccessible(true);
            }
            fill.invoke(null, arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("This Infinite Portals Port has no NeitherPortalBlock.fill", e);
        }
    }

    // 1.21.5 passes the crafting player's level through the player, and ticks items in inventories on servers only.
    //? if >=1.21.5 {
    /*@Override
    public void onCraftedBy(ItemStack stack, Player player) {
        name(stack, player.level());
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, net.minecraft.world.entity.EquipmentSlot slot) {
        name(stack, level);
    }
    *///?} else {
    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        name(stack, level);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        name(stack, level);
    }
    //?}

    @Override
    public boolean isFoil(ItemStack stack) {
        return phrase(stack) != null;
    }

    /** The seed, below the name. */
    //? if >=1.21.5 {
    /*@Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> lines, TooltipFlag flag) {
        String phrase = phrase(stack);
        if (phrase != null) lines.accept(line(phrase));
    }
    *///?} else if >=1.20.5 {
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, java.util.List<Component> lines, TooltipFlag flag) {
        String phrase = phrase(stack);
        if (phrase != null) lines.add(line(phrase));
    }
    //?} else {
    /*@Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<Component> lines, TooltipFlag flag) {
        String phrase = phrase(stack);
        if (phrase != null) lines.add(line(phrase));
    }
    *///?}

    private static Component line(String phrase) {
        //? if >=1.19 {
        return Component.literal(phrase).withStyle(ChatFormatting.GRAY);
        //?} else {
        /*return new net.minecraft.network.chat.TextComponent(phrase).withStyle(ChatFormatting.GRAY);
        *///?}
    }
}
