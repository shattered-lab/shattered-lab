/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * SlimeGreen: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.watabou.utils.Random;

//"Green Slime" (Slime_Qs): a slime whose hits can root. Shares the damage cap and loot of the vanilla slime.
public class SlimeGreen extends Slime {

	{
		spriteClass = GoldSprites.SlimeGreenSprite.class;

		HP = HT = 16;
		defenseSkill = 5;

		EXP = 4;
		maxLvl = 9;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (Random.Int( 2 ) == 0) {
			Buff.affect( enemy, Roots.class, 3f );
		}
		return super.attackProc( enemy, damage );
	}
}
