/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * SlimeAzure: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//"Azure Slime" (Slime_Sn): a slime whose hits can degrade the hero's gear.
public class SlimeAzure extends Slime {

	{
		spriteClass = GoldSprites.SlimeAzureSprite.class;

		HP = HT = 18;
		defenseSkill = 5;

		EXP = 4;
		maxLvl = 11;

		lootChance = 0.5f; //by default, see lootChance()
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (Random.Int( 2 ) == 0) {
			Buff.prolong( enemy, Degrade.class, Degrade.DURATION );
			Sample.INSTANCE.play( Assets.Sounds.DEGRADE );
		}
		return super.attackProc( enemy, damage );
	}
}
