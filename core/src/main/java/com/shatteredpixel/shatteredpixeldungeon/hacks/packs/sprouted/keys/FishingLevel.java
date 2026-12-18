/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/FishingLevel, depth 29 there, 28 of branch 20 here): the fishing cave, opened by the ancient caves
 * key. Water almost everywhere, with patches of sand, 30 albino piranhas (a new one every 50 turns, anywhere
 * in the water) and their fish protectors, and next to the arrival cell a chest with 99 fishing bombs and a
 * potion of levitation. Grass does not grow back here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedTiles;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Patch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

public class FishingLevel extends SproutedCaveLevel {

	public static final int BOMBS = 99;

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	@Override
	public int nMobs() {
		return 30;
	}

	@Override
	public float respawnTime() {
		return 50;
	}

	@Override
	protected Class<? extends Mob> mainMob() {
		return AlbinoPiranha.class;
	}

	@Override
	protected Class<? extends Mob> protector() {
		return FishProtector.class;
	}

	@Override
	protected boolean regrows() {
		return false;
	}

	@Override
	protected boolean waterSpawns() {
		return true;
	}

	//F FishingLevel.build: 95% of the floor turns to water, then patches dry up
	@Override
	protected void shape() {
		feeling = Feeling.WATER;
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Float() < .95f) map[i] = Terrain.WATER;
		}
		boolean[] patch = Patch.generate( width(), height(), 0.45f, 6, false );
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.WATER && patch[i]) map[i] = Terrain.EMPTY;
		}
	}

	@Override
	protected void decorate() {
		decorateCommon();
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.WALL && Random.Int( 8 ) == 0) {
				map[i] = Terrain.WALL_DECO;
			}
		}
	}

	@Override
	protected void levelItems() {
		int pos = arrival + 1;
		drop( new FishingBomb().quantity( BOMBS ), pos ).type = Heap.Type.CHEST;
		drop( new PotionOfLevitation(), pos );
	}

	@Override
	public String tilesTex() {
		return SproutedTiles.BEACH;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	public void playLevelMusic() {
		if (Statistics.amuletObtained) {
			Music.INSTANCE.play( Assets.Music.CAVES_TENSE, true );
		} else {
			Music.INSTANCE.playTracks( CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false );
		}
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:      return Messages.get( FishingLevel.class, "water_name" );
			case Terrain.HIGH_GRASS: return Messages.get( FishingLevel.class, "high_grass_name" );
			default:                 return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WALL_DECO:
			case Terrain.EMPTY_DECO: return Messages.get( FishingLevel.class, "empty_deco_desc" );
			case Terrain.STATUE:
			case Terrain.STATUE_SP:  return Messages.get( FishingLevel.class, "statue_desc" );
			default:                 return super.tileDesc( tile );
		}
	}
}
