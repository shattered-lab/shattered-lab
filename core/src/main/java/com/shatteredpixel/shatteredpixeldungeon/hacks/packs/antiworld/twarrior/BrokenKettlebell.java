/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * What remains of a fallen Tainted Warrior in a later run's bones: using it gives any hero +1 strength for
 * 15 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;

public class BrokenKettlebell extends RemainsItem {

	{
		image = TWSheet.BROKEN_KETTLEBELL;
	}

	@Override
	protected void doEffect(Hero hero){
		Buff.prolong(hero, TWBuffs.KettlebellStrength.class, 15f);
	}
}
