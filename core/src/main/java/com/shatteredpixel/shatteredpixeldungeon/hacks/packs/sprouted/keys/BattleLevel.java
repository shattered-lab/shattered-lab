/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/BattleLevel, depth 28 there, 27 of branch 20 here): the old battlefield, opened by the ancient
 * prison key. Grass, high grass and dead shrubs with 16 mossy skeletons (a new one every 30 turns) and their
 * grave protectors, and a chest with 200 holy hand grenades that stay behind when the hero leaves.
 * Port note: the fork draws it with its prison tiles, whose shrub is a dead brown bush; the converted prison
 * sheet (SproutedTiles.BATTLE) keeps that bush. Warped's mossy skeleton is used as it is.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedTiles;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.MossySkeleton;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;

public class BattleLevel extends SproutedCaveLevel {

	public static final int GRENADES = 200;

	{
		color1 = 0x6a723d;
		color2 = 0x88924c;
	}

	@Override
	public int nMobs() {
		return 16;
	}

	@Override
	public float respawnTime() {
		return 30;
	}

	@Override
	protected Class<? extends Mob> mainMob() {
		return MossySkeleton.class;
	}

	@Override
	protected Class<? extends Mob> protector() {
		return GraveProtector.class;
	}

	@Override
	protected boolean bushes() {
		return true;
	}

	@Override
	protected void decorate() {
		decorateCommon();
		scatter( Terrain.HIGH_GRASS, 0.20f, Terrain.GRASS, 0.25f, Terrain.STATUE, 0.30f );
	}

	@Override
	protected void levelItems() {
		int pos = randomDestination( null );
		drop( new BattleGrenade().quantity( GRENADES ), pos ).type = Heap.Type.CHEST;
	}

	@Override
	public String tilesTex() {
		return SproutedTiles.BATTLE;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	public void playLevelMusic() {
		if (Statistics.amuletObtained) {
			Music.INSTANCE.play( Assets.Music.PRISON_TENSE, true );
		} else {
			Music.INSTANCE.playTracks( PrisonLevel.PRISON_TRACK_LIST, PrisonLevel.PRISON_TRACK_CHANCES, false );
		}
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get( BattleLevel.class, "water_name" );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.EMPTY_DECO) return Messages.get( BattleLevel.class, "empty_deco_desc" );
		return super.tileDesc( tile );
	}
}
