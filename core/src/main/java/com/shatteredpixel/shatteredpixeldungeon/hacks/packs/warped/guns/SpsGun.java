/*
 * Shattered Lab, content pack "Warped: SPS guns".
 * SpsGun: what the three guns that Warped Pixel Dungeon (GabriWar, GPLv3) ported from SPS-PD (hmdzl001)
 * share, on the Gun of the Re-ARranged firearms pack: its magazine, reload from the bullets in the pack,
 * shots, modifications and the Duelist's quick reload. In Warped they were weapons of their own with a
 * "charge" counter and the global bullet count.
 * - tier 1 (10 strength), like the SPS originals;
 * - a blow with the gun itself does no damage, as in SPS;
 * - a reload takes half a turn per missing round, rounded down;
 * - the shot flies on past the cell it is aimed at, until it meets someone or a wall.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.guns;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

public abstract class SpsGun extends Gun {

	{
		tier = 1;
		round = 0;

		unique = true;
		bones = false;
	}

	@Override
	public int min(int lvl) {
		return 0;
	}

	@Override
	public int max(int lvl) {
		return 0;
	}

	@Override
	public float reloadTime(Char user) {
		return Math.max(0, magazineMod.reloadTimeFactor((maxRound() - round) / 2));
	}

	//a blow with the gun knocks the enemy back a tile
	protected void knockBack(Char attacker, Char defender) {
		int opposite = defender.pos + (defender.pos - attacker.pos);
		Ballistica trajectory = new Ballistica(defender.pos, opposite, Ballistica.MAGIC_BOLT);
		WandOfBlastWave.throwChar(defender, trajectory, 1, true, true, this);
	}

	public class SpsShot extends Bullet {

		@Override
		public int throwPos(Hero user, int dst) {
			return new Ballistica(user.pos, dst, Ballistica.MAGIC_BOLT).collisionPos;
		}
	}

	//SPS shots broke the target's armor; Warped made them leave it vulnerable for 5 turns
	public class VulnerableShot extends SpsShot {

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			Buff.prolong(defender, Vulnerable.class, 5f);
			return super.proc(attacker, defender, damage);
		}
	}
}
