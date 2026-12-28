/*
 * Shattered Lab
 * Mod rule from Rat King Pixel Dungeon (rkpd2, Zrp200, GPLv3): subclasses boost the effective level of
 * some items, like the Mage already does for wands in that fork. The boost works like a temporary
 * upgrade: it is not shown on the item and it does not add charges.
 *   Battlemage: Mage's staff +2.
 *   Assassin:   every weapon, melee and thrown, +2.
 *   Freerunner: thrown weapons +2, wands +1, melee weapons with reach +1.
 * Only the item-level part of the fork's subclass changes is ported: no talent reworks.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class SubclassBonuses extends ModRule {

	public static final String ID = "rkpd2_subclass_bonus";

	@Override
	public String id(){
		return ID;
	}

	//extra effective level the hero's subclass gives an item. Called by Item.buffedLvl (//SHD hook).
	public static int bonus(Item item){
		if (Dungeon.hero() == null || !ModRules.on(ID)) return 0;
		HeroSubClass sub = Dungeon.hero().subClass;
		if (sub == null || sub == HeroSubClass.NONE) return 0;
		//the spirit bow ignores buffs and has no level of its own to boost
		if (item instanceof SpiritBow) return 0;
		switch (sub){
			case BATTLEMAGE:
				return item instanceof MagesStaff ? 2 : 0;
			case ASSASSIN:
				return item instanceof Weapon ? 2 : 0;
			case FREERUNNER:
				if (item instanceof MissileWeapon) return 2;
				if (item instanceof Wand) return 1;
				if (item instanceof Weapon && ((Weapon) item).reachFactor(Dungeon.hero()) > 1) return 1;
				return 0;
			default:
				return 0;
		}
	}
}
