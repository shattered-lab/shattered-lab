/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune;

/** What a monster's shape lets the Kitsune do. Some monsters have more than one of these. */
enum Power {

    //always on
    /** Monsters notice her later, sleeping ones don't at all. Surprise attacks are stronger. */
    SNEAKY,
    /** Hits make monsters bleed a bit. */
    BLEED,
    DODGE,
    /** The first hit on every monster is stronger. */
    FIRST_HIT,
    /** The weapon reaches a tile further. */
    REACH,
    FLY,
    /** A fly joins her whenever she's hurt. */
    FLIES,
    /** At everything: walking, attacking, dodging. */
    FAST,
    /** Only at attacking. */
    QUICK,
    /** Only at walking, or flying. */
    SWIFT,
    SHELL,
    /** Takes a bit less damage. */
    TOUGH,
    /** Takes a lot less damage. */
    STURDY,
    /** Hits get smaller, big ones the most. */
    SQUISH,
    /** Hits leave acid. */
    ACID,
    /** Hits can poison. */
    POISON,
    /** Hurting her up close hurts. */
    THORNS,
    DRAIN,
    RAGE,
    TOUGH_RAGE,
    FIRE,
    COLD,
    SHOCK,
    CHAOS,
    BLOCK,
    QUICK_BLOCK,
    CHARM,
    /** Hits from afar, but nothing next to her. */
    STING,
    /** Steals more than just the loot: eyesight, and she leaves some poison. */
    BLIND,
    /** Most hits go right through her, but the first that doesn't ends it. */
    GHOSTLY,
    /** Everything she has equipped is one level better. */
    FINE_GEAR,
    /** Monsters drop more, and something extra like with a ring of wealth. */
    LUCKY,
    /** The same, but more. */
    LUCKIER,
    /** Even more. */
    LUCKIEST,
    /** Invisible until she attacks, and again once nobody sees her. */
    INVISIBLE,
    /** Other bees think she's one of them. */
    HIVE,
    /** Flies through the blacksmith's crystals. */
    CRYSTAL,

    //with a button
    STEAL(1),
    LIGHTNING(3),
    CHAIN(1),
    SKELETON(1),
    WRAITH(1),
    WEAKEN(3),
    EXPOSE(3),
    HEX(3),
    WEB(1),
    GAS(1),
    ACID_GAS(1),
    GHOUL(1),
    DARK_BOLT(3),
    TELEPORT(1),
    BEAM(1),
    LEAP(1),
    BEE(1),
    LASER(3),
    FIRE_BOLT(3),
    FROST_BOLT(3),
    SHOCK_BOLT(3),
    CHAOS_BOLT(3),
    BLINK(1);

    /** Needs a tap, see {@link Tricks}. */
    final boolean trick;
    /** How often she can do it until it takes charges, each time she changes. */
    final int free;

    Power() {
        this(0);
    }

    Power(int free) {
        this.free = free;
        trick = free > 0;
    }
}
