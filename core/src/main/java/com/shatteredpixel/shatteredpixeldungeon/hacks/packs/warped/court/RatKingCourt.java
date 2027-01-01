/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * RatKingCourt: the hall where the Rat King fights for the amulet, from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 * Five stepped chambers climb to a raised platform with his throne at the north. He rises there when a hero is a
 * couple of steps in, and the way in burns shut; the stairs and, once he falls, his throne lead back to where he was
 * met. The fork makes it depth 39 of the main dungeon, here it is a branch of its own (CourtBranch).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Patch;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class RatKingCourt extends Level {

	private static final int WIDTH = 40;
	private static final int HEIGHT = 40;

	private static final int ROOM_LEFT   = WIDTH / 2 - 4;
	private static final int ROOM_RIGHT  = WIDTH / 2 + 4;
	private static final int ROOM_TOP    = 8;
	private static final int ROOM_BOTTOM = ROOM_TOP + 8;

	private int throne;
	private boolean bossSpawned = false;

	{
		color1 = 0x801500;
		color2 = 0xa68521;

		viewDistance = 8;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play( Assets.Music.SEWERS_BOSS, true );
	}

	public int throne() {
		return throne;
	}

	@Override
	protected boolean build() {

		setSize( WIDTH, HEIGHT );

		//five stepped chambers: the outer ones short, the middle ones towering
		for (int i = 0; i < 5; i++) {
			int top, bottom;
			if (i == 0 || i == 4) {
				top = Random.IntRange( ROOM_TOP-1, ROOM_TOP+3 );
				bottom = Random.IntRange( ROOM_BOTTOM+2, ROOM_BOTTOM+6 );
			} else if (i == 1 || i == 3) {
				top = Random.IntRange( ROOM_TOP-5, ROOM_TOP-1 );
				bottom = Random.IntRange( ROOM_BOTTOM+6, ROOM_BOTTOM+10 );
			} else {
				top = Random.IntRange( ROOM_TOP-6, ROOM_TOP-3 );
				bottom = Random.IntRange( ROOM_BOTTOM+8, ROOM_BOTTOM+12 );
			}
			Painter.fill( this, 4 + i*5, top, 5, bottom - top + 1, Terrain.EMPTY );
			if (i == 2) {
				int entrance = (6 + i*5) + (bottom - 1) * width();
				transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );
			}
		}

		//statue debris standing in the chambers
		boolean[] patch = Patch.generate( width, height, 0.10f, 0, true );
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && patch[i]) map[i] = Terrain.STATUE;
		}

		map[entrance()] = Terrain.ENTRANCE;

		//the platform itself, cleared of debris
		Painter.fill( this, ROOM_LEFT-1, ROOM_TOP-1, 11, 11, Terrain.EMPTY );

		//standing water pooling over the flagstones
		patch = Patch.generate( width, height, 0.20f, 3, true );
		for (int i = 0; i < length(); i++) {
			if ((map[i] == Terrain.EMPTY || map[i] == Terrain.STATUE) && patch[i]) map[i] = Terrain.WATER;
		}

		//cracked flagstones here and there
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int( 4 ) == 0) map[i] = Terrain.EMPTY_DECO;
		}

		//the raised dais
		Painter.fill( this, ROOM_LEFT, ROOM_TOP, 9, 9, Terrain.EMPTY_SP );

		Painter.fill( this, ROOM_LEFT, ROOM_TOP, 9, 2, Terrain.WALL_DECO );
		Painter.fill( this, ROOM_LEFT, ROOM_BOTTOM-1, 2, 2, Terrain.WALL_DECO );
		Painter.fill( this, ROOM_RIGHT-1, ROOM_BOTTOM-1, 2, 2, Terrain.WALL_DECO );

		//his throne pocket, carved into the north of the dais
		Painter.fill( this, ROOM_LEFT+3, ROOM_TOP+2, 3, 4, Terrain.EMPTY );

		throne = width/2 + (ROOM_TOP+1) * width;

		//basic version of building flag maps for the pathfinder test
		for (int i = 0; i < length; i++) {
			passable[i] = (Terrain.flags[map[i]] & Terrain.PASSABLE) != 0;
		}

		//ensures a path to the throne exists
		return PathFinder.getStep( entrance(), throne, passable ) != -1;
	}

	//the king comes when a hero is a couple of steps in, see occupyCell
	@Override
	protected void createMobs() {
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	//nothing to find in here: the court holds the king and nothing else
	@Override
	protected void createItems() {
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (!locked && !bossSpawned && Party.isHero( ch ) && distance( ch.pos, entrance() ) >= 2) seal();
	}

	@Override
	public void seal() {
		if (locked) return;
		super.seal();
		if (Dungeon.branch != 0) Statistics.qualifiedForBossChallengeBadge = false;

		set( entrance(), Terrain.EMPTY_SP );
		bossSpawned = true;

		RatKingBoss boss = new RatKingBoss();
		boss.pos = throne + width*3;
		GameScene.add( boss );

		GameScene.updateMap( entrance() );
		CellEmitter.get( entrance() ).start( FlameParticle.FACTORY, 0.1f, 10 );
		Dungeon.observe();

		Game.runOnRenderThread( this::playLevelMusic );
	}

	@Override
	public void unseal() {
		if (!locked) return;
		super.unseal();

		set( entrance(), Terrain.ENTRANCE );
		GameScene.updateMap( entrance() );

		//the throne opens, a second way out
		set( throne, Terrain.EXIT );
		GameScene.updateMap( throne );
		if (getTransition( throne ) == null) {
			LevelTransition exit = new LevelTransition( this, throne, LevelTransition.Type.REGULAR_ENTRANCE );
			exit.top--;
			exit.left--;
			exit.right++;
			transitions.add( exit );
		}

		CellEmitter.get( throne-1 ).burst( ShadowParticle.UP, 25 );
		CellEmitter.get( throne ).burst( ShadowParticle.UP, 100 );
		CellEmitter.get( throne+1 ).burst( ShadowParticle.UP, 25 );

		Dungeon.observe();

		Game.runOnRenderThread( () -> Music.INSTANCE.end() );
	}

	//every stairway here leads back to the floor the king was met on
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (locked) return false;
		beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = CourtBranch.returnDepth;
		InterlevelScene.returnBranch = CourtBranch.returnBranch;
		InterlevelScene.returnPos = CourtBranch.returnPos;
		Game.switchScene( InterlevelScene.class );
		return true;
	}

	@Override
	public String tileName( int tile ) {
		return tile == Terrain.WATER ? Messages.get( SewerLevel.class, "water_name" ) : super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get( RatKingCourt.class, "water_desc" );
			case Terrain.STATUE:
				return Messages.get( RatKingCourt.class, "statue_desc" );
			default:
				return super.tileDesc( tile );
		}
	}

	private static final String THRONE        = "throne";
	private static final String BOSS_SPAWNED  = "bossSpawned";
	private static final String RETURN_DEPTH  = "returnDepth";
	private static final String RETURN_BRANCH = "returnBranch";
	private static final String RETURN_POS    = "returnPos";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( THRONE, throne );
		bundle.put( BOSS_SPAWNED, bossSpawned );
		bundle.put( RETURN_DEPTH, CourtBranch.returnDepth );
		bundle.put( RETURN_BRANCH, CourtBranch.returnBranch );
		bundle.put( RETURN_POS, CourtBranch.returnPos );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		throne = bundle.getInt( THRONE );
		bossSpawned = bundle.getBoolean( BOSS_SPAWNED );
		CourtBranch.returnDepth = bundle.getInt( RETURN_DEPTH );
		CourtBranch.returnBranch = bundle.getInt( RETURN_BRANCH );
		CourtBranch.returnPos = bundle.getInt( RETURN_POS );
	}

	//boss arenas room 33: the same hall behind the arenas' door, its ways out lead to the Library
	public static class Arena extends RatKingCourt {
		public static final int ROOM = 33;

		@Override
		public boolean activateTransition( Hero hero, LevelTransition transition ) {
			if (locked) return false;
			Branches.toLibrary( Branches.byId( BossArenas.ID ) );
			return true;
		}
	}
}
