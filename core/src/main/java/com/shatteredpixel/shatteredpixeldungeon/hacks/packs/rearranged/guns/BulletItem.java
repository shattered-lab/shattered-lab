/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * BulletItem: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), also in Warped Pixel Dungeon
 * (GabriWar). The forks keep spare ammunition as a global counter; here bullets are a plain stack in
 * the backpack: it shows its count, saves with the inventory, and a gun's reload takes from it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

public class BulletItem extends Item {

	{
		image = GunSheet.BULLET;
		stackable = true;
	}

	public BulletItem() {
		this( 1 );
	}

	public BulletItem( int value ) {
		this.quantity = value;
	}

	//a handful lying on a floor
	@Override
	public Item random() {
		quantity = Random.IntRange( 10, 25 );
		return this;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return quantity;
	}

	//all bullets the hero carries, in every bag
	public static int count( Hero hero ){
		if (hero == null) return 0;
		int n = 0;
		for (BulletItem b : hero.belongings.getAllItems( BulletItem.class )) n += b.quantity();
		return n;
	}

	//takes up to n bullets from the hero's stacks, returns how many it took
	public static int spend( Hero hero, int n ){
		int left = n;
		for (BulletItem b : hero.belongings.getAllItems( BulletItem.class )) {
			if (left <= 0) break;
			int take = Math.min( left, b.quantity() );
			if (take >= b.quantity()) {
				Dungeon.hero().quickslot.convertToPlaceholder( b );
				b.detachAll( hero.belongings.backpack );
			} else {
				b.quantity( b.quantity() - take );
			}
			left -= take;
		}
		updateQuickslot();
		return n - left;
	}
}
