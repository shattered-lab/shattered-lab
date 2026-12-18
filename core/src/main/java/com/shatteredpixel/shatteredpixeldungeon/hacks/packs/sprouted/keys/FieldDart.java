/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the forest darts the Field's gnoll archers drop (3 each, F Ghost.GnollArcher.die). They belong to the
 * Field: leaving it with the ancient sewers key takes them back (the fork took every forest dart the hero
 * had; these are kept apart so that darts found elsewhere stay). Otherwise Warped's forest dart.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles.ForestDart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class FieldDart extends ForestDart {

	@Override
	public String desc() {
		return super.desc() + "\n\n" + Messages.get( FieldDart.class, "bound" );
	}
}
