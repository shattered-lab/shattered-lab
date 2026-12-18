/*
 * Shattered Lab, content pack "Warped: monsters II".
 * RiftElemental: ported from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.watabou.utils.Random;

//a stronger fire elemental (not in the spawn rotation: it is a duplicate of the vanilla one, just tougher)
public class RiftElemental extends Elemental.FireElemental {

	{
		HP = HT = 83;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 16, 34 );
	}

	@Override
	public float spawningWeight() {
		return 0;
	}
}
