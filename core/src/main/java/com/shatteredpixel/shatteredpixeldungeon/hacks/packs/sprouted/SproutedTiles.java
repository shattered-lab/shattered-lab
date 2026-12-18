/*
 * Shattered Lab, shared code of the Sprouted packs.
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * The fork's own tilesets, converted to the 4.0.2 DungeonTileSheet layout: each is the 4.0.2 sheet of the
 * nearest region (forest: sewers, beach: caves, vault: city, skeleton: prison) with the fork's floor, wall
 * face, door, water edge and flat cells put in; wall tops and raised parts are the region's. In the forest
 * sheet the statue is a bush: the fork's SHRUB terrain is Terrain.STATUE in Lab. The battle sheet is the 4.0.2
 * prison sheet with the fork's dead shrub (tiles1.png cell 47) as the statue, for the Battle level's shrubs;
 * the vault statue is the fork's gold one, flat and raised. Levels return these from tilesTex(); the water
 * texture stays the region's.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted;

public class SproutedTiles {

	public static final String DIR = "sprites/packs/sprouted_keys/";

	public static final String FOREST   = DIR + "tiles_forest.png";
	public static final String BEACH    = DIR + "tiles_beach.png";
	public static final String VAULT    = DIR + "tiles_vault.png";
	public static final String SKELETON = DIR + "tiles_skeleton.png";
	//the prison sheet with the fork's dead shrub as the statue (the Battle level's shrubs)
	public static final String BATTLE   = DIR + "tiles_battle.png";

	public static final String[] ALL = { FOREST, BEACH, VAULT, SKELETON, BATTLE };
}
