// From Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged and Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

public class Researcher extends Mob {

	{
		spriteClass = ResearcherSprite.class;

		HP = HT = 120;
		defenseSkill = 25;
		viewDistance = Light.DISTANCE;

		EXP = 14;
		maxLvl = 30;

		loot = Generator.Category.POTION;
		lootChance = 0.5f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 30, 50 );
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int(4) == 0) {
			Buff.affect(enemy, Ooze.class).set(Ooze.DURATION);
		}

		return damage;
	}

	@Override
	public Item createLoot() {
		if (Dungeon.level instanceof LabsBossLevel) {
			return null;
		} else {
			return super.createLoot();
		}
	}

	@Override
	public int attackSkill( Char target ) {
		return 40;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange(0, 20);
	}

}
