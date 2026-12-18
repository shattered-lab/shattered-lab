/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * DisposableMissileWeapon: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3); Warped Pixel Dungeon
 * (GabriWar) keeps the same class. A projectile that exists for one throw only: throwing it never
 * splits a stack off it, it flies itself.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public abstract class DisposableMissileWeapon extends MissileWeapon {

	@Override
	public Item split(int amount) {
		return this;
	}
}
