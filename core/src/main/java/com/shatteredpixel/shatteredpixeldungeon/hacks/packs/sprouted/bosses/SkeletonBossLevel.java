/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/SkeletonBossLevel.java): the Skeleton King's lair, boss arenas room 16. The fork's skeleton tiles,
 * statues for pillars, and old pottery (high grass), grass and dead shrubs over the floor. Three shrubs bar
 * the door, and a potion of liquid flame lies in the chamber to burn them. The king comes with his two hands.
 * Port note: the fork's shrubs (SHRUB: solid, block the view, burn) are Terrain.STATUE_SP drawn as the fork's
 * dead shrub by the lair's sheet.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SkeletonBossLevel extends LairLevel {

	{
		color1 = 0x6a723d;
		color2 = 0x88924c;
		viewDistance = 8;
	}

	@Override
	public int room() {
		return 16;
	}

	@Override
	public Class<? extends LairTrophy> trophy() {
		return Bone.class;
	}

	@Override
	protected int hallFloor() {
		return Terrain.EMPTY;
	}

	@Override
	protected int pillar() {
		return Terrain.STATUE;
	}

	@Override
	protected Mob king() {
		return new SkeletonKing();
	}

	@Override
	protected void guards( ArrayList<Mob> mobs, ArrayList<Integer> cells ) {
		mobs.add( new SkeletonHand1() );
		cells.add( (TOP + 1) * width() + CENTER );
		mobs.add( new SkeletonHand2() );
		cells.add( (TOP + 1) * width() + CENTER + 1 );
	}

	@Override
	protected String[] tracks() {
		return PrisonLevel.PRISON_TRACK_LIST;
	}

	@Override
	protected float[] trackChances() {
		return PrisonLevel.PRISON_TRACK_CHANCES;
	}

	@Override
	protected String bossTrack() {
		return Assets.Music.PRISON_BOSS;
	}

	@Override
	public String tilesTex() {
		return BossSheet.TILES_SKELETON_LAIR;
	}

	@Override
	protected void decorate() {
		super.decorate();

		map[ARENA_DOOR + width()] = Terrain.STATUE_SP;
		map[ARENA_DOOR + width() + 1] = Terrain.STATUE_SP;
		map[ARENA_DOOR + width() - 1] = Terrain.STATUE_SP;
		drop( new PotionOfLiquidFlame(), ARENA_DOOR + 2 * width() );

		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.WALL && Random.Int( 8 ) == 0) {
				map[i] = Terrain.WALL_DECO;
			}
			if (map[i] == Terrain.EMPTY && heaps.get( i ) == null && Random.Float() < .20f) map[i] = Terrain.HIGH_GRASS;
			if (map[i] == Terrain.EMPTY && heaps.get( i ) == null && Random.Float() < .25f) map[i] = Terrain.GRASS;
			if (map[i] == Terrain.EMPTY && heaps.get( i ) == null && Random.Float() < .30f) map[i] = Terrain.STATUE_SP;
		}
	}

	// ===== the shrubs block the view and burn =====

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.STATUE_SP) {
				losBlocking[i] = true;
				flamable[i] = true;
			}
		}
	}

	@Override
	public void updateCellFlags( int cell ) {
		super.updateCellFlags( cell );
		if (map[cell] == Terrain.STATUE_SP) {
			losBlocking[cell] = true;
			flamable[cell] = true;
		}
	}

	@Override
	public void destroy( int pos ) {
		if (map[pos] == Terrain.STATUE_SP) {
			Level.set( pos, Terrain.EMBERS, this );
		}
		super.destroy( pos );
	}

	// ===== texts =====

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get( SkeletonBossLevel.class, "water_name" );
			case Terrain.HIGH_GRASS:
				return Messages.get( SkeletonBossLevel.class, "high_grass_name" );
			case Terrain.STATUE_SP:
				return Messages.get( SkeletonBossLevel.class, "shrub_name" );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_DECO:
				return Messages.get( SkeletonBossLevel.class, "empty_deco_desc" );
			case Terrain.HIGH_GRASS:
				return Messages.get( SkeletonBossLevel.class, "high_grass_desc" );
			case Terrain.STATUE_SP:
				return Messages.get( SkeletonBossLevel.class, "shrub_desc" );
			default:
				return super.tileDesc( tile );
		}
	}
}
