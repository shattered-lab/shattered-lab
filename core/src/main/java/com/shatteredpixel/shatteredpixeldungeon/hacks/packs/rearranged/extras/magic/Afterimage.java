/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * Afterimage: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Armor glyph: the armor protects less, but your evasion grows by 20% for every level of the armor.
 * It has no proc; Armor.evasionFactor and Armor.DRMax call the two helpers below.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.magic;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class Afterimage extends Armor.Glyph {

	private static ItemSprite.Glowing BLACK = new ItemSprite.Glowing( 0x888888, 0.5f );

	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		//no proc effect, see evasion() and tierPenalty()
		return damage;
	}

	//the evasion of a wearer of armor, with the glyph's boost if the armor has it (hook in Armor.evasionFactor)
	public static float evasion( Armor armor, Char owner, float evasion ){
		if (armor.hasGlyph(Afterimage.class, owner)){
			evasion *= (float) Math.pow(1.2f, Math.max(0, armor.buffedLvl()));
		}
		return evasion;
	}

	//how much lower the armor's tier counts in its damage reduction (hook in Armor.DRMax)
	public static int tierPenalty( Armor armor ){
		Char hero = Party.holder( armor );
		return hero != null && armor.hasGlyph(Afterimage.class, hero) ? 1 : 0;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return BLACK;
	}
}
