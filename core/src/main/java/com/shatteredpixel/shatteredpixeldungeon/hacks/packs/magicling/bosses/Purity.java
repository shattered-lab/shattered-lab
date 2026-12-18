// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;

public class Purity extends PotionOfPurity {
	public void reset(){ image = MagicLingBosses.SHEET.base + 1; }
	public boolean isKnown(){ return true; }
	public void setKnown(){}
	public int energyVal(){ return 0; }
	public int value(){ return 0; }
}
