/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Cannon: fires a shell along a straight line (6 bullets, 3 with the talent at +3). It bursts at the first
 * thing in the way for 40-100 damage (40-150 with the talent at +2). Heavily armored.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

public class Cannon extends Artillery {

	{
		HP = HT = 20;
		spriteClass = BuildingSprites.CannonSprite.class;
		actPriority = HERO_PRIO-1;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(10, 30);
	}

	@Override
	public int bulletReq() {
		return talent(Talent.CANNON) > 2 ? 3 : 6;
	}

	@Override
	protected int minDamage() {
		return 40;
	}

	@Override
	protected int maxDamage() {
		return talent(Talent.CANNON) > 1 ? 150 : 100;
	}

	@Override
	protected int landing(int target) {
		return new Ballistica(pos, target, Ballistica.PROJECTILE).collisionPos;
	}
}
