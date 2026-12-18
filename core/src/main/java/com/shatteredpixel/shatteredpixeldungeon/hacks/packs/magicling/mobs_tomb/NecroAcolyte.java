/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * NecroAcolyte: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A young necromancer. Its touch only hexes and weakens (no damage). When it sees its enemy and has no wisp,
 * it calls one (WispDead) next to the enemy, then waits 20 turns before it can call another: never more than
 * MAX_WISPS at a time (the fork's own rule). Its wisps die with it.
 * As in the fork, it sets no experience value of its own (a monster's default, 1), and its wisps are
 * ordinary wisps: they come asleep, and give experience and loot.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class NecroAcolyte extends TombMob implements TombMob.Necro {

	{
		spriteClass = TombSprites.NecroAcolyteSprite.class;

		HP = HT = 55;
		defenseSkill = 18;

		properties.add( Property.UNDEAD );

		HUNTING = new Hunting();
	}

	public static final int MAX_WISPS = 1;
	public static final int COOLDOWN = 20;

	public boolean summoning = false;
	public int summoningPos = -1;
	public int summonCooldown = 0;

	@Override
	public int damageRoll() {
		return 0;
	}

	@Override
	public int attackSkill( Char target ) {
		return 22;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 3 );
	}

	@Override
	protected boolean act() {
		if (summoning && state != HUNTING){
			summoning = false;
			if (sprite instanceof TombSprites.SummonerSprite) ((TombSprites.SummonerSprite)sprite).cancelSummoning();
		}
		if (summonCooldown > 0) summonCooldown--;
		return super.act();
	}

	//a lesser hex instead of a blow
	@Override
	public int attackProc( Char target, int damage ) {
		Buff.affect( target, Weakness.class, 5f );
		Buff.affect( target, Hex.class, 5f );
		if (target.sprite != null) target.sprite.burst( 0x662266, 10 );
		return 0;
	}

	public int wisps(){
		return minions().size();
	}

	public void summonMinion(){
		int cell = Summoning.clear( this, summoningPos );
		if (cell == Summoning.WAIT){
			spend( TICK );
			return;
		}
		summoning = false;
		if (sprite instanceof TombSprites.SummonerSprite) ((TombSprites.SummonerSprite)sprite).finishSummoning();
		if (cell == Summoning.CANCEL){
			spend( TICK );
			return;
		}

		WispDead wisp = new WispDead();
		wisp.pos = cell;
		bind( wisp, true );
		GameScene.add( wisp );
		Dungeon.level.occupyCell( wisp );

		//as in the fork, the call itself takes no time
		summonCooldown = COOLDOWN;
	}

	@Override
	public void die( Object cause ) {
		killMinions();
		super.die( cause );
	}

	private static final String SUMMONING = "summoning";
	private static final String SUMMON_POS = "summoning_pos";
	private static final String COOLDOWN_KEY = "summon_cd";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SUMMONING, summoning );
		bundle.put( SUMMON_POS, summoningPos );
		bundle.put( COOLDOWN_KEY, summonCooldown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		summoning = bundle.getBoolean( SUMMONING );
		summoningPos = bundle.getInt( SUMMON_POS );
		summonCooldown = bundle.getInt( COOLDOWN_KEY );
		if (summoningPos < 0) summoning = false;
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			if (enemySeen) target = enemy.pos;

			if (summoning){
				summonMinion();
				return true;
			}

			if (enemySeen && summonCooldown <= 0 && wisps() < MAX_WISPS){
				summoningPos = Summoning.pickCell( NecroAcolyte.this, enemy );
				if (summoningPos != -1){
					summoning = true;
					sprite.zap( summoningPos );
				}
				spend( TICK );
				return true;
			}

			return super.act( enemyInFOV, justAlerted );
		}
	}

	//its wisp: dies with the acolyte, does not burn
	public static class WispDead extends Wisp {
		{
			spriteClass = TombSprites.WispDeadSprite.class;

			immunities.add( Burning.class );
			properties.add( Property.INORGANIC );
		}
	}
}
