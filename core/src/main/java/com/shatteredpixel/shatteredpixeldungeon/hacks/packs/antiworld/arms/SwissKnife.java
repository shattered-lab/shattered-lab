/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The Swiss knife: a tier 4 whip with reach 4, made in the alchemy pot from a pickaxe, a whip and a tier 1
 * melee weapon (8 energy).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip;

import java.util.ArrayList;

public class SwissKnife extends Whip {

	{
		image = ArmsSheet.SWISS_KNIFE;
		tier = 4;
		RCH = 4;
	}

	@Override
	public int max( int lvl ){
		return 32 + 6 * lvl;
	}

	//the knife's ingredients: identified and free of curses
	static boolean ingredient( Item i ){
		if (i.cursed || !i.isIdentified()) return false;
		return i instanceof Pickaxe || whip( i ) || (i instanceof MeleeWeapon && ((MeleeWeapon) i).tier == 1);
	}

	//a whip, not a knife: the knife is a whip here (for its lash), where the fork's was a plain weapon
	static boolean whip( Item i ){
		return i instanceof Whip && !(i instanceof SwissKnife);
	}

	public static class Craft extends Recipe {

		@Override
		public boolean testIngredients( ArrayList<Item> a ){
			if (a.size() != 3) return false;
			boolean pick = false, whip = false, small = false;
			for (Item i : a){
				if (i.cursed || !i.isIdentified() || i.quantity() < 1) return false;
				if (i instanceof Pickaxe) pick = true;
				else if (whip( i )) whip = true;
				else if (i instanceof MeleeWeapon && ((MeleeWeapon) i).tier == 1) small = true;
				else return false;
			}
			return pick && whip && small;
		}

		@Override
		public int cost( ArrayList<Item> a ){
			return 8;
		}

		@Override
		public Item brew( ArrayList<Item> a ){
			if (!testIngredients( a )) return null;
			for (Item i : a) i.quantity( i.quantity() - 1 );
			return sampleOutput( a );
		}

		@Override
		public Item sampleOutput( ArrayList<Item> a ){
			return new SwissKnife();
		}
	}
}
