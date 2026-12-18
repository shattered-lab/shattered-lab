// SPDX-License-Identifier: GPL-3.0-or-later
// Ported from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien;

/** Shared balance constants and corrupted diagnostic lines. No game dependencies. */
public final class AlienGuardianProtocol {
    private AlienGuardianProtocol() {}
    public static final int HEALTH=750, PHASE_HEALTH=100;
    public static final int BLAST_DELAY=2, BLAST_PERIOD=3, SUMMON_PERIOD=4;
    public static final int FIRST_PHASE_CAP=8, EMERGENCY_CAP=16;
    public static final float EMERGENCY_RESISTANCE=.5f;
    public static int healthFloor(boolean emergency,boolean started){return !emergency||!started?PHASE_HEALTH:0;}
}
