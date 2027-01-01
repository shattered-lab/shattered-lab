/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * EmperorRat: a rat of the king's guard, from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;

public class EmperorRat extends Rat {
	{
		double mod = Math.max( 1, Dungeon.scalingDepth() / 5d );
		HP = HT = (int) Math.round( HT * mod );
		defenseSkill = (int) Math.round( defenseSkill * mod * 3 );
		EXP = (int) Math.round( EXP * mod );
		maxLvl = 4 + Dungeon.scalingDepth();
		alignment = Alignment.ENEMY;
	}
}
