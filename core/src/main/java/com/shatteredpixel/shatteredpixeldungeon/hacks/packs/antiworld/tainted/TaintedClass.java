/*
 * Shattered Lab, Antiworld tainted heroes (packs antiworld_tainted_*).
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * What the fork's six tainted heroes share, as a base for their PackClass:
 *  - each is the tainted form of a game class (base()): its splash at hero select is named after that class;
 *  - the fork starts them without the common kit (cloth armor, food, a known scroll of identify), while our
 *    PackClass.initHero runs after it: bareKit() takes it back; the velvet pouch and waterskin stay;
 *  - the warrior, mage and rogue need 15% more experience per level (expFactor);
 *  - their crown abilities give no tier 4 talents (CrownAbility), so tier 4 has no points to spend.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tainted;

import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;

import java.util.ArrayList;
import java.util.Locale;

public abstract class TaintedClass extends PackClass {

	//the game's class this hero is the tainted form of
	public abstract HeroClass base();

	//experience needed per level, times the game's (the fork's TaintedRules.experience: 1.15 for the
	//warrior, mage and rogue)
	protected double expFactor(){
		return 1;
	}

	public boolean is(Hero h){
		return h != null && h.heroClass == cls();
	}

	//the fork's heroes skip the common kit: no cloth armor, no food, the scroll of identify not known
	protected static void bareKit(Hero hero){
		if (hero.belongings.armor instanceof ClothArmor) hero.belongings.armor = null;
		for (Item i : new ArrayList<>(hero.belongings.backpack.items)){
			if (i.getClass() == Food.class) i.detachAll(hero.belongings.backpack);
		}
		Scroll.getKnown().remove(ScrollOfIdentify.class);
		Statistics.itemTypesDiscovered.remove(ScrollOfIdentify.class);
	}

	@Override
	public String splashArt(){
		return "splashes/packs/antiworld_tainted_" + base().name().toLowerCase(Locale.ENGLISH) + ".png";
	}

	@Override
	public int maxExp(Hero hero, int exp){
		return is(hero) && expFactor() != 1 ? (int) Math.ceil(exp * expFactor()) : exp;
	}

	@Override
	public boolean hasTalentTier(Hero hero, int tier){
		return tier != 4 || !is(hero);
	}
}
