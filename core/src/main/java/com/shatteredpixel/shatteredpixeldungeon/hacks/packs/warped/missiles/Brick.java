/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * Brick: from Warped Pixel Dungeon (GabriWar, GPLv3).
 * Tier 1; stuns now and then and, rarely, bursts into gold.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.watabou.utils.Random;

public class Brick extends MissileWeapon {

	{
		image = MissileSheet.BRICK;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1.1f;

		tier = 1;
		baseUses = 5;
		sticky = false;
	}

	@Override
	public int min(int lvl) {
		return  4 * tier +  //4 base, up from 2, brick hits are very consistent
				lvl;        //scaling unchanged
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//40% chance to briefly stun the target
		if (Random.Int(5) < 2) {
			Buff.prolong(defender, Paralysis.class, 2f);
		}
		//1/80 chance to shatter, spilling the mason's hidden coin stash
		if (Random.Int(80) == 0) {
			Dungeon.level.drop(new Gold(Random.IntRange(30, 100)), defender.pos).sprite.drop();
			durability = 0;
			parent = null;
		}
		return super.proc(attacker, defender, damage);
	}
}
