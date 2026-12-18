/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * IceScorpio: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

//"Ice Scorpio" (Ice_Scorpio): a scorpion that lobs frost and may chill you
public class IceScorpio extends Scorpio {

	{
		spriteClass = NormalSprites.IceScorpioSprite.class;

		HP = HT = 60;
		defenseSkill = 24;
		viewDistance = Light.DISTANCE;

		EXP = 14;
		maxLvl = 27;

		loot = Generator.Category.ARMOR;
		lootChance = 0.5f;

		properties.add( Property.MINIBOSS );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 3, 6 ) > 2) {
			Buff.prolong( enemy, Chill.class, Chill.DURATION );
			spend( 3f );
		}
		return damage;
	}

	@Override
	public Item createLoot() {
		return Generator.randomUsingDefaults( (Generator.Category) loot );
	}
}
