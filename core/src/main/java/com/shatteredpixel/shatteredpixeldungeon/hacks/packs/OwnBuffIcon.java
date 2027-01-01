/*
 * Shattered Lab
 * A pack buff whose icon is a picture of its own instead of a cell of the game's buff sheets (BuffIcon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

public interface OwnBuffIcon {

	//assets path of the icon: 16x16 when large, 7x7 otherwise
	String buffIcon(boolean large);
}
