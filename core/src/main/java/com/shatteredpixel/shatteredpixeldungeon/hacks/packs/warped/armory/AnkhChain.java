/*
 * Shattered Lab, content pack "Warped: armor, magic & bags".
 * AnkhChain: from Warped Pixel Dungeon (GabriWar, GPLv3). A bag for ankhs and rings. Keys are journal
 * items in this game and never in a bag, so the fork's key slots are gone.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;

public class AnkhChain extends Bag {

	{
		image = ArmorySheet.ANKH_CHAIN;
	}

	@Override
	public boolean canHold( Item item ){
		if (item instanceof Ankh || item instanceof Ring){
			return super.canHold( item );
		}
		return false;
	}

	@Override
	public int capacity(){
		return 48;
	}

	@Override
	public int value(){
		return 50;
	}
}
