/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeMines: the rules shared by the floors of the Gnome Mines (the static parts of the fork's GnomeContent and
 * GnomeRegularLevel): where they are on the rat route, their look and music, and their monsters (spinners,
 * bats and the three gnomes, one in five each).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.ratcity.RatCityBranch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.MutatedCreatures;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

public final class GnomeMines {

	private GnomeMines(){}

	//depths 11 to 15 of the rat route (branch 17), below the Multirat's arena
	public static final int FIRST = 11, BOSS = 15, ROCKER_DEPTH = 13;

	public static final int COLOR1 = 0x394451, COLOR2 = 0x96b6c4;

	public static final String MUSIC_DIR = "music/packs/antiworld_gnomes/";
	public static final String MUSIC_MINES = MUSIC_DIR + "apd_gnome_mines.ogg";
	public static final String MUSIC_BOSS = MUSIC_DIR + "apd_gnome_wizard_boss.ogg";

	public static void playMusic( boolean boss ){
		Music.INSTANCE.play( boss ? MUSIC_BOSS : MUSIC_MINES, true );
	}

	public static Mob newMob(){
		switch (Random.Int( 5 )){
			case 0: return new Spinner();
			case 1: return new Bat();
			case 2: return new GnomeMobs.Scurrying();
			case 3: return new GnomeMobs.Fat();
			default: return new GnomeMobs.Tamer();
		}
	}

	//the level's createMob: a mines monster, which the game's champions and the mutated creatures rule may change
	public static Mob createMob(){
		Mob m = newMob();
		ChampionEnemy.rollForChampion( m );
		MutatedCreatures.roll( m );
		return m;
	}

	//the boss floor's exit leads on: a chapter of the route starts right below it and its pack is on
	public static boolean continues(){
		RatCityBranch.Chapter c = RatCityBranch.chapterAt( BOSS + 1 );
		return c != null && c.open();
	}
}
