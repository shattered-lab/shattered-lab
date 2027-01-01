/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * Wisp: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A hard to hit spirit flame that sets its target alight. The fork's phosphorus fire is the game's burning
 * here, and its rare better flame potion drop is the plain one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.watabou.utils.Random;

public class Wisp extends TombMob implements TombMob.Necro {

	{
		spriteClass = TombSprites.WispSprite.class;

		HP = HT = 25;
		defenseSkill = 50;
		EXP = 9;
		maxLvl = 17;

		loot = PotionOfLiquidFlame.class;
		lootChance = 1/7f;

		properties.add( Property.UNDEAD );
		properties.add( Property.INORGANIC );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		Buff.affect( enemy, Burning.class ).reignite( enemy, Random.Int( 2, 6 ) );
		return super.attackProc( enemy, damage );
	}

	@Override
	public int attackSkill( Char target ) {
		return 21;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 15 );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}
}
