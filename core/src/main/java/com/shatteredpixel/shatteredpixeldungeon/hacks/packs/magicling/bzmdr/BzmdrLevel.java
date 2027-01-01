/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * BzmdrLevel: the sealed apse under the tumulus (the fork's AbyssBzmdrBossLevel), one picture over an empty hall.
 * Three steps away from the stairs the hall closes and BZMDR appears in the middle of it.
 * Changes from the fork: a practice room, both stairs lead back to the Library once he is beaten (the fork opened a
 * portal into its tomb story); the flicker of the purple fire is made of a few particles, not of a program for
 * every cell; the music of the game's own demon halls plays (the fork's tracks have no licence).
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class BzmdrLevel extends Level {

	private static final int WIDTH = 25, HEIGHT = 29;
	public static final int ENTRANCE = 587, EXIT = 462, THRONE = 312, NEAR = 3;

	//the first and the last floor cell of each row of the picture, 0 where there is none
	private static final int[][] FLOOR = {
			{9, 15}, {6, 18}, {5, 19}, {5, 19}, {5, 19}, {5, 19}, {5, 19}, {5, 19}, {5, 19}, {5, 19}, {5, 19}, {5, 19}, {5, 19}, {5, 19}, {6, 18}, {7, 17}
	};
	private static final int FIRST_ROW = 8;
	//cells outside of the building, from the left and from the right edge
	private static final int[][] OUTSIDE = {
			{4, 4}, {4, 4}, {3, 3}, {3, 3}, {2, 2}, {2, 2}, {1, 1}, {1, 1}, {0, 1}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0},
			{1, 1}, {1, 1}, {1, 1}, {1, 1}, {1, 1}, {1, 1}, {2, 2}, {3, 3}, {4, 4}, {4, 4}, {7, 7}, {7, 7}
	};

	private boolean started, beaten;

	{
		color1 = 0x801500;
		color2 = 0xa68521;
		//the whole hall can be seen
		viewDistance = 20;
	}

	public boolean started(){ return started; }
	public boolean beaten(){ return beaten; }

	@Override
	protected boolean build(){
		feeling = Feeling.NONE;
		setSize( WIDTH, HEIGHT );
		Painter.fill( this, 0, 0, WIDTH, HEIGHT, Terrain.CUSTOM_DECO );
		for (int y = 0; y < HEIGHT; y++){
			for (int x = 0; x < OUTSIDE[y][0]; x++) map[x + y * WIDTH] = Terrain.CHASM;
			for (int x = 0; x < OUTSIDE[y][1]; x++) map[WIDTH - 1 - x + y * WIDTH] = Terrain.CHASM;
		}
		for (int i = 0; i < FLOOR.length; i++){
			for (int x = FLOOR[i][0]; x <= FLOOR[i][1]; x++) map[x + (FIRST_ROW + i) * WIDTH] = Terrain.EMPTY_SP;
		}
		map[EXIT] = Terrain.EXIT;
		map[ENTRANCE] = Terrain.ENTRANCE;
		transitions.add( new LevelTransition( this, ENTRANCE, LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, EXIT, LevelTransition.Type.REGULAR_EXIT ) );
		Hall hall = new Hall();
		hall.pos( 0, 0 );
		customTiles.add( hall );
		return true;
	}

	@Override public String tilesTex(){ return Assets.Environment.TILES_HALLS; }
	@Override public String waterTex(){ return Assets.Environment.WATER_HALLS; }
	@Override protected void createMobs(){}
	@Override
	protected void createItems(){
		//the talisman of life and death turns the death damage of this fight around
		drop( new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb.LifeDeathTalisman(), ENTRANCE - 1 );
	}
	@Override public Actor addRespawner(){ return null; }
	@Override public int mobLimit(){ return 0; }

	@Override
	public int randomRespawnCell( Char ch ){
		for (int i = 0; i < 100; i++){
			int c = ENTRANCE + Random.element( new Integer[]{ -1, 1, -WIDTH, -WIDTH - 1, -WIDTH + 1, -2 * WIDTH } );
			if (passable[c] && Actor.findChar( c ) == null) return c;
		}
		return super.randomRespawnCell( ch );
	}

	@Override
	public void playLevelMusic(){
		Music.INSTANCE.play( locked && !beaten ? Assets.Music.HALLS_BOSS_FINALE : Assets.Music.HALLS_1, true );
	}

	@Override
	public void occupyCell( Char ch ){
		super.occupyCell( ch );
		if (!started && !beaten && Party.isHero( ch ) && distance( ch.pos, ENTRANCE ) >= NEAR) start();
	}

	private void start(){
		started = true;
		seal();
		BZMDR boss = new BZMDR();
		boss.pos = THRONE;
		if (Actor.findChar( THRONE ) != null) for (int i : PathFinder.NEIGHBOURS8) if (Actor.findChar( THRONE + i ) == null) boss.pos = THRONE + i;
		boss.comes();
		GameScene.add( boss );
		occupyCell( boss );
	}

	@Override
	public void seal(){
		if (locked) return;
		super.seal();
		Statistics.qualifiedForBossChallengeBadge = false;
		stairs( false );
		Game.runOnRenderThread( this::playLevelMusic );
	}

	@Override
	public void unseal(){
		if (!locked) return;
		super.unseal();
		stairs( true );
		Game.runOnRenderThread( this::playLevelMusic );
	}

	//BZMDR.die
	void finished(){
		beaten = true;
		unseal();
	}

	private void stairs( boolean open ){
		set( ENTRANCE, open ? Terrain.ENTRANCE : Terrain.EMPTY_SP, this );
		set( EXIT, open ? Terrain.EXIT : Terrain.EMPTY_SP, this );
		if (Dungeon.level != this) return;
		GameScene.updateMap( ENTRANCE );
		GameScene.updateMap( EXIT );
		Dungeon.observe();
	}

	public BZMDR boss(){
		for (Mob m : mobs) if (m instanceof BZMDR) return (BZMDR) m;
		return null;
	}

	@Override
	public String tileName( int tile ){
		return tile == Terrain.CUSTOM_DECO ? Messages.get( this, "fire_name" ) : tile == Terrain.EMPTY_SP ? Messages.get( this, "floor_name" ) : super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ){
		return tile == Terrain.CUSTOM_DECO ? Messages.get( this, "fire_desc" ) : super.tileDesc( tile );
	}

	@Override
	public Group addVisuals(){
		super.addVisuals();
		//purple fire along the walls
		for (int row = 9; row < 23; row += 2){
			flame( OUTSIDE[row][0] + 1, row );
			flame( WIDTH - 2 - OUTSIDE[row][1], row );
		}
		for (int x = 6; x < 19; x += 3) flame( x, 6 );
		return visuals;
	}

	private void flame( int x, int y ){
		Emitter e = new Emitter();
		e.pos( x * DungeonTilemap.SIZE, y * DungeonTilemap.SIZE, 2 * DungeonTilemap.SIZE, DungeonTilemap.SIZE );
		e.pour( SPARKS, .6f );
		visuals.add( e );
	}

	private static final Emitter.Factory SPARKS = new Emitter.Factory(){
		@Override
		public void emit( Emitter emitter, int index, float x, float y ){
			((Spark) emitter.recycle( Spark.class )).reset( x, y );
		}
		@Override
		public boolean lightMode(){ return true; }
	};

	public static class Spark extends PixelParticle.Shrinking {
		public Spark(){
			lifespan = 1.2f;
			acc.set( 0, -12 );
		}
		void reset( float x, float y ){
			revive();
			this.x = x;
			this.y = y;
			left = lifespan;
			size = Random.Float( 2, 4 );
			color( Random.Int( 2 ) == 0 ? 0xE02EF0 : 0x8A2BD8 );
			speed.set( Random.Float( -3, 3 ), Random.Float( -14, -6 ) );
		}
	}

	private static final String STARTED = "bzmdr_started", BEATEN = "bzmdr_beaten";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( STARTED, started );
		bundle.put( BEATEN, beaten );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		started = bundle.getBoolean( STARTED );
		beaten = bundle.getBoolean( BEATEN );
	}

	/** The picture of the hall. */
	public static class Hall extends CustomTilemap {
		{
			texture = "sprites/packs/magicling_bzmdr/palace.png";
			tileW = WIDTH;
			tileH = HEIGHT;
		}

		@Override
		public Tilemap create(){
			Tilemap v = super.create();
			v.map( mapSimpleImage( 0, 0, WIDTH * SIZE ), tileW );
			return v;
		}

		@Override
		public Image image( int x, int y ){ return null; }

		@Override
		public String name( int x, int y ){ return null; }

		@Override
		public String desc( int x, int y ){ return null; }
	}
}
