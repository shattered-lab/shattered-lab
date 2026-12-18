/*
 * Shattered Lab, content pack "Summoning: items".
 * Enrage: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: the target enemy goes amok and gets a burst of speed.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

public class Enrage extends TargetedSpell {

	{
		image = SummonSheet.ENRAGE;
	}

	@Override
	protected void affectTarget(Ballistica bolt, Hero hero) {
		Char ch = Actor.findChar(bolt.collisionPos);
		if (ch != null && ch != hero) {
			Buff.affect(ch, Amok.class, 15f);
			Buff.affect(ch, Adrenaline.class, 5f);
		}
		onSpellused();
	}

	@Override
	public int value() {
		return 20 * quantity;
	}

	@Override
	public int energyVal() {
		return 4 * quantity;
	}
}
