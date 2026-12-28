/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * HighNecromancer: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A master necromancer that never strikes itself. When its enemy is within 4 cells and it has no servant,
 * it raises one next to the enemy, picked by weight from the tomb's soldiers: one servant at a time, as in
 * the fork. While its servant lives, both heal 15 a turn (the fork's "pact of death"); the servant dies
 * with it. As in the fork, a servant is an ordinary monster: it comes asleep, gives experience and loot,
 * and calls its own comrades.
 * It always drops a scroll (any but transmutation, all equally likely): the fork's drop counter started
 * from a run-wide count that nothing raised, so every high necromancer dropped one.
 * Left out: the fork's servant damage buff, which nothing read.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class HighNecromancer extends TombMob {

	{
		spriteClass = TombSprites.HighNecromancerSprite.class;

		HP = HT = 65;
		defenseSkill = 20;
		baseSpeed = 1.5f;
		EXP = 12;
		maxLvl = 22;

		lootChance = 1f;

		properties.add( Property.UNDEAD );

		HUNTING = new Hunting();
	}

	public static final int MAX_MINIONS = 1;
	public static final int PACT_HEAL = 15;
	public static final int RANGE = 4;

	//its servants and their weights
	public static final Class[] POOL = {
			NecroScout.class, NecroArcher.class, NecroGuard.class, SkeletonDemon.class,
			Aggregatus.class, NecroAcolyte.class, NecroCavalry.class };
	private static final float[] WEIGHTS = { 10, 10, 10, 8, 5, 5, 5 };

	public boolean summoning = false;
	public int summoningPos = -1;
	protected boolean firstSummon = true;

	@Override
	protected boolean act() {
		if (summoning && state != HUNTING){
			summoning = false;
			if (sprite instanceof TombSprites.SummonerSprite) ((TombSprites.SummonerSprite)sprite).cancelSummoning();
		}

		//the pact: master and servant heal while both stand
		ArrayList<Mob> mine = minions();
		if (!mine.isEmpty()){
			heal( this, PACT_HEAL );
			for (Mob m : mine) heal( m, PACT_HEAL );
		}
		return super.act();
	}

	private static void heal( Char ch, int amount ){
		ch.HP = Math.min( ch.HP + amount, ch.HT );
		if (ch.sprite != null && ch.sprite.visible){
			ch.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.HEALING );
		}
	}

	@Override
	public void aggro( Char ch ) {
		super.aggro( ch );
		for (Mob m : minions()) m.aggro( ch );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return false;
	}

	public static TombMob pickServant(){
		return (TombMob)Reflection.newInstance( POOL[Random.chances( WEIGHTS )] );
	}

	public void summonMinion(){
		int cell = Summoning.clear( this, summoningPos );
		if (cell == Summoning.WAIT){
			spend( TICK );
			return;
		}
		if (cell == Summoning.CANCEL){
			summoning = false;
			if (sprite instanceof TombSprites.SummonerSprite) ((TombSprites.SummonerSprite)sprite).finishSummoning();
			spend( TICK );
			return;
		}
		summoning = firstSummon = false;

		TombMob m = pickServant();
		m.pos = cell;
		bind( m, true );
		GameScene.add( m );
		Dungeon.level.occupyCell( m );
		if (sprite instanceof TombSprites.SummonerSprite) ((TombSprites.SummonerSprite)sprite).finishSummoning();
		//as in the fork, the raising itself takes no time
	}

	@Override
	public void die( Object cause ) {
		killMinions();
		super.die( cause );
	}

	//any scroll but transmutation, all equally likely (as in the fork)
	@Override
	public Item createLoot() {
		ArrayList<Class<?>> pool = new ArrayList<>();
		for (Class<?> c : Generator.Category.SCROLL.classes){
			if (c != ScrollOfTransmutation.class) pool.add( c );
		}
		return pool.isEmpty() ? null : (Item)Reflection.newInstance( Random.element( pool ) );
	}

	private static final String SUMMONING = "summoning";
	private static final String FIRST_SUMMON = "first_summon";
	private static final String SUMMONING_POS = "summoning_pos";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SUMMONING, summoning );
		bundle.put( FIRST_SUMMON, firstSummon );
		bundle.put( SUMMONING_POS, summoningPos );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		summoning = bundle.getBoolean( SUMMONING );
		firstSummon = bundle.getBoolean( FIRST_SUMMON );
		summoningPos = bundle.getInt( SUMMONING_POS );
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

			if (enemySeen && Dungeon.level.distance( pos, enemy.pos ) <= RANGE && minions().size() < MAX_MINIONS){
				summoningPos = Summoning.pickCell( HighNecromancer.this, enemy );
				if (summoningPos != -1){
					summoning = true;
					sprite.zap( summoningPos );
					if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[summoningPos]) Party.interruptAll();
					spend( firstSummon ? TICK : 2 * TICK );
				} else {
					spend( TICK );
				}
				return true;
			}

			return super.act( enemyInFOV, justAlerted );
		}
	}
}
