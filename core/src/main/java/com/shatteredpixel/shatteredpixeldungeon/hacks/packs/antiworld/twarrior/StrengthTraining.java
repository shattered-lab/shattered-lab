/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * Crown ability: a full charge for one permanent point of strength. Repeatable.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.CrownAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;

public class StrengthTraining extends CrownAbility {

	public static final int COST = 100;

	public StrengthTraining(){
		super(COST, TaintedWarriorClass.ICONS + TWSheet.ICON_TRAINING, false);
	}

	@Override
	protected void activate(ClassArmor armor, Hero h, Integer target){
		if (!pay(armor, h)) return;
		h.STR++;
		if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.CROWN), 12);
		finish(h);
	}
}
