/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * SlimeOrange: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

//"Dusk Slime" (Slime_Orange): an acidic slime whose hits can set you on fire
public class SlimeOrange extends Slime {

	{
		spriteClass = NormalSprites.SlimeOrangeSprite.class;

		HP = HT = 20;
		maxLvl = 10;
		EXP = 5;

		loot = PotionOfLiquidFlame.class;
		lootChance = 0.25f;

		properties.add( Property.ACIDIC );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 11 ) > 7) {
			if (Dungeon.level.flamable[enemy.pos]) {
				GameScene.add( Blob.seed( enemy.pos, 1, Fire.class ) );
			}
			if (enemy.buff( Burning.class ) == null) {
				Buff.affect( enemy, Burning.class ).reignite( enemy );
			}
		}
		return damage;
	}

	@Override
	public float lootChance() {
		return lootChance;
	}

	@Override
	public Item createLoot() {
		return new PotionOfLiquidFlame();
	}
}
