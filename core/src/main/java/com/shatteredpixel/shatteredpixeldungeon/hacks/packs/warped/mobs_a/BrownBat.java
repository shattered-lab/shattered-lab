/*
 * Shattered Lab, content pack "Warped: monsters I".
 * BrownBat: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class BrownBat extends Mob {

	{
		spriteClass = MobsASprites.BrownBatSprite.class;

		HP = HT = 4;
		defenseSkill = 1;
		baseSpeed = 2f;

		EXP = 1;
		maxLvl = 15;

		flying = true;

		loot = MysteryMeat.class;
		lootChance = 0.05f / 4f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 4 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 5 + Dungeon.scalingDepth();
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 1 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 10 ) == 0) {
			Buff.prolong( enemy, Blindness.class, Random.IntRange( 3, 9 ) );
			if (Party.isHero(enemy)) {
				GLog.w( Messages.get( this, "blind" ) );
				Dungeon.observe();
			}
			state = FLEEING;
		}
		return damage;
	}

	@Override
	public void die( Object cause ) {
		if (Random.Int( 5 ) == 0 && enemy != null) {
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (mob != this && mob.alignment == alignment && Random.Int( 2 ) == 0) {
					mob.beckon( enemy.pos );
				}
			}
			GLog.w( Messages.get( this, "shriek" ) );
		}
		super.die( cause );
	}
}
