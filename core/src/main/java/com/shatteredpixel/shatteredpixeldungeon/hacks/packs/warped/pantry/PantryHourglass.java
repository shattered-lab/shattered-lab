/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * PantryHourglass: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Hidden hourglass that runs the potion of time: it holds the charges and the freeze buff, and is never carried by the hero.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class PantryHourglass extends TimekeepersHourglass {

	//the time freeze of the artifact, with this many charges (two turns each)
	public void freeze(Hero hero, int charges) {
		charge = charges;
		GameScene.flash(0x80FFFFFF);
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
		Invisibility.dispel(hero);
		activeBuff = new timeFreeze();
		activeBuff.attachTo(hero);
		((timeFreeze) activeBuff).processTime(0f);
	}
}
