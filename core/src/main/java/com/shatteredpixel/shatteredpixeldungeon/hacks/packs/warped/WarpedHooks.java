/*
 * Shattered Lab: the places where the Warped Pixel Dungeon (GabriWar, GPLv3) packs touch the game's own
 * classes. Without their effects on a character every one of them gives back the game's value.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana.Sprouting;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana.Stunned;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court.FrostBurn;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.MuscleTonic;

public class WarpedHooks {

	//Char.speed
	public static float speed(Char ch) {
		float speed = 1f;
		if (ch.buff(Stunned.class) != null) speed /= 8f;
		if (ch.buff(Sprouting.class) != null) speed /= 2f;
		return speed;
	}

	//Char.spend: frostburn slows as chill does, and not on top of it or of a slow
	public static float timeScale(Char ch) {
		FrostBurn burn = ch.buff(FrostBurn.class);
		return burn == null || ch.buff(Slow.class) != null || ch.buff(Chill.class) != null ? 1f : burn.speedFactor();
	}

	//Hero.STR
	public static int strength(Hero h) {
		return h.buff(MuscleTonic.class) != null ? 1 : 0;
	}
}
