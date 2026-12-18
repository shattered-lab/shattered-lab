/*
 * Shattered Lab, content pack "Antiworld: Barber Catacombs".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Catacombs: what the floors of the Barber's Catacombs share (the static parts of the fork's CatacombContent and
 * CatacombLevel): where they are on the rat route, their look, and the blast hook. The fork's catacombs have a
 * terrain of their own, cracked masonry (solid, blocks sight, and a blast breaks it into a decorated floor); here it
 * is the game's invisible decoration tile, kept as cracked by the floor and drawn by CatacombCracks. A bomb finds it
 * through blast(), called from Bomb.explode.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;

public final class Catacombs {

	private Catacombs(){}

	//depths 21 to 25 of the rat route (branch 17), below the Smith of Indor's furnace
	public static final int FIRST = 21, BOSS = 25;

	public static final int COLOR1 = 0x394246, COLOR2 = 0x767c78;

	//the catacombs are dark: the hero sees two cells
	public static final int VIEW = 2;

	public static final String SPRITES = "sprites/packs/antiworld_barber/";
	public static final String ENV = "environment/packs/antiworld_barber/";
	public static final String TILES = ENV + "tiles_barber_catacombs.png";

	//the cracked masonry's tile on the floors' tile sheet (the fork's DungeonTerrainTilemap)
	public static final int TILE_CRACKED = 272;

	//Bomb.explode, before the blast spreads: on a catacomb floor the blast breaks the cracked masonry in its reach,
	//so it goes on through the gaps as the fork's blast did. Anywhere else it does nothing and draws nothing random.
	public static void blast( int cell, int range ){
		if (Dungeon.level instanceof CatacombLevel) ((CatacombLevel) Dungeon.level).blast( cell, range );
	}
}
