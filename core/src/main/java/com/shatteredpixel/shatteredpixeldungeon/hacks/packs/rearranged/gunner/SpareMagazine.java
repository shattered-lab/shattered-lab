/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * What remains of a fallen gunner in a later run: using it gives 10 to 20 bullets.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.BulletItem;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.watabou.utils.Random;

public class SpareMagazine extends RemainsItem {

	{
		image = GunnerSheet.SPARE_MAG;
	}

	@Override
	protected void doEffect(Hero hero){
		BulletItem bullets = new BulletItem();
		bullets.quantity(Random.IntRange(10, 20));
		bullets.doPickUp(hero);
	}
}
