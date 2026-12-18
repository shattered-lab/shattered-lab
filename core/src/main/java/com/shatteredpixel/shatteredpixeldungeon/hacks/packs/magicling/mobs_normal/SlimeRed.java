/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * SlimeRed: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.watabou.utils.Random;

//"Blood Red Slime" (Slime_Red): an acidic slime whose hits can make you bleed
public class SlimeRed extends Slime {

	{
		spriteClass = NormalSprites.SlimeRedSprite.class;

		HP = HT = 20;
		maxLvl = 4;

		loot = PotionOfHealing.class;
		lootChance = 0.15f;

		properties.add( Property.ACIDIC );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (Random.Int( 7 ) < 4) {
			Buff.affect( enemy, Bleeding.class ).set( damage / 3f );
		}
		return super.attackProc( enemy, damage );
	}

	//a fixed drop chance, not the vanilla slime's weapon drop
	@Override
	public float lootChance() {
		return lootChance;
	}

	@Override
	public com.shatteredpixel.shatteredpixeldungeon.items.Item createLoot() {
		return new PotionOfHealing();
	}
}
