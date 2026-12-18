/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Cheesy Cheetos: a snack (half a meal) that gives every carried wand and staff two charges, and the
 * Duelist two weapon ability charges (four for the Champion).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;

public class CheesyCheetos extends Food {

	{
		image = AntiSheet.CHEESY_CHEETOS;
		energy = Hunger.HUNGRY / 2f;
	}

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		for (Wand wand : hero.belongings.getAllItems( Wand.class )) wand.gainCharge( 2 );
		for (MagesStaff staff : hero.belongings.getAllItems( MagesStaff.class )) staff.gainCharge( 2, false );
		MeleeWeapon.Charger charger = hero.buff( MeleeWeapon.Charger.class );
		if (charger != null) charger.gainCharge( hero.subClass == HeroSubClass.CHAMPION ? 4 : 2 );
		updateQuickslot();
	}
}
