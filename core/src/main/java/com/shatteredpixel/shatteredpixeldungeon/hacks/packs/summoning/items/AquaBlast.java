/*
 * Shattered Lab, content pack "Summoning: items".
 * AquaBlast: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: a burst of water that wets the ground and stuns what stands in it. The fork also made the target wet, a status this game lacks.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class AquaBlast extends TargetedSpell {

	{
		image = SummonSheet.AQUA_BLAST;
	}

	@Override
	protected void affectTarget(Ballistica bolt, Hero hero) {
		int cell = bolt.collisionPos;

		Splash.at(cell, 0x00AAFF, 10);

		for (int i : PathFinder.NEIGHBOURS9) {
			int c = cell + i;
			if (c < 0 || c >= Dungeon.level.length()) continue;
			if (i == 0 || Random.Int(5) != 0) {
				Dungeon.level.setCellToWater(false, c);
			}
		}

		Char target = Actor.findChar(cell);
		if (target != null && target != hero) {
			//just enough to skip their current turn
			Buff.affect(target, Paralysis.class, target.cooldown());
		}
		onSpellused();
	}

	@Override
	public int value() {
		return 15 * quantity;
	}

	@Override
	public int energyVal() {
		return 3 * quantity;
	}
}
