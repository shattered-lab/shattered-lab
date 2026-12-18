/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/GoldThief): the thieves of the gold vault, and the one on City floor 19 that carries the
 * ancient city key (rule "Key carriers"). Each hit on the hero steals some gold (100 to 499, plus 100, as much
 * as the hero has) and the thief runs; hit while running, it spills a coin. Killed, it drops all it stole plus
 * 50 to 100. It grows tougher with every gold thief killed (k): 30 + k HP, armor up to 14 + k.
 * Port notes (fork bugs fixed):
 * - a second theft replaced the first in the loot; now the thief keeps all it stole;
 * - the message named the rolled amount, not what was taken; now it names what was taken;
 * - it stole from a hero with no gold and ran with nothing; now it only steals real gold;
 * - the fork's 3 shurikens were a dead loot field (its createLoot() always gave the gold): none here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class GoldThief extends Mob {

	{
		spriteClass = KeySprites.GoldThief.class;

		HP = HT = 30 + kills();
		defenseSkill = 26;

		EXP = 1;

		lootChance = 1f;

		FLEEING = new Fleeing();
	}

	//the gold it has stolen
	public int goldtodrop = 0;

	static int kills(){
		SproutedState s = SproutedState.peek();
		return s == null ? 0 : s.goldThieves;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 30, 50 );
	}

	@Override
	public float attackDelay() {
		return super.attackDelay() * 0.5f;
	}

	@Override
	public int attackSkill( Char target ) {
		return 32;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 14 + kills() );
	}

	@Override
	public Item createLoot() {
		return new Gold( Random.NormalIntRange( goldtodrop + 50, goldtodrop + 100 ) );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (enemy instanceof Hero && steal( (Hero) enemy )) {
			state = FLEEING;
		}
		return damage;
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		if (state == FLEEING) {
			Dungeon.level.drop( new Gold(), pos ).sprite.drop();
		}
		return super.defenseProc( enemy, damage );
	}

	protected boolean steal( Hero hero ) {
		int roll = Random.Int( 100, 500 );
		int taken = Math.min( roll + 100, Dungeon.gold );
		if (taken <= 0) return false;
		Dungeon.gold -= taken;
		goldtodrop += taken;
		GLog.w( Messages.get( GoldThief.class, "stole", name(), taken ) );
		return true;
	}

	private static final String GOLDTODROP = "goldtodrop";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( GOLDTODROP, goldtodrop );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		goldtodrop = bundle.getInt( GOLDTODROP );
	}

	//cornered, it turns on its pursuer, unless terrified
	private class Fleeing extends Mob.Fleeing {
		@Override
		protected void nowhereToRun() {
			if (buff( Terror.class ) == null && buff( Dread.class ) == null) {
				sprite.showStatus( CharSprite.WARNING, Messages.get( Mob.class, "rage" ) );
				state = HUNTING;
			} else {
				super.nowhereToRun();
			}
		}
	}
}
