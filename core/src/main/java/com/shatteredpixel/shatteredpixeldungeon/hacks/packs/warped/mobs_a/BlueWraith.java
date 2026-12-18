/*
 * Shattered Lab, content pack "Warped: monsters I".
 * BlueWraith: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.watabou.utils.Random;

public class BlueWraith extends Mob {

	{
		spriteClass = MobsASprites.BlueWraithSprite.class;

		HP = HT = 195;
		defenseSkill = 24;
		baseSpeed = 4f;

		EXP = 11;

		properties.add( Property.MINIBOSS );

		loot = Dewdrop.class;
		lootChance = 1f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 90 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 46;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 25 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 10 ) == 0) {
			Buff.affect( enemy, Vertigo.class, Vertigo.DURATION );
			Buff.affect( enemy, Terror.class, Terror.DURATION ).object = id();
		}
		return damage;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}
}
