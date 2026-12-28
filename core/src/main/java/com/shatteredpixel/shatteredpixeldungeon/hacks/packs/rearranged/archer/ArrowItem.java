/*
 * Shattered Lab, content pack "Re-ARranged: Archer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * ArrowItem: the archer's ammunition. The fork keeps spare ammunition as one global counter shared by
 * guns and bows (Dungeon.bullet); here arrows are a plain stack in the backpack, as the firearms pack
 * keeps its bullets: it shows its count, saves with the inventory, and every shot of a bow takes one.
 * Arrows that miss or pin an enemy drop to the floor as arrows again.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

public class ArrowItem extends Item {

	{
		image = ArcherSheet.ARROW;
		stackable = true;
	}

	public ArrowItem() {
		this( 1 );
	}

	public ArrowItem( int value ) {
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

	//all arrows the hero carries, in every bag
	public static int count( Hero hero ){
		if (hero == null) return 0;
		int n = 0;
		for (ArrowItem a : hero.belongings.getAllItems( ArrowItem.class )) n += a.quantity();
		return n;
	}

	//takes up to n arrows from the hero's stacks, returns how many it took
	public static int spend( Hero hero, int n ){
		int left = n;
		for (ArrowItem a : hero.belongings.getAllItems( ArrowItem.class )) {
			if (left <= 0) break;
			int take = Math.min( left, a.quantity() );
			if (take >= a.quantity()) {
				Dungeon.hero().quickslot.convertToPlaceholder( a );
				a.detachAll( hero.belongings.backpack );
			} else {
				a.quantity( a.quantity() - take );
			}
			left -= take;
		}
		updateQuickslot();
		return n - left;
	}

	//puts n arrows in the backpack (or on the hero's cell when it is full)
	public static void give( Hero hero, int n ){
		if (n <= 0) return;
		ArrowItem arrows = new ArrowItem( n );
		if (!arrows.collect()) {
			Dungeon.level.drop( arrows, hero.pos ).sprite.drop();
		}
		updateQuickslot();
	}
}
