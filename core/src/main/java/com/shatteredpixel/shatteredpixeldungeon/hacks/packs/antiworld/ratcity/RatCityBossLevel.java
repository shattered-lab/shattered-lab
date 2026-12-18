/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RatCityBossLevel: floor 10 of Rat City, the Multirat's arena. A 25x25 chasm with a wooden square in the
 * middle (four stone pillars) and four wooden islands joined to it by bridges: the stairs up on the south
 * island, the way out on the east one and the door further down the rat route on the north one. The Multirat
 * waits in the middle; the ways on open once it is dead. Falling into the chasm puts the hero back at the
 * stairs up (there is no floor below), and an item that falls in lands there too.
 * Changes from the fork: the way out on the east led to caves floor 11 and leads to the Antiworld door here;
 * the north door leads to floor 11 of Rat City's route (the Gnome Mines) once a later part of the pack adds it,
 * and shows the fork's "not yet open" message until then.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

public class RatCityBossLevel extends Level implements Branches.LocalFall {

	{
		color1 = RatCity.COLOR1;
		color2 = RatCity.COLOR2;
	}

	// ===== the fork's RatCityLayout.arena() =====

	public static final int SIZE = 25;
	public static final int ENTRY = 12 + 22 * SIZE, EXIT = 22 + 12 * SIZE, FUTURE = 12 + 3 * SIZE, BOSS = 12 + 11 * SIZE;

	private static final int WALL = 0, CHASM = 1, WOOD = 2, STONE = 3;

	public static int[] layout(){
		int[] t = new int[SIZE * SIZE];
		rect( t, 1, 1, SIZE - 2, SIZE - 2, CHASM );
		rect( t, 7, 7, 17, 17, WOOD );
		rect( t, 9, 1, 15, 5, WOOD );
		rect( t, 1, 9, 5, 15, WOOD );
		rect( t, 19, 9, 23, 15, WOOD );
		rect( t, 9, 19, 15, 23, WOOD );
		rect( t, 12, 5, 12, 7, WOOD );
		rect( t, 5, 12, 7, 12, WOOD );
		rect( t, 17, 12, 19, 12, WOOD );
		rect( t, 12, 17, 12, 19, WOOD );
		for (int x : new int[]{ 8, 16 }){
			for (int y : new int[]{ 8, 16 }){
				t[x + y * SIZE] = WALL;
				t[x + 1 + y * SIZE] = STONE;
			}
		}
		return t;
	}

	private static void rect( int[] t, int x1, int y1, int x2, int y2, int type ){
		for (int y = y1; y <= y2; y++) for (int x = x1; x <= x2; x++) t[x + y * SIZE] = type;
	}

	// ===== state =====

	//the Multirat is dead: the ways on are open (and it never comes back on this floor)
	private boolean beaten;

	public boolean beaten(){
		return beaten;
	}

	//Multirat.die
	public void bossDefeated(){
		beaten = true;
		unseal();
	}

	@Override
	public String tilesTex(){
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex(){
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	public void playLevelMusic(){
		RatCity.playMusic( locked );
	}

	@Override
	public void seal(){
		if (locked) return;
		super.seal();
		Game.runOnRenderThread( this::playLevelMusic );
	}

	@Override
	public void unseal(){
		if (!locked) return;
		super.unseal();
		Game.runOnRenderThread( this::playLevelMusic );
	}

	@Override
	protected boolean build(){
		feeling = Feeling.NONE;
		setSize( SIZE, SIZE );
		int[] t = layout();
		int[] terrain = { Terrain.WALL, Terrain.CHASM, Terrain.EMPTY_SP, Terrain.EMPTY };
		for (int p = 0; p < length(); p++) map[p] = terrain[t[p]];

		map[ENTRY] = Terrain.ENTRANCE;
		map[EXIT] = Terrain.EXIT;
		map[FUTURE] = Terrain.EXIT;
		transitions.add( new LevelTransition( this, ENTRY, LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, EXIT, LevelTransition.Type.REGULAR_EXIT ) );
		//the way further down the rat route; a later part's first floor comes back up to it (BRANCH_EXIT)
		transitions.add( new LevelTransition( this, FUTURE, LevelTransition.Type.BRANCH_EXIT,
				RatCityBranch.ARENA + 1, RatCityBranch.ID, LevelTransition.Type.REGULAR_ENTRANCE ) );
		return true;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ){
		if (transition.type == LevelTransition.Type.BRANCH_EXIT){
			if (locked || !beaten) return false;
			if (!RatCityBranch.continues()){
				GLog.i( Messages.get( RatCityBossLevel.class, "future" ) );
				return false;
			}
			return super.activateTransition( hero, transition );
		}
		if (transition.type == LevelTransition.Type.REGULAR_EXIT){
			if (locked || !beaten) return false;
			Branches.toLibrary( Branches.byId( AntiworldDoor.ID ) );
			return true;
		}
		return super.activateTransition( hero, transition );
	}

	@Override
	protected void createMobs(){
		//a reset of the floor (a resurrection) never brings back a beaten boss and a second Rat Dream
		if (beaten) return;
		Multirat m = new Multirat();
		m.pos = BOSS;
		mobs.add( m );
	}

	@Override
	protected void createItems(){
		itemsToSpawn.clear();
	}

	@Override
	public Mob createMob(){
		return null;
	}

	@Override
	public int mobLimit(){
		return 0;
	}

	@Override
	public boolean spawnMob( int disLimit ){
		return false;
	}

	@Override
	public Actor addRespawner(){
		return null;
	}

	@Override
	public int fallCell( boolean fallIntoPit ){
		return entrance();
	}

	//an item that falls into the chasm lands by the stairs up, as the hero does
	@Override
	public Heap drop( Item item, int cell ){
		if (Dungeon.level == this && cell >= 0 && cell < length() && pit[cell]) cell = entrance();
		return super.drop( item, cell );
	}

	private static final String BEATEN = "multirat_beaten";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( BEATEN, beaten );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		beaten = bundle.getBoolean( BEATEN );
	}
}
