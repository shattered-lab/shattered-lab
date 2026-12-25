/*
 * Shattered Lab
 * Guards for values that only go wild at absurd item levels made in the workshop.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import java.util.HashSet;

public class HackSafety {

	public static void restoreWandCharging(Hero hero){
		if (hero == null || hero.belongings == null) return;
		HashSet<Wand> charging = new HashSet<>();
		for (Wand.Charger buff : hero.buffs(Wand.Charger.class)) charging.add(buff.wand());
		MagicalHolster holster = hero.belongings.getItem(MagicalHolster.class);
		for (Wand wand : hero.belongings.getAllItems(Wand.class)){
			if (charging.contains(wand)) continue;
			if (holster != null && holster.contains(wand)) wand.charge(hero, MagicalHolster.HOLSTER_SCALE_FACTOR);
			else wand.charge(hero);
		}
	}

	//Artifacts, wands and weapons turn partialCharge into charges one at a time
	//(while (partialCharge >= 1) { partialCharge--; charge++; }). At absurd levels or with a huge ring
	//of energy partialCharge became huge or Infinity, and Infinity - 1 is still Infinity: the turn never
	//ended (Crashlytics, 1.2: ethereal chains, "timeout waiting for actor thread").
	//The normal game never holds more than a few, so 100 changes nothing there. NaN would stop charging for good.
	public static final float MAX_PARTIAL = 100f;

	//-Infinity (a negative charge rate times a huge ring) would stop charging for good, so cap that side too
	public static float partial( float value ){
		if (value != value) return 0f;
		return Math.max( -MAX_PARTIAL, Math.min( value, MAX_PARTIAL ) );
	}
}
