/*
 * Shattered Lab, content pack "Antiworld: items".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Cursed wand: every zap is a random cursed effect. Removing the curse does not help: the next zap
 * curses it again.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Bundle;

public class PermanentlyCursedWand extends Wand {

	{
		image = AntiSheet.CURSED_WAND;
		cursed = cursedKnown = true;
	}

	@Override
	public boolean tryToZap( Hero hero, int target ){
		cursed = true;
		return super.tryToZap( hero, target );
	}

	//the game's cursed zap does the work
	@Override
	public void onZap( Ballistica bolt ){
	}

	@Override
	public void onHit( MagesStaff staff, Char attacker, Char defender, int damage ){
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		cursed = true;
	}

	@Override
	public Item upgrade(){
		super.upgrade();
		cursed = true;
		updateLevel();
		return this;
	}

	@Override
	public Item random(){
		super.random();
		cursed = true;
		return this;
	}
}
