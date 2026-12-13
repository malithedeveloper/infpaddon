package com.malidev.infiniteportalsfixes.common;

import com.malidev.infiniteportals.core.GeneratedDimension;
import com.malidev.infiniteportals.core.InfiniteDimension;
import com.malidev.infiniteportals.core.gen.ChunkWriter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Which dimensions a seeded flint and steel may lead to: none that cannot be played and none that slow the game
 * down. The port's terrain itself generates quickly; what hurts is a whole world of a block that reacts once a
 * player comes near, a lava sea beside things that burn, and a world with nothing to stand on.
 */
public final class Playable {
    /** Blocks no world may be built of. */
    private static final Set<String> NEVER = new HashSet<String>(Arrays.asList(
        "minecraft:tnt",            // the first fire blows up the world
        "minecraft:magma_block",    // burns whoever stands anywhere
        "minecraft:frosted_ice",    // melts in daylight and floods everything below
        "minecraft:observer",       // any change sends a pulse through the whole ground
        "minecraft:barrier",        // cannot be seen
        "minecraft:bedrock",        // cannot be dug
        "minecraft:glass", "minecraft:ice", "minecraft:slime_block"));
    /** Burn when lava is near. Crimson and warped wood does not. */
    private static final Set<String> FLAMMABLE = new HashSet<String>(Arrays.asList(
        "minecraft:hay_block", "minecraft:dried_kelp_block", "minecraft:target", "minecraft:coal_block", "minecraft:bookshelf"));

    private Playable() {}

    /** Whether dimension {@code id} of a world with this seed is fit to visit. */
    public static boolean test(int id, long seed) {
        InfiniteDimension dimension = InfiniteDimension.of(id, seed, InfiniteDimension.WorldType.NORMAL, true);
        // The hand-made dimensions are the snapshot's jokes; their numbers are not reached by chance anyway.
        if (!(dimension instanceof GeneratedDimension)) return false;
        GeneratedDimension.Terrain terrain = ((GeneratedDimension) dimension).terrain;
        String ground = block(terrain.defaultBlock), fluid = block(terrain.defaultFluid);
        if (never(ground) || never(fluid)) return false;
        boolean lava = fluid.equals("minecraft:lava"), water = fluid.equals("minecraft:water");
        if (lava && flammable(ground)) return false;
        // Pistons in a world of redstone blocks move as soon as anything nearby changes.
        if (pair(ground, fluid, "minecraft:redstone_block", "minecraft:piston") || pair(ground, fluid, "minecraft:redstone_block", "minecraft:sticky_piston")) return false;
        if (terrain.kind == GeneratedDimension.Terrain.Kind.SURFACE && (lava || water)) {
            int under = 0, total = 0;
            for (int x = -1024; x <= 1024; x += 256) {
                for (int z = -1024; z <= 1024; z += 256, total++) if (dimension.baseHeight(x, z, true) < dimension.seaLevel()) under++;
            }
            // A lava sea sets the land beside it on fire; a world of water has no land.
            if (lava ? under * 4 > total : under * 20 > total * 17) return false;
        }
        // Fluid the terrain leaves next to air flows as soon as a chunk loads.
        final int[] flowing = {0};
        ChunkWriter counter = new ChunkWriter() {
            @Override public void set(int x, int y, int z, int state) {}
            @Override public void fluidTick(int x, int y, int z) { flowing[0]++; }
        };
        for (int chunk = 0; chunk < 4; chunk++) dimension.fill(chunk & 1, chunk >> 1, counter);
        return flowing[0] <= 4 * 128;
    }

    private static String block(String state) {
        int properties = state.indexOf('[');
        return properties < 0 ? state : state.substring(0, properties);
    }

    private static boolean never(String block) {
        // Leaves of the terrain are not persistent: near a player they all decay into dropped items. Infested blocks
        // fill the world with silverfish, and see-through ground makes the client draw every cave.
        return NEVER.contains(block) || block.endsWith("_leaves") || block.startsWith("minecraft:infested_") || block.endsWith("_stained_glass");
    }

    private static boolean flammable(String block) {
        if (FLAMMABLE.contains(block) || block.endsWith("_wool")) return true;
        return (block.endsWith("_planks") || block.endsWith("_log") || block.endsWith("_wood")) && !block.contains("crimson") && !block.contains("warped");
    }

    private static boolean pair(String a, String b, String one, String other) {
        return a.equals(one) && b.equals(other) || a.equals(other) && b.equals(one);
    }
}
