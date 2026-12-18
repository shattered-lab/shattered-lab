/*
 * Shattered Lab, content pack "Magic Ling: items".
 * GolemStatue: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;

//a living statue made by a scroll of golems, wearing the reader's weapon
public class GolemStatue extends Statue {

	public GolemStatue() {
		super();
		levelGenStatue = false;
		state = HUNTING;
		alignment = Alignment.ALLY;
	}

	public GolemStatue(Weapon weapon, int hp) {
		this();
		this.weapon = weapon;
		HP = HT = hp;
	}
}
