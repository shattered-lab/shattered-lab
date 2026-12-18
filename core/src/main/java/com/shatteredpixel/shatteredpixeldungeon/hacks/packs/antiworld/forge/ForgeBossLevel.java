/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * ForgeBossLevel: floor 20 of the rat route, the furnace of the Smith of Indor (the fork's ForgeBossLevel). A 55x55
 * hall in gold tiles round a furnace pit (a disk of radius 15) with an island of radius 4 in the middle, where the
 * Smith stands, and bridges three cells wide to it from the north, south, east and west and from the south-east;
 * the stairs up in the south, the way on in the north. The floor seals when the fight starts. When the Smith first
 * falls to half health the furnace heats: its pit fills with molten metal ring by ring from the middle, a ring a
 * turn. When he first dies the metal floods the island and the bridges too, a ring every second turn from the
 * middle, each ring marked two turns ahead; a creature that doesn't fly dies at once in the metal (the hero too,
 * unless something saves him: then he is put on the stairs up). A ring that the hero could not leave in time waits.
 * The flood done, the Smith rises from the metal with wings. The floor opens when the Smith is gone, and a core of
 * Indor is left in the furnace. The metal is a pit to walk on, drawn over by ForgeSurface, with the heat glow.
 * The way on leads to depth 21 once a later part of the route adds it, and shows the fork's "not yet open" message
 * until then.
 * Changes from the fork: the blue magic of the broken core that led to its Paradise Garden is not here (that part
 * of the fork is not in this game).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class ForgeBossLevel extends ForgeLevel {

	//the Smith is gone: the floor is open (and he never comes back on it)
	private boolean beaten;

	//the furnace's molten metal
	private boolean[] metal = new boolean[0];

	public boolean beaten(){
		return beaten;
	}

	public int center(){
		return width() / 2 + height() / 2 * width();
	}

	public int radius(){
		return ForgeRules.radius( width() );
	}

	public boolean inFurnace( int p ){
		return ForgeRules.hole( p % width(), p / width(), width() );
	}

	public int ring( int p ){
		return ForgeRules.ring( p % width(), p / width(), width() );
	}

	@Override
	public boolean metal( int cell ){
		return cell >= 0 && cell < metal.length && metal[cell];
	}

	private void setMetal( int p ){
		if (metal.length != length()) metal = new boolean[length()];
		metal[p] = true;
		if (map[p] != Terrain.CHASM) set( p, Terrain.CHASM, this );
	}

	@Override
	public void playLevelMusic(){
		Forge.playMusic( locked );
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
		setSize( ForgeRules.BOSS_W, ForgeRules.BOSS_W );
		magma = new boolean[length()];
		metal = new boolean[length()];
		Painter.fill( this, 2, 2, width() - 4, height() - 4, Terrain.EMPTY );
		for (int p = 0; p < length(); p++){
			int x = p % width(), y = p / width();
			if (ForgeRules.hole( x, y, width() ) && !ForgeRules.island( x, y, width() ) && !ForgeRules.bridge( x, y, width() )) map[p] = Terrain.CHASM;
		}
		decorateForge();
		stairs( width() / 2 + (height() - 6) * width(), width() / 2 + 5 * width() );
		customTiles.add( new ForgeSurface( width(), height() ) );
		customTiles.add( new ForgeSurface.Glow( width(), height() ) );
		return true;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ){
		if (transition.type == LevelTransition.Type.REGULAR_EXIT){
			if (locked || !beaten) return false;
			if (!Forge.continues()){
				GLog.i( Messages.get( ForgeBossLevel.class, "future" ) );
				return false;
			}
		}
		return super.activateTransition( hero, transition );
	}

	@Override
	protected void createMobs(){
		if (beaten){
			for (Mob m : mobs) if (m instanceof ForgeMobs.Core) return;
			ForgeMobs.Core c = new ForgeMobs.Core();
			c.pos = center();
			mobs.add( c );
			return;
		}
		for (Mob m : mobs) if (m instanceof IndorBoss) return;
		IndorBoss b = new IndorBoss();
		b.pos = center();
		mobs.add( b );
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

	// ===== the furnace =====

	//the pit of the furnace fills with metal up to ring r (while the Smith is hot, a ring a turn)
	public void heatBand( int r ){
		boolean changed = false;
		for (int p = 0; p < length(); p++){
			if (map[p] == Terrain.CHASM && !metal( p ) && inFurnace( p ) && ring( p ) <= r){
				setMetal( p );
				changed = true;
			}
		}
		if (changed){
			Forge.heat();
			GameScene.updateMap();
			Dungeon.observe();
		}
	}

	public void heat(){
		heatBand( radius() );
	}

	//the cells of the furnace up to ring r
	public int[] furnace( int r ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int p = 0; p < length(); p++) if (inFurnace( p ) && ring( p ) <= r) cells.add( p );
		int[] out = new int[cells.size()];
		for (int i = 0; i < out.length; i++) out[i] = cells.get( i );
		return out;
	}

	//whether ring `band` can flood now: the hero flies, is out of it, or can still step out of it in two turns
	public boolean canFlood( int band ){
		int h = Dungeon.hero.pos;
		if (Dungeon.hero.flying || !inFurnace( h ) || ring( h ) > band) return true;
		return IndorAttacks.canDodge( furnace( band ), 2 );
	}

	//marks the cells of the furnace up to ring r that are not metal yet, two turns ahead
	public void warnFlood( int r ){
		for (int p = 0; p < length(); p++){
			if (inFurnace( p ) && ring( p ) <= r && !metal( p )) GameScene.targetedCell( p, 2f );
		}
	}

	//the metal floods the furnace up to ring r; true once the whole furnace is metal
	public boolean flood( int r ){
		boolean changed = false;
		for (int p = 0; p < length(); p++){
			if (inFurnace( p ) && ring( p ) <= r && !metal( p )){
				setMetal( p );
				changed = true;
				Char c = Actor.findChar( p );
				if (c != null && !c.flying && !(c instanceof IndorBoss)) metalDeath( c );
			}
		}
		if (changed){
			Forge.heat();
			GameScene.updateMap();
			Dungeon.observe();
		}
		return r >= radius();
	}

	public void metalDeath( Char c ){
		if (c == Dungeon.hero){
			Hero h = (Hero) c;
			h.HP = 0;
			h.die( new IndorMetalDeath() );
			//saved (an ankh): on the stairs up
			if (h.isAlive()){
				h.pos = entrance();
				if (h.sprite != null) h.sprite.place( h.pos );
				Dungeon.observe();
			}
		} else if (c instanceof Mob){
			c.die( IndorMetalDeath.class );
		}
	}

	//a creature that doesn't fly dies in the metal
	@Override
	public void occupyCell( Char c ){
		if (!c.flying && metal( c.pos )){
			metalDeath( c );
			return;
		}
		super.occupyCell( c );
	}

	//Chasm.heroFall (an //SHD line): the hero steps or falls into the metal and dies there, not falls
	public static boolean heroFall( int pos ){
		if (!(Dungeon.level instanceof ForgeBossLevel) || Dungeon.hero == null) return false;
		ForgeBossLevel l = (ForgeBossLevel) Dungeon.level;
		if (!l.metal( pos )) return false;
		Chasm.jumpConfirmed = false;
		l.metalDeath( Dungeon.hero );
		return true;
	}

	public static class IndorMetalDeath implements Hero.Doom {
		@Override
		public void onDeath(){
			Dungeon.fail( this );
			GLog.n( Messages.get( ForgeBossLevel.class, "metal_death" ) );
		}
	}

	//the Smith is gone (his rain of fire is over): a core of Indor is left in the furnace and the floor opens
	public void complete(){
		beaten = true;
		ForgeMobs.Core c = new ForgeMobs.Core();
		c.pos = center();
		GameScene.add( c );
		unseal();
		GameScene.bossSlain();
	}

	private static final String BEATEN = "indor_beaten", METAL = "indor_metal";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( BEATEN, beaten );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < metal.length; i++) if (metal[i]) cells.add( i );
		int[] out = new int[cells.size()];
		for (int i = 0; i < out.length; i++) out[i] = cells.get( i );
		bundle.put( METAL, out );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		beaten = bundle.getBoolean( BEATEN );
		metal = new boolean[length()];
		if (bundle.contains( METAL )) for (int c : bundle.getIntArray( METAL )) if (c >= 0 && c < metal.length) metal[c] = true;
	}
}
