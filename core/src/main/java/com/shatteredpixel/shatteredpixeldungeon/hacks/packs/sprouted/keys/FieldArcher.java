/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/npcs/Ghost.GnollArcher): the gnoll archers of the Field. Warped's gnoll archer with what the
 * fork's archer does past depth 26: it moves at half speed, drops 3 forest darts that belong to the Field,
 * gives 1 experience, and its arrows grow with the archers killed (k): 1 + k/10 to 8 + k/5.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.GnollArcher;
import com.watabou.utils.Random;

public class FieldArcher extends GnollArcher {

	{
		baseSpeed = 0.5f;
		EXP = 1;
	}

	@Override
	public int damageRoll() {
		int k = ForestProtector.kills();
		return Random.NormalIntRange( 1 + k / 10, 8 + k / 5 );
	}

	@Override
	public void die( Object cause ) {
		Dungeon.level.drop( new FieldDart().quantity( 3 ), pos ).sprite.drop();
		super.die( cause );
	}
}
