/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * PowerfulDegrade: the Rat King's stronger degradation, it takes away every upgrade worn and carried, from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.Image;

public class PowerfulDegrade extends Degrade {

	//Item.buffedLvl: whether the item is worn or carried by a hero under it
	public static boolean holds( Item item ) {
		if (!Party.inRun() || Char.partyBuff( PowerfulDegrade.class ) == null) return false;
		Hero owner = Party.ownerOf( item );
		return owner != null && owner.buff( PowerfulDegrade.class ) != null;
	}

	//Wand.buffedLvl: a wand inside the mage's staff is not in the bag itself
	public static int staffWand( Char holder, Item wand, int lvl ) {
		return holder instanceof Hero && !((Hero) holder).belongings.contains( wand )
				&& holder.buff( PowerfulDegrade.class ) != null ? Math.min( 0, lvl ) : lvl;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0xff654a );
	}
}
