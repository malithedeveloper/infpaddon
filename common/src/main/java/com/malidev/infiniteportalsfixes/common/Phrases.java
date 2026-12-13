package com.malidev.infiniteportalsfixes.common;

import com.malidev.infiniteportals.core.DimHash;
import java.util.Random;

/**
 * The names of seeded flints and steels. A name is four words, like a wallet's seed phrase but made of words that
 * mean something together. The dimension it lights a portal to is the port's hash of the name, the same number a
 * book with that text led to, so {@code /warp} with the name goes there too.
 */
public final class Phrases {
    private static final String[] ADJECTIVES = (
        "amber ancient ashen autumn azure bitter blazing bleak bold brave bright broken bronze burning calm carved cinder clear cobalt cold "
        + "copper crimson crooked crystal curious dark dawning deep distant dreaming drifting dusky dusty eager early eastern ebony echoing elder emerald "
        + "empty endless faded fallen far feral fierce fiery floating foggy forgotten frozen gentle gilded gleaming gloomy golden grand gray green hidden "
        + "hollow humble icy idle inner iron ivory jade lazy lonely lost loud lucky lunar marble mellow merry midnight misty molten mossy mute narrow nimble "
        + "noble northern obsidian odd old pale patient quiet rapid restless rising roaming rosy rusty sacred scarlet secret shadowed shining silent silver "
        + "sleeping slow smoky solar southern spiral stark still stormy sunken swift tidal tiny twin velvet violet wandering western wild winding wintry wise").split(" ");
    private static final String[] NOUNS = (
        "abyss acorn anchor anvil apple arch arrow aurora badger banner basin beacon bear bell birch blossom bone bramble bridge brook candle canyon "
        + "castle cave cedar chalice cliff cloud comet crane crow crown delta desert dune eagle ember falcon fern field flame forest fox frost garden "
        + "gate glacier grove harbor hare harvest hawk heart hill horizon island ivy jungle kettle lagoon lake lantern leaf lighthouse lily lion lotus marsh "
        + "meadow mirror moon moth mountain oak ocean orchard owl palace path pearl pebble pine planet plain pond prairie quarry raven reef ridge river rock "
        + "root ruin sail sand sea seed shell shore sky snow spark spire spring star stone storm stream summit sun swamp thorn thunder tide tower trail tree "
        + "valley vine volcano wave well whale willow wind wolf wren").split(" ");

    private Phrases() {}

    /** A new name whose dimension is playable in a world with this seed (see {@link Playable}). */
    public static String random(Random random, long seed) {
        for (int tries = 1; ; tries++) {
            String phrase = word(random, ADJECTIVES) + " " + word(random, NOUNS) + " " + word(random, ADJECTIVES) + " " + word(random, NOUNS);
            // ponytail: about two names in three pass; a thousand misses in a row would mean the test rejects everything.
            if (Playable.test(DimHash.of(phrase), seed) || tries == 1000) return phrase;
        }
    }

    private static String word(Random random, String[] words) {
        return words[random.nextInt(words.length)];
    }
}
