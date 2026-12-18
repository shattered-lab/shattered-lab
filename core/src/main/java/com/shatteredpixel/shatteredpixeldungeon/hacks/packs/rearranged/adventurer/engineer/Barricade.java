/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Sand barricade: a wall of sandbags that blocks the way. Enemies attack it, but an enemy that sees the
 * hero while going for it turns on the hero instead.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Barricade extends Structure {

	private int maxDr = 5;

	{
		HP = HT = 30;
		spriteClass = BuildingSprites.BarricadeSprite.class;
		actPriority = MOB_PRIO-1;
	}

	@Override
	public void onBuilt() {
		//the talent at +2 makes it sturdier
		boolean strong = talent(Talent.BARRICADE) > 1;
		HP = HT = (strong ? 60 : 30) + Dungeon.depth*5;
		maxDr = strong ? 10 : 5;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, maxDr);
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero != null) {
			for (Char ch : Actor.chars()) {
				if (ch instanceof Mob) {
					Mob enemy = (Mob) ch;
					if (enemy.isTargeting(this)
							&& enemy.fieldOfView != null
							&& enemy.fieldOfView[Dungeon.hero.pos]) {
						enemy.aggro(Dungeon.hero);
					}
				}
			}
		}
		return super.act();
	}

	private static final String MAX_DR = "max_dr";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(MAX_DR, maxDr);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		maxDr = bundle.getInt(MAX_DR);
	}
}
