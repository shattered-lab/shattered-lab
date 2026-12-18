/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/ThiefBossLevel.java, and Level.floordropper for its floor): the Thief King's lair, boss arenas
 * room 18. The fork's vault tiles; the hall's pillars are holes in the floor. Every 10 turns, from the
 * hero's arrival on, one random empty floor cell with nobody on it falls in, and whoever falls lands in
 * room 19 (ThiefCatchLevel), where a shadow bandit waits. The king comes with two shadow bandits.
 * Port notes: a cell with items on it does not fall in (the items would hang over the hole); building the
 * lair anew builds room 19 anew too.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedTiles;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ThiefBossLevel extends LairLevel {

	//the room a fall leads to
	public static final int CATCH_ROOM = 19;

	//Level.DROP_TIMER of the fork
	public static final float DROP_TIMER = 10;

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
	}

	@Override
	public int room() {
		return 18;
	}

	@Override
	public Class<? extends LairTrophy> trophy() {
		return AncientCoin.class;
	}

	@Override
	protected int hallFloor() {
		return Terrain.EMPTY;
	}

	@Override
	protected int pillar() {
		return Terrain.CHASM;
	}

	@Override
	protected boolean build() {
		//a new lair has a new room below it
		Dungeon.generatedLevels.remove( Integer.valueOf( CATCH_ROOM + 1000 * BossArenas.ID ) );
		return super.build();
	}

	@Override
	protected Mob king() {
		return new ThiefKing();
	}

	@Override
	protected void guards( ArrayList<Mob> mobs, ArrayList<Integer> cells ) {
		mobs.add( new BanditKing() );
		cells.add( (TOP + 1) * width() + CENTER + 1 );
		mobs.add( new BanditKing() );
		cells.add( (TOP + 1) * width() + CENTER - 1 );
	}

	@Override
	protected String[] tracks() {
		return CityLevel.CITY_TRACK_LIST;
	}

	@Override
	protected float[] trackChances() {
		return CityLevel.CITY_TRACK_CHANCES;
	}

	@Override
	protected String bossTrack() {
		return Assets.Music.CITY_BOSS;
	}

	@Override
	public String tilesTex() {
		return SproutedTiles.VAULT;
	}

	// ===== the falling floor =====

	@Override
	public Actor addRespawner() {
		Actor.add( new FloorDropper() );
		return null;
	}

	//the fork's randomChasmCell(): up to 99 random cells off the map's edge rows until an empty floor cell
	public int randomChasmCell() {
		int cell;
		int count = 1;
		do {
			cell = Random.Int( width() + 1, length() - (width() + 1) );
			count++;
		} while (map[cell] != Terrain.EMPTY && count < 100);
		return cell;
	}

	//one floor cell falls in, if the cell found is empty floor with nobody and nothing on it
	public boolean dropFloor() {
		int cell = randomChasmCell();
		if (map[cell] != Terrain.EMPTY || Actor.findChar( cell ) != null || heaps.get( cell ) != null) {
			return false;
		}
		Level.set( cell, Terrain.CHASM, this );
		GameScene.updateMap( cell );
		Dungeon.observe();
		return true;
	}

	//not saved: added again on every arrival (the fork's floordropper)
	public static class FloorDropper extends Actor {

		{
			actPriority = BUFF_PRIO;
		}

		@Override
		protected boolean act() {
			if (!(Dungeon.level instanceof ThiefBossLevel)) {
				Actor.remove( this );
				return true;
			}
			((ThiefBossLevel) Dungeon.level).dropFloor();
			spend( DROP_TIMER );
			return true;
		}
	}

	// ===== texts =====

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get( ThiefBossLevel.class, "water_name" );
			case Terrain.HIGH_GRASS:
				return Messages.get( ThiefBossLevel.class, "high_grass_name" );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WALL_DECO:
			case Terrain.EMPTY_DECO:
				return Messages.get( ThiefBossLevel.class, "empty_deco_desc" );
			default:
				return super.tileDesc( tile );
		}
	}
}
