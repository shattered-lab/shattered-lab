/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * SkeletonDemon: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A bone fiend pieced together by a necromancer. Each blow knocks off a bone shard (SmallSkeletonDemon) with
 * 25-50% of the health it has left. The fork has no limit on shards; here at most MAX_SHARDS of one fiend
 * live at a time, more than a fight normally makes, so a very weak hitter can't fill the floor with them.
 * Its drops follow the fork: mystery meat, or 1 time in 5 the drop of another tomb monster. Its healing
 * potions share the tomb worm's run counter (TombDrops).
 * Left out: the fork's "generation" mark, which only took a fiend's experience away after it had split
 * and the game was saved and loaded.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SkeletonDemon extends TombMob {

	{
		spriteClass = TombSprites.SkeletonDemonSprite.class;

		HP = HT = 75;
		defenseSkill = 10;
		EXP = 10;
		maxLvl = 18;

		loot = MysteryMeat.class;
		lootChance = 0.2f;

		properties.add( Property.UNDEAD );
	}

	public static final int MAX_SHARDS = 8;
	private static final float SPLIT_DELAY = 1f;

	@Override
	public float lootChance() {
		return super.lootChance() * ((7f - TombDrops.get().wormHealing) / 7f);
	}

	//1 in 5: the drop of a grave rat or a tomb worm (healing) or a wisp (liquid flame), as the fork rolls it
	@Override
	public Item createLoot() {
		if (Random.Float() >= 0.2f) return super.createLoot();
		ArrayList<Integer> pool = new ArrayList<>();
		pool.add( 0 );
		if (TombDrops.get().wormHealing < 7) pool.add( 1 );
		pool.add( 2 );
		if (Random.element( pool ) < 2){
			TombDrops.get().wormHealing++;
			return new PotionOfHealing();
		}
		return new PotionOfLiquidFlame();
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		if (HP >= damage + 2 && minions().size() < MAX_SHARDS){
			ArrayList<Integer> cells = new ArrayList<>();
			int w = Dungeon.level.width();
			for (int n : new int[]{ pos + 1, pos - 1, pos + w, pos - w }){
				if (!Dungeon.level.solid[n] && Actor.findChar( n ) == null
						&& (Dungeon.level.passable[n] || Dungeon.level.avoid[n])
						&& (!Char.hasProp( this, Property.LARGE ) || Dungeon.level.openSpace[n])){
					cells.add( n );
				}
			}
			int hp = Math.round( (HP - damage) * Random.Float( 0.25f, 0.50f ) );
			if (!cells.isEmpty() && hp > 0){
				SmallSkeletonDemon shard = new SmallSkeletonDemon();
				int cell = Random.element( cells );
				shard.pos = cell;
				shard.state = shard.HUNTING;
				shard.HP = shard.HT = hp;
				bind( shard, false );
				if (buff( Poison.class ) != null) Buff.affect( shard, Poison.class ).set( 2 );

				GameScene.add( shard, SPLIT_DELAY );
				Actor.add( new Pushing( shard, pos, cell ) );
				Dungeon.level.occupyCell( shard );
			}
		}
		return super.defenseProc( enemy, damage );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 5, 20 );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}
}
