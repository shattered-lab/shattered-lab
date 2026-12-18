/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The barber's comb: a slow tier 4 greatsword whose blow also hits the enemies on the two cells beside the
 * target (Hero.attack, a //SHD line).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;

public class BarberComb extends Greatsword {

	{
		image = ArmsSheet.BARBER_COMB;
		tier = 4;
		DLY = 3f;
	}
}
