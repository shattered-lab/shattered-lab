/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * EmperorAlbino: an albino rat of the king's guard, from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;

public class EmperorAlbino extends Albino {
	{
		double mod = Math.max( 1, Dungeon.scalingDepth() / 5d ) * 2;
		HP = HT = (int) Math.round( HT * mod );
		defenseSkill = (int) Math.round( defenseSkill * mod * 6 );
		EXP = (int) Math.round( EXP * mod );
		maxLvl = 4 + Dungeon.scalingDepth();
		alignment = Alignment.ENEMY;
	}
}
