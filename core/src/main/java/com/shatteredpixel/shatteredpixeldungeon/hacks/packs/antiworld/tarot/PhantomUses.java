/*
 * Shattered Lab, content pack "Antiworld: tarot".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The five uses of a phantom item (the Hierophant's tome and cookbook, the reversed Magician's wand). They
 * never recharge; the item vanishes with the last one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundle;

public final class PhantomUses {

	public static final int USES = 5;

	private int remaining = USES;

	public boolean available(){
		return remaining > 0;
	}

	public int remaining(){
		return remaining;
	}

	public String status(){
		return remaining + "/" + USES;
	}

	public void spend( Item item, Hero hero ){
		if (remaining > 0 && --remaining == 0) item.detachAll( hero.belongings.backpack );
		Item.updateQuickslot();
	}

	public void store( Bundle b ){
		b.put( "phantom_uses", remaining );
	}

	public void restore( Bundle b ){
		remaining = b.contains( "phantom_uses" ) ? Math.max( 0, Math.min( USES, b.getInt( "phantom_uses" ) ) ) : USES;
	}
}
