/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/VaultLevel, depth 30 there, 29 of branch 20 here; Warped's SproutedVaultLevel): the gold vault,
 * opened by the ancient city key. Gold statues, gem flowers and 50 piles of 100 to 299 gold, guarded by
 * 16 crazy gold thieves (a new one every 20 turns) and their vault protectors.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedTiles;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

public class GoldVaultLevel extends SproutedCaveLevel {

	public static final int PILES = 50;

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
	}

	@Override
	public int nMobs() {
		return 16;
	}

	@Override
	public float respawnTime() {
		return 20;
	}

	@Override
	protected Class<? extends Mob> mainMob() {
		return GoldThief.class;
	}

	@Override
	protected Class<? extends Mob> protector() {
		return VaultProtector.class;
	}

	@Override
	protected void decorate() {
		decorateCommon();
		scatter( Terrain.STATUE, 0.15f, Terrain.HIGH_GRASS, 0.10f, Terrain.GRASS, 0.10f );
	}

	@Override
	protected void levelItems() {
		for (int i = 0; i < PILES; i++) {
			int pos = randomDestination( null );
			drop( new Gold( Random.Int( 100, 300 ) ), pos );
		}
	}

	@Override
	public String tilesTex() {
		return SproutedTiles.VAULT;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	public void playLevelMusic() {
		if (Statistics.amuletObtained) {
			Music.INSTANCE.play( Assets.Music.CITY_TENSE, true );
		} else {
			Music.INSTANCE.playTracks( CityLevel.CITY_TRACK_LIST, CityLevel.CITY_TRACK_CHANCES, false );
		}
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:      return Messages.get( GoldVaultLevel.class, "water_name" );
			case Terrain.HIGH_GRASS: return Messages.get( GoldVaultLevel.class, "high_grass_name" );
			default:                 return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WALL_DECO:
			case Terrain.EMPTY_DECO: return Messages.get( GoldVaultLevel.class, "empty_deco_desc" );
			case Terrain.STATUE:
			case Terrain.STATUE_SP:  return Messages.get( GoldVaultLevel.class, "statue_desc" );
			default:                 return super.tileDesc( tile );
		}
	}
}
