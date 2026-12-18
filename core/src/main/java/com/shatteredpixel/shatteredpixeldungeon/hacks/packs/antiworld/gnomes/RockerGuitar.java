/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RockerGuitar: the gnome rocker's stolen guitar, in the guitar room of floor 13. A quest item, worth nothing.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class RockerGuitar extends Item {

	{
		image = GnomeSheet.ROCKER_GUITAR;
		unique = true;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public int value(){
		return 0;
	}
}
