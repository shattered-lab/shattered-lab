/*
 * Shattered Lab, content pack "RKPD2: Rat King".
 * Ported from Rat King Pixel Dungeon (rkpd2) by Zrp200 (GPLv3), based on Shattered Pixel Dungeon by Evan
 * Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The game hooks of the Rat King's class and subclass mechanics (rkpd2's HeroClass.is and HeroSubClass.is):
 * where the game asks whether the hero is a Warrior, Mage, Rogue or Huntress, the Rat King is all four; where
 * it asks for one of their eight subclasses, the King is all eight. The Duelist and the Cleric stay strict,
 * as in rkpd2, so the Rat King works there like any other class. For every other hero both checks are the
 * plain comparison they replace.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rkpd2.ratking;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.EnumSet;

public class RatKing {

	private static final EnumSet<HeroClass> CLASSES = EnumSet.of(
			HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS);

	private static final EnumSet<HeroSubClass> SUBCLASSES = EnumSet.of(
			HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR, HeroSubClass.BATTLEMAGE, HeroSubClass.WARLOCK,
			HeroSubClass.ASSASSIN, HeroSubClass.FREERUNNER, HeroSubClass.SNIPER, HeroSubClass.WARDEN);

	//the hero's class counts as cls
	public static boolean isClass(HeroClass actual, HeroClass cls){
		return actual == cls || (actual == HeroClass.RAT_KING && CLASSES.contains(cls));
	}

	//the hero's subclass counts as sub
	public static boolean isSub(HeroSubClass actual, HeroSubClass sub){
		return actual == sub || (actual == HeroSubClass.KING && SUBCLASSES.contains(sub));
	}

	//---------------- class armor ----------------

	//ClassArmor: the Rat King uses his crown's ability without wearing it
	public static boolean armorUnworn(Hero hero){
		return hero.heroClass == HeroClass.RAT_KING;
	}

	//ClassArmor: with too little charge for the ability, the Rat King supercharges his crown instead of failing:
	//it gains 100% charge and he loses a third of his health (never his last point). False for other heroes.
	public static boolean supercharge(Hero hero, ClassArmor armor){
		if (hero.heroClass != HeroClass.RAT_KING) return false;
		GLog.n(Messages.get(RatKing.class, "supercharge"));
		armor.charge += 100;
		hero.HP = Math.max(Math.min(hero.HP, 1), hero.HP * 2 / 3);
		Item.updateQuickslot();
		ScrollOfRecharging.charge(hero);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		return true;
	}
}
