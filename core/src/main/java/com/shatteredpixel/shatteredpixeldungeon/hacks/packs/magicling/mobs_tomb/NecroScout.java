/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * NecroScout: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A quick undead skirmisher: its blades make the target bleed, and each strike carries it on past the target,
 * up to 2 cells. It may drop a random armor or weapon, rarer with each one scouts have dropped in the run,
 * and no more after 3 (the fork's NSR counter, kept in TombDrops).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

public class NecroScout extends TombMob implements TombMob.Necro {

	{
		spriteClass = TombSprites.NecroScoutSprite.class;

		HP = HT = 45;
		defenseSkill = 25;
		EXP = 9;
		maxLvl = 17;
		baseSpeed = 1.5f;

		properties.add( Property.UNDEAD );

		lootChance = 0.2f;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		Buff.affect( enemy, Bleeding.class ).set( Random.NormalIntRange( 2, 5 ) );

		//dash on through the target
		int beyond = enemy.pos + (enemy.pos - pos);
		Ballistica trajectory = new Ballistica( enemy.pos, beyond, Ballistica.MAGIC_BOLT );
		WandOfBlastWave.throwChar( this, trajectory, 2, false, false, getClass() );

		return super.attackProc( enemy, damage );
	}

	@Override
	public float lootChance() {
		return super.lootChance() * ((3f - TombDrops.get().scoutGear) / 3f);
	}

	@Override
	public Item createLoot() {
		TombDrops.get().scoutGear++;
		return Random.Float() < 0.5f ? Generator.randomArmor() : Generator.randomWeapon();
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 9, 25 );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 3 );
	}
}
