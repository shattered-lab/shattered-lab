/*
 * Shattered Lab, content pack "Antiworld: Barber Catacombs".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * CatacombLevel: floors 21 to 24 of the rat route, the Barber's Catacombs (the fork's CatacombLevel). An empty,
 * dark and silent maze (CatacombLayout) in the catacombs' grey stone: the hero sees two cells, no monster lives or
 * comes back here, and no music plays. Passages off the maze's own path are shut by barricades or by cracked
 * masonry that a blast breaks (Catacombs.blast). One wall in four above a floor is decorated. The traps are the
 * game's burning, chilling, gripping, explosive, poison dart, shocking, weakening and ooze traps; two in three are
 * hidden. Of the items due on a floor only potions of strength and scrolls of upgrade are kept, on the maze's loot
 * spots. A fall lands on this floor again, by the stairs up. The first floor's stairs up lead to the way on of the
 * Smith of Indor's furnace; the first arrival shows the fork's intro, and each first arrival on a floor names it.
 * Changes from the fork: the cracked masonry is the game's invisible decoration tile with the fork's tile drawn
 * over it (CatacombCracks), as this game has no terrain of that kind. Branch floors get no run drops in this game
 * (as on the rat route's other floors), so the loot spots stay empty.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.OozeTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WeakeningTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class CatacombLevel extends Level implements Branches.LocalFall {

	{
		viewDistance = Catacombs.VIEW;
		color1 = Catacombs.COLOR1;
		color2 = Catacombs.COLOR2;
	}

	//the fork's region intro, shown once, on the first arrival on the first floor
	private boolean introShown;
	//the floor's name, shown on the first arrival
	private boolean named;

	//the cracked masonry
	protected boolean[] cracked = new boolean[0];

	//the maze's loot spots, while the floor is built
	private ArrayList<Integer> lootCells = new ArrayList<>();

	@Override
	public String tilesTex(){
		return Catacombs.TILES;
	}

	@Override
	public String waterTex(){
		return Assets.Environment.WATER_SEWERS;
	}

	//the catacombs are silent
	@Override
	public void playLevelMusic(){
		Music.INSTANCE.stop();
	}

	// ===== no monsters =====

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
	protected void createMobs(){
	}

	// ===== the cracked masonry =====

	public boolean cracked( int cell ){
		return cell >= 0 && cell < cracked.length && cracked[cell] && map[cell] == Terrain.CUSTOM_DECO;
	}

	protected void setCracked( int cell ){
		if (cracked.length != length()) cracked = new boolean[length()];
		cracked[cell] = true;
		map[cell] = Terrain.CUSTOM_DECO;
	}

	//it blocks sight, as a wall does
	@Override
	public void buildFlagMaps(){
		super.buildFlagMaps();
		for (int i = 0; i < length() && i < cracked.length; i++) if (cracked( i )) losBlocking[i] = true;
	}

	@Override
	public void updateCellFlags( int cell ){
		super.updateCellFlags( cell );
		if (cracked( cell )) losBlocking[cell] = true;
	}

	//broken, it is a decorated floor
	@Override
	public void destroy( int pos ){
		if (cracked( pos )){
			cracked[pos] = false;
			set( pos, Terrain.EMPTY_DECO, this );
			cleanWalls();
			return;
		}
		super.destroy( pos );
	}

	//Catacombs.blast: a blast's reach goes through cracked masonry (the fork's Bomb.explode), and breaks it
	public void blast( int cell, int range ){
		boolean[] reach = BArray.not( solid, null );
		BArray.or( flamable, reach, reach );
		for (int i = 0; i < length(); i++) if (cracked( i )) reach[i] = true;
		PathFinder.buildDistanceMap( cell, reach, range );
		boolean broke = false;
		for (int i = 0; i < length(); i++){
			if (PathFinder.distance[i] == Integer.MAX_VALUE || !cracked( i )) continue;
			if (Dungeon.level == this && heroFOV[i]) CellEmitter.get( i ).burst( SmokeParticle.FACTORY, 4 );
			destroy( i );
			if (Dungeon.level == this) GameScene.updateMap( i );
			broke = true;
		}
		if (broke && Dungeon.level == this) Dungeon.observe();
	}

	// ===== building =====

	protected void stairs( int entry, int exit ){
		map[entry] = Terrain.ENTRANCE;
		transitions.add( new LevelTransition( this, entry, LevelTransition.Type.REGULAR_ENTRANCE ) );
		if (exit >= 0){
			map[exit] = Terrain.EXIT;
			transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT ) );
		}
	}

	@Override
	protected boolean build(){
		feeling = Feeling.NONE;
		CatacombLayout layout = new CatacombLayout( Random.Long() );
		setSize( CatacombLayout.SIZE, CatacombLayout.SIZE );
		cracked = new boolean[length()];
		int[] terrain = { Terrain.WALL, Terrain.EMPTY, Terrain.BARRICADE, Terrain.CUSTOM_DECO, Terrain.EMPTY_DECO };
		for (int p = 0; p < length(); p++){
			if (layout.tiles[p] == CatacombLayout.STONE) setCracked( p );
			else map[p] = terrain[layout.tiles[p]];
		}
		for (int p = width(); p < length() - width(); p++){
			if (insideMap( p ) && map[p] == Terrain.WALL && (map[p + width()] == Terrain.EMPTY || map[p + width()] == Terrain.EMPTY_DECO) && Random.Int( 4 ) == 0)
				map[p] = Terrain.WALL_DECO;
		}
		for (int p : layout.traps){
			Trap t = trap();
			boolean visible = Random.Int( 3 ) == 0 || !t.canBeHidden;
			map[p] = visible ? Terrain.TRAP : Terrain.SECRET_TRAP;
			setTrap( t, p );
			if (visible) t.reveal();
			else t.hide();
		}
		stairs( layout.entry, layout.exit );
		lootCells = new ArrayList<>( layout.loot );
		customTiles.add( new CatacombCracks( width(), height() ) );
		return true;
	}

	private static Trap trap(){
		switch (Random.Int( 8 )){
			case 0: return new BurningTrap();
			case 1: return new ChillingTrap();
			case 2: return new GrippingTrap();
			case 3: return new ExplosiveTrap();
			case 4: return new PoisonDartTrap();
			case 5: return new ShockingTrap();
			case 6: return new WeakeningTrap();
			default: return new OozeTrap();
		}
	}

	//only the strength potions and upgrade scrolls due here, on the loot spots
	@Override
	protected void createItems(){
		int i = 0;
		for (Item item : new ArrayList<>( itemsToSpawn )){
			if (item instanceof PotionOfStrength || item instanceof ScrollOfUpgrade){
				if (i < lootCells.size()) drop( item, lootCells.get( i++ ) );
			}
		}
		itemsToSpawn.clear();
	}

	@Override
	public int fallCell( boolean fallIntoPit ){
		return entrance();
	}

	@Override
	public Group addVisuals(){
		super.addVisuals();
		if (Dungeon.level == this){
			if (!named){
				named = true;
				GLog.h( Messages.get( CatacombLevel.class, "name" ) );
			}
			if (!introShown && Dungeon.depth == Catacombs.FIRST && !(this instanceof BarberBossLevel)){
				introShown = true;
				final String text = Messages.get( CatacombLevel.class, "intro" );
				Game.runOnRenderThread( () -> GameScene.show( new WndStory( text ) ) );
			}
		}
		return visuals;
	}

	private static final String INTRO = "intro_shown", NAMED = "named", CRACKED = "cracked";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( INTRO, introShown );
		bundle.put( NAMED, named );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < cracked.length; i++) if (cracked[i]) cells.add( i );
		int[] out = new int[cells.size()];
		for (int i = 0; i < out.length; i++) out[i] = cells.get( i );
		bundle.put( CRACKED, out );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		introShown = bundle.getBoolean( INTRO );
		named = bundle.getBoolean( NAMED );
		cracked = new boolean[length()];
		if (bundle.contains( CRACKED )) for (int c : bundle.getIntArray( CRACKED )) if (c >= 0 && c < cracked.length) cracked[c] = true;
		//the flags were built before the cracks were known
		for (int i = 0; i < cracked.length; i++) if (cracked( i )) losBlocking[i] = true;
	}
}
