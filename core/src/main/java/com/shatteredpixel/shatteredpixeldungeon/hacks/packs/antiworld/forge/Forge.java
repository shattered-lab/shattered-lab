/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Forge: the rules shared by the floors of the Forge of Wishes (the static parts of the fork's ForgeContent,
 * ForgeLevel, ForgeSfx, ForgeEffect and GameScene.focusForge): where they are on the rat route, their look, music
 * and sounds, their monsters (one in four each of the smith, the machine, the elemental of Indor and the melting
 * elemental), the short pictures of the Smith of Indor's attacks, and the camera holding on the furnace when he
 * changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatCityBranch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.MutatedCreatures;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public final class Forge {

	private Forge(){}

	//depths 16 to 20 of the rat route (branch 17), below the Gnome Wizard's hall
	public static final int FIRST = 16, BOSS = 20;

	public static final int COLOR1 = 0x795329, COLOR2 = 0xe9bf69;

	public static final String SPRITES = "sprites/packs/antiworld_forge/";
	public static final String ENV = "environment/packs/antiworld_forge/";
	public static final String TILES = ENV + "tiles_wish_forge.png";
	public static final String GLOW = ENV + "apd_forge_heat_glow.png";
	public static final String SOUNDS = "sounds/packs/antiworld_forge/";

	//the tiles of the forge's own terrain on the floors' tile sheet (the fork's DungeonTerrainTilemap)
	public static final int TILE_MAGMA = 259, TILE_METAL = 260, METAL_FRAMES = 4;
	public static final float METAL_FRAME_TIME = 0.24f;

	public static void playMusic( boolean boss ){
		Music.INSTANCE.play( boss ? Assets.Music.CITY_BOSS : Assets.Music.CITY_1, true );
	}

	public static Mob newMob(){
		switch (Random.Int( 4 )){
			case 0: return new ForgeMobs.Smith();
			case 1: return new ForgeMobs.Machine();
			case 2: return new ForgeMobs.IndorElemental();
			default: return new ForgeMobs.Melting();
		}
	}

	//the level's createMob: a forge monster, which the game's champions and the mutated creatures rule may change
	public static Mob createMob(){
		Mob m = newMob();
		ChampionEnemy.rollForChampion( m );
		MutatedCreatures.roll( m );
		return m;
	}

	//the Smith of Indor's floor leads on: a chapter of the route starts right below it and its pack is on
	public static boolean continues(){
		RatCityBranch.Chapter c = RatCityBranch.chapterAt( BOSS + 1 );
		return c != null && c.open();
	}

	// ===== sounds (the fork's ForgeSfx) =====

	public static final String WINDUP = "apd_forge_windup", HEAT = "apd_forge_heat", MELT = "apd_forge_melt",
			EMERGE = "apd_forge_emerge", COLLAPSE = "apd_forge_collapse", HAMMER = "apd_forge_hammer", SHOCK = "apd_forge_shock",
			FROST = "apd_forge_frost", GAS = "apd_forge_gas", RAIN = "apd_forge_rain", FIRE = "apd_forge_fire";

	public static final String[] ALL_SOUNDS = { WINDUP, HEAT, MELT, EMERGE, COLLAPSE, HAMMER, SHOCK, FROST, GAS, RAIN, FIRE };

	public static String sound( String name ){
		return SOUNDS + name + ".mp3";
	}

	//queues the forge's sounds for loading (on the render thread, with the floor's visuals)
	public static void loadSounds(){
		String[] all = new String[ALL_SOUNDS.length];
		for (int i = 0; i < all.length; i++) all[i] = sound( ALL_SOUNDS[i] );
		Sample.INSTANCE.load( all );
	}

	public static void play( String name, float volume ){
		String a = sound( name );
		if (!Sample.INSTANCE.isLoaded( a )) Sample.INSTANCE.load( a );
		Sample.INSTANCE.play( a, volume );
	}

	public static void windup(){ play( WINDUP, .48f ); }
	public static void heat(){ play( HEAT, .38f ); }
	public static void melt(){ play( MELT, .65f ); }
	public static void emerge(){ play( EMERGE, .68f ); }
	public static void collapse(){ play( COLLAPSE, .68f ); }

	//one sound for a whole attack, not one for each of its cells
	public static void strike( int type ){
		String s;
		switch (type){
			case IndorAttacks.HAMMER: s = HAMMER; break;
			case IndorAttacks.SHOCK:
			case IndorAttacks.LASER: s = SHOCK; break;
			case IndorAttacks.FROST: s = FROST; break;
			case IndorAttacks.GAS: s = GAS; break;
			case IndorAttacks.RAIN: s = RAIN; break;
			default: s = FIRE;
		}
		play( s, .64f );
	}

	// ===== the attacks' pictures (the fork's ForgeEffect) =====

	//a 16x16 picture on a cell that fades in 0.65 seconds; a pillar is stretched 3 by 14 above the cell for 1.8
	public static class Effect extends Image {

		private float remaining;
		private final float total;

		public Effect( String asset, int cell, boolean pillar ){
			this( asset, cell, pillar, .65f );
		}

		public Effect( String asset, int cell, boolean pillar, float duration ){
			super( SPRITES + asset + ".png" );
			frame( 0, 0, 16, 16 );
			PointF p = DungeonTilemap.tileCenterToWorld( cell );
			x = p.x - 8;
			y = p.y - 8;
			remaining = duration;
			if (pillar){
				scale.set( 3, 14 );
				x = p.x - 24;
				y = p.y - 216;
				remaining = 1.8f;
			}
			total = pillar ? 1.8f : .65f;
		}

		@Override
		public void update(){
			super.update();
			remaining -= Game.elapsed;
			if (remaining <= 0) killAndErase();
			else alpha( Math.min( 1, remaining / total ) );
		}
	}

	// ===== the camera on the furnace (the fork's GameScene.focusForge) =====

	//the camera holds on the cell for 1.5 seconds, then follows the hero again; only on the Smith's floor
	public static void focus( final int cell ){
		Game.runOnRenderThread( () -> {
			if (Game.scene() instanceof GameScene && Dungeon.level instanceof ForgeBossLevel && Camera.main != null){
				Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( cell ) );
				Game.scene().add( new Focus( cell ) );
			}
		} );
	}

	private static class Focus extends Gizmo {

		private final int cell;
		private float time = 1.5f;

		Focus( int cell ){
			this.cell = cell;
		}

		@Override
		public void update(){
			super.update();
			time -= Game.elapsed;
			if (time > 0){
				Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( cell ) );
			} else {
				if (Dungeon.hero() != null && Dungeon.hero().sprite != null) Camera.main.panFollow( Dungeon.hero().sprite, 3f );
				killAndErase();
			}
		}
	}
}
