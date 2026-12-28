/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * Gorgon: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Her gaze turns you to stone, a little with every hit. At 100% you are petrified for good.
public class Gorgon extends Mob {

	{
		spriteClass = GoldSprites.GorgonSprite.class;

		HP = HT = 120;
		defenseSkill = 22;

		EXP = 13;
		maxLvl = 27;

		properties.add( Property.DEMONIC );

		loot = new PotionOfCleansing();
		lootChance = 0.25f;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		Buff.affect( enemy, Petrification.class ).set( Petrification.DURATION );
		return damage;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 40, 65 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 1, 8 );
	}

	@Override
	public void die( Object cause ) {
		boolean wasAlive = isAlive();
		super.die( cause );
		if (wasAlive && Random.Float() < 0.25f) {
			Dungeon.level.drop( new Gold( Random.Int( 400, 601 ) ), pos );
		}
	}

	public static class Petrification extends Buff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		public static final int DURATION = 2;

		private int level;

		private static final String LEVEL = "level";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( LEVEL, level );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			level = bundle.getInt( LEVEL );
		}

		@Override
		public int icon() {
			return BuffIndicator.TERROR;
		}

		@Override
		public String iconTextDisplay() {
			return level + "/100";
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", level );
		}

		public void set( int amount ) {
			level += amount;
		}

		@Override
		public boolean act() {
			if (level >= 100) {
				if (Party.isHero(target)) {
					Dungeon.fail( Gorgon.class );
					GLog.n( Messages.capitalize( Messages.get( this, "ondeath" ) ) );
				}
				target.die( this );
				return true;
			}
			spend( TICK );
			return true;
		}
	}
}
