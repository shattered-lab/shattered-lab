/*
 * Shattered Lab, content pack "Antiworld: Rat City".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RatCity: the rules shared by the floors of Rat City (the fork's RatCityRules and the static parts of its
 * RatCityLevel): the look, the music, the city's monsters and how many of them there are.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.MutatedCreatures;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

public final class RatCity {

	private RatCity(){}

	public static final int COLOR1 = 0x6e5136, COLOR2 = 0xc69b63;

	//the city's rats give experience up to hero level 12 (the game's rat: 5). The game saves a monster's cap,
	//so the fork's restoreCityRats (which put it back after loading) is not needed.
	public static final int MAX_LVL = 12;

	public static final String MUSIC_DIR = "music/packs/antiworld_ratcity/";
	public static final String MUSIC_CITY = MUSIC_DIR + "apd_rat_city.ogg";
	public static final String MUSIC_BOSS = MUSIC_DIR + "apd_multirat.ogg";

	public static void playMusic( boolean boss ){
		Music.INSTANCE.play( boss ? MUSIC_BOSS : MUSIC_CITY, true );
	}

	//monsters at once on a town floor: 12, 14, 16 and 18 on floors 6 to 9
	public static int mobLimit( int depth ){
		return 2 * (5 + depth % 5);
	}

	//the city breeds fast: monsters come back 2.5 times as often
	public static float respawnCooldown( float base ){
		return base / 2.5f;
	}

	//the shares of a city monster, in percent
	public static final int RAT = 42, ALBINO = 10, ARCHER = 25, MAGE = 23;

	public static Mob newCityMob(){
		int r = Random.Int( 100 );
		Mob mob = r < RAT ? new Rat() : r < RAT + ALBINO ? new Albino() : r < RAT + ALBINO + ARCHER ? new RatArcher() : new RatMage();
		mob.maxLvl = MAX_LVL;
		return mob;
	}

	//the level's createMob: a city monster, which the mutated creatures rule may change as it does any other
	public static Mob createMob(){
		Mob m = newCityMob();
		MutatedCreatures.roll( m );
		return m;
	}
}
