/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Mortar: lobs a bomb over walls and enemies right onto the chosen tile (10 bullets, 5 with the talent at
 * +3) for 20-100 damage (20-150 with the talent at +2).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.watabou.utils.Random;

public class Mortar extends Artillery {

	{
		HP = HT = 20;
		spriteClass = BuildingSprites.MortarSprite.class;
		actPriority = HERO_PRIO+1;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 5);
	}

	@Override
	public int bulletReq() {
		return talent(Talent.MORTAR) > 2 ? 5 : 10;
	}

	@Override
	protected int minDamage() {
		return 20;
	}

	@Override
	protected int maxDamage() {
		return talent(Talent.MORTAR) > 1 ? 150 : 100;
	}

	@Override
	protected int landing(int target) {
		return target;
	}
}
