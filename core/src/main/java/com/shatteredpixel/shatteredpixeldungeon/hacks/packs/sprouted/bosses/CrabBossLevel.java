/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/CrabBossLevel.java): the Crab King's lair, boss arenas room 17. The fork's beach tiles, a hall of
 * clear pools between two lines of sea shells. The king comes with the lightning shell and four hermit crabs.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedTiles;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;

public class CrabBossLevel extends LairLevel {

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
	}

	@Override
	public int room() {
		return 17;
	}

	@Override
	public Class<? extends LairTrophy> trophy() {
		return ConchShell.class;
	}

	@Override
	protected int hallFloor() {
		return Terrain.WATER;
	}

	@Override
	protected int pillar() {
		return Terrain.STATUE;
	}

	@Override
	protected Mob king() {
		return new CrabKing();
	}

	@Override
	protected void guards( ArrayList<Mob> mobs, ArrayList<Integer> cells ) {
		mobs.add( new Shell() );
		cells.add( (TOP + 1) * width() + CENTER );
		mobs.add( new LairHermitCrab() );
		cells.add( (TOP + 1) * width() + CENTER + 1 );
		mobs.add( new LairHermitCrab() );
		cells.add( (TOP + 1) * width() + CENTER - 1 );
		mobs.add( new LairHermitCrab() );
		cells.add( (TOP + 2) * width() + CENTER );
		mobs.add( new LairHermitCrab() );
		cells.add( TOP * width() + CENTER );
	}

	@Override
	protected String[] tracks() {
		return CavesLevel.CAVES_TRACK_LIST;
	}

	@Override
	protected float[] trackChances() {
		return CavesLevel.CAVES_TRACK_CHANCES;
	}

	@Override
	protected String bossTrack() {
		return Assets.Music.CAVES_BOSS;
	}

	@Override
	public String tilesTex() {
		return SproutedTiles.BEACH;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get( CrabBossLevel.class, "water_name" );
			case Terrain.HIGH_GRASS:
				return Messages.get( CrabBossLevel.class, "high_grass_name" );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WALL_DECO:
			case Terrain.EMPTY_DECO:
				return Messages.get( CrabBossLevel.class, "empty_deco_desc" );
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get( CrabBossLevel.class, "statue_desc" );
			default:
				return super.tileDesc( tile );
		}
	}
}
