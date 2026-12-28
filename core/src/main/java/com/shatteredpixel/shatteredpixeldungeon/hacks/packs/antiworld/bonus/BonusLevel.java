/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BonusLevel: a one-floor optional challenge (the Settling Tanks or the Pulsating Place). A fixed 45x37 layout
 * (BonusLayout), its own monsters (18 or 24, none respawn), a reward chest (scroll of upgrade, or potions of
 * experience and divine inspiration) and 10 chests of random loot, and a hazard that works every turn
 * (the sludge clock or the pulse).
 * In the fork the floor hangs between two floors of the main dungeon, past a boss. Here it is entered from the
 * Antiworld door of the Library, and both of its stairs lead back to that door.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class BonusLevel extends Level {

	protected abstract boolean flesh();

	protected abstract String id();

	//the fork's intro of the region (RegionIntroAPI), shown once, on the first arrival
	private boolean introShown;

	@Override
	public String tilesTex(){
		return SettlingSurface.DIR + "tiles_" + id() + ".png";
	}

	@Override
	public String waterTex(){
		return flesh() ? Assets.Environment.WATER_HALLS : Assets.Environment.WATER_SEWERS;
	}

	@Override
	public void playLevelMusic(){
		Music.INSTANCE.play( "music/packs/antiworld_bonus/apd_" + id() + ".ogg", true );
	}

	@Override
	protected boolean build(){
		feeling = Feeling.NONE;
		setSize( BonusLayout.WIDTH, BonusLayout.HEIGHT );
		int[] layout = BonusLayout.layout( flesh(), Random.Long() );
		ArrayList<Integer> sludge = new ArrayList<>(), bridges = new ArrayList<>();
		for (int cell = 0; cell < layout.length; cell++){
			int tile = layout[cell];
			map[cell] = tile == BonusLayout.WALL ? Terrain.WALL : tile == BonusLayout.SLUDGE ? Terrain.CUSTOM_DECO_EMPTY : Terrain.EMPTY;
			if (tile == BonusLayout.SLUDGE) sludge.add( cell );
			else if (tile == BonusLayout.BRIDGE) bridges.add( cell );
		}
		if (!sludge.isEmpty()) customTiles.add( new SettlingSurface( false, width, height, ints( sludge ) ) );
		if (!bridges.isEmpty()) customTiles.add( new SettlingSurface( true, width, height, ints( bridges ) ) );

		map[BonusLayout.ENTRY] = Terrain.ENTRANCE;
		map[BonusLayout.EXIT] = Terrain.EXIT;
		transitions.add( new LevelTransition( this, BonusLayout.ENTRY, LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, BonusLayout.EXIT, LevelTransition.Type.REGULAR_EXIT ) );
		return true;
	}

	private static int[] ints( ArrayList<Integer> list ){
		int[] out = new int[list.size()];
		for (int i = 0; i < out.length; i++) out[i] = list.get( i );
		return out;
	}

	//a random empty floor cell with nothing on it, more than 4 cells from the entrance, or -1
	private int free(){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int p = 0; p < length(); p++){
			if (map[p] == Terrain.EMPTY && findMob( p ) == null && heaps.get( p ) == null && distance( p, entrance() ) > 4) cells.add( p );
		}
		return cells.isEmpty() ? -1 : Random.element( cells );
	}

	@Override
	public Mob createMob(){
		if (!flesh()){
			return Random.oneOf( new BonusMobs.DrownedRat(), BonusRules.hard() ? new BonusMobs.SlimySnail() : new BonusMobs.Snail(),
					new BonusMobs.GnollSkeleton(), new BonusMobs.SewageSlime() );
		}
		return Random.oneOf( new BonusMobs.Leukocyte(), new BonusMobs.Phagocyte(), new BonusMobs.RedCell(),
				new BonusMobs.ATP(), new BonusMobs.Virus() );
	}

	@Override
	protected void createMobs(){
		int n = flesh() ? BonusRules.FLESH_MOBS : BonusRules.TANK_MOBS;
		for (int i = 0; i < n; i++){
			int c = free();
			if (c < 0) break;
			Mob m = createMob();
			m.pos = c;
			mobs.add( m );
		}
	}

	private void treasure( Item item ){
		int c = free();
		if (c >= 0){
			Heap h = drop( item, c );
			h.type = Heap.Type.CHEST;
		}
	}

	@Override
	protected void createItems(){
		itemsToSpawn.clear();
		if (flesh()){
			treasure( new PotionOfExperience() );
			treasure( new PotionOfDivineInspiration() );
			Blob.seed( entrance(), 1, BonusBlobs.Pulse.class, this );
		} else {
			treasure( new ScrollOfUpgrade() );
			Blob.seed( entrance(), 1, BonusBlobs.SludgeClock.class, this );
		}
		for (int i = 0; i < BonusRules.EXTRA_CHESTS; i++) treasure( Generator.randomUsingDefaults() );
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

	@Override
	public void occupyCell( Char ch ){
		super.occupyCell( ch );
		if (!flesh() && ch.isAlive() && !ch.flying && map[ch.pos] == Terrain.CUSTOM_DECO_EMPTY && Party.isHero(ch)){
			Buff.affect( ch, BonusBuffs.CausticSlime.class ).refresh();
		}
	}

	//both stairs lead back to the Antiworld door of the Library
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ){
		if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE || transition.type == LevelTransition.Type.REGULAR_EXIT){
			if (locked) return false;
			Branches.toLibrary( Branches.byId( AntiworldDoor.ID ) );
			return true;
		}
		return super.activateTransition( hero, transition );
	}

	@Override
	public Group addVisuals(){
		super.addVisuals();
		if (!introShown){
			introShown = true;
			final String text = Messages.get( this, "intro" );
			Game.runOnRenderThread( () -> GameScene.show( new WndStory( text ) ) );
		}
		return visuals;
	}

	private static final String INTRO = "intro_shown";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( INTRO, introShown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		introShown = bundle.getBoolean( INTRO );
	}
}
