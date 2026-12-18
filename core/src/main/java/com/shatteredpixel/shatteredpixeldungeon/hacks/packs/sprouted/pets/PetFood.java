/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later): the food table of the fork's pet tab
 * (windows/WndHero.java, checkFood). The fork's Meat is Warped's monster meat here, its berries and nuts
 * Warped's (pantry); the moonberries come with a later Sprouted pack. Stewed meat, which the fork did not
 * have, counts as cooked meat.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blackberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Blueberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Cloudberry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.MonsterMeat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry.Nut;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.StewedMeat;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;

public class PetFood {

	public static boolean cooked(Object f){
		return f instanceof ChargrilledMeat || f instanceof StewedMeat;
	}

	//Meat, ChargrilledMeat, FrozenCarpaccio, MysteryMeat
	public static boolean meat(Object f){
		return f instanceof MonsterMeat || cooked(f) || f instanceof FrozenCarpaccio || f instanceof MysteryMeat;
	}

	//Blackberry, Blueberry, Cloudberry (Moonberry, FullMoonberry)
	public static boolean berry(Object f){
		if (f instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items.Moonberry) return true; //and FullMoonberry (sprouted_items)
		return f instanceof Blackberry || f instanceof Blueberry || f instanceof Cloudberry;
	}

	//Nut, ToastedNut
	public static boolean nut(Object f){
		return f instanceof Nut;
	}

	public static boolean seed(Object f){
		return f instanceof Plant.Seed;
	}

	//anything a pet could eat: what the feeding window offers
	public static boolean any(Object f){
		return meat(f) || berry(f) || nut(f) || seed(f);
	}
}
