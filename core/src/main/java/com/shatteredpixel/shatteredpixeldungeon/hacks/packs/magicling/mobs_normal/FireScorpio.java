/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * FireScorpio: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

//"Fire Scorpio" (Fire_Scorpio): a scorpion that lobs fire and may set you alight
public class FireScorpio extends Scorpio {

	{
		spriteClass = NormalSprites.FireScorpioSprite.class;

		HP = HT = 50;
		defenseSkill = 24;
		viewDistance = Light.DISTANCE;

		EXP = 14;
		maxLvl = 27;

		loot = Generator.Category.FOOD;
		lootChance = 0.8f;

		properties.add( Property.MINIBOSS );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 2, 5 ) > 3) {
			Buff.affect( enemy, Burning.class ).reignite( enemy, 4f );
			spend( 3f );
		}
		return damage;
	}

	@Override
	public Item createLoot() {
		return Generator.randomUsingDefaults( (Generator.Category) loot );
	}
}
