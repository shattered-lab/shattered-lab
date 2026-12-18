/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * BloodsSwarm: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

import java.util.ArrayList;

//rare variant of the blood fly (RedSwarm): a swarm of them huddled together. Every time it takes damage a
//blood fly splits off into a free cell next to it, taking 35% of the swarm's remaining health (at least 10).
public class BloodsSwarm extends Mob {

	public static final float SPLIT_SHARE = 0.35f;
	public static final int MIN_SPLIT_HP = 10;

	{
		spriteClass = RareSprites.BloodSwarmSprite.class;

		HP = HT = 80;
		defenseSkill = 15;

		EXP = 15;
		maxLvl = 18;

		flying = true;

		//the fork drops its own "liquid flame X" potion
		loot = PotionOfLiquidFlame.class;
		lootChance = 1f;

		properties.add( Property.UNDEAD );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 5, 10 );
	}

	@Override
	public void damage( int dmg, Object src ) {
		//as in the fork every hit splits off a fly, even one its armor fully blocks (not once it is dead)
		if (isAlive() && Dungeon.level != null) {
			split( dmg );
		}
		super.damage( dmg, src );
	}

	private void split( int dmg ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		int[] neighbours = {pos + 1, pos - 1, pos + Dungeon.level.width(), pos - Dungeon.level.width()};
		for (int n : neighbours) {
			if (!Dungeon.level.solid[n]
					&& Actor.findChar( n ) == null
					&& (Dungeon.level.passable[n] || Dungeon.level.avoid[n])
					&& (!properties().contains( Property.LARGE ) || Dungeon.level.openSpace[n])) {
				candidates.add( n );
			}
		}
		if (candidates.isEmpty()) return;

		RedSwarm fly = RedSwarm.splitFrom( this );
		fly.pos = Random.element( candidates );
		fly.state = fly.HUNTING;
		GameScene.add( fly, RedSwarm.SPLIT_DELAY ); //before the HP is set, as ascension changes it on add

		int splitHP = Math.max( MIN_SPLIT_HP, (int) ((HP - dmg) * SPLIT_SHARE) );
		fly.HP = splitHP;
		Actor.add( new Pushing( fly, pos, fly.pos ) );
		Dungeon.level.occupyCell( fly );

		HP = Math.max( 1, HP - splitHP );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}
}
