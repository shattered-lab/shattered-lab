/*
 * Shattered Lab, content pack "Magic Ling: items".
 * ArmoredGolem: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;

//a living statue made by a scroll of golems, wearing the reader's armor and carrying a plain dagger. It drops
//both when destroyed.
public class ArmoredGolem extends ArmoredStatue {

	public ArmoredGolem() {
		super();
		levelGenStatue = false;
		state = HUNTING;
		alignment = Alignment.ALLY;
		weapon = new Dagger();
	}

	public ArmoredGolem(Armor armor, int hp) {
		this();
		this.armor = armor;
		HP = HT = hp;
	}

	@Override
	public void die(Object cause) {
		if (armor != null){
			Dungeon.level.drop(armor, pos).sprite.drop();
		}
		super.die(cause);
	}
}
