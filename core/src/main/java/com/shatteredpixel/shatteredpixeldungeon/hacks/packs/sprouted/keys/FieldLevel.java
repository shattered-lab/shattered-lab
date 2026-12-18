/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/FieldLevel, depth 27 there, 26 of branch 20 here): the Field, opened by the ancient sewers key.
 * A forest cave of grass, high grass and shrubs with 10 gnoll archers (a new one every 20 turns) and their
 * forest protectors; each archer drops 3 forest darts. The view reaches 6 cells. No items.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedTiles;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;

public class FieldLevel extends SproutedCaveLevel {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;

		viewDistance = Math.min( 6, viewDistance );
	}

	@Override
	public int nMobs() {
		return 10;
	}

	@Override
	public float respawnTime() {
		return 20;
	}

	@Override
	protected Class<? extends Mob> mainMob() {
		return FieldArcher.class;
	}

	@Override
	protected Class<? extends Mob> protector() {
		return ForestProtector.class;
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
	}

	@Override
	public String tilesTex() {
		return SproutedTiles.FOREST;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	public void playLevelMusic() {
		if (Statistics.amuletObtained) {
			Music.INSTANCE.play( Assets.Music.SEWERS_TENSE, true );
		} else {
			Music.INSTANCE.playTracks( SewerLevel.SEWER_TRACK_LIST, SewerLevel.SEWER_TRACK_CHANCES, false );
		}
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get( FieldLevel.class, "water_name" );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.EMPTY_DECO) return Messages.get( FieldLevel.class, "empty_deco_desc" );
		return super.tileDesc( tile );
	}
}
