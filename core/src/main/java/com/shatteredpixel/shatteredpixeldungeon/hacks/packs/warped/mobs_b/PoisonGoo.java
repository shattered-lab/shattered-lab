/*
 * Shattered Lab, content pack "Warped: monsters II".
 * PoisonGoo: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (it came there from Sprouted Pixel Dungeon).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a fast, poisonous goo that bites, runs off trailing webs, heals in water and splits when hit
public class PoisonGoo extends Mob {

	private static final float SPLIT_DELAY = 1f;
	//how many times a goo may split from a goo that split (the source only split while a Goo boss lived)
	private static final int MAX_GENERATION = 2;

	private int gooGeneration = 0;

	private static final String GOO_GENERATION = "goo_generation";

	{
		spriteClass = BSprites.PoisonGoo.class;

		HP = HT = 50;
		defenseSkill = 12;
		baseSpeed = 2f;

		EXP = 10;

		loot = PotionOfHealing.class;
		lootChance = 1f;

		FLEEING = new Fleeing();

		immunities.add( Roots.class );
		immunities.add( ToxicGas.class );

	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( GOO_GENERATION, gooGeneration );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		gooGeneration = bundle.getInt( GOO_GENERATION );
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		//it turns back on a victim that is not poisoned yet
		if (state == FLEEING && buff( Terror.class ) == null && enemy != null
				&& enemySeen && enemy.buff( Poison.class ) == null) {
			state = HUNTING;
		}
		if (Dungeon.level.water[pos] && HP < HT) {
			sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
			HP++;
		} else if (Dungeon.level.water[pos] && HP == HT && HT < 100) {
			sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
			HT += 5;
			HP = HT;
		}
		return result;
	}

	@Override
	public void move( int step, boolean travelling ) {
		if (state == FLEEING) {
			GameScene.add( Blob.seed( pos, Random.IntRange( 7, 9 ), Web.class ) );
		}
		super.move( step, travelling );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 10 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 5;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		Buff.affect( enemy, Poison.class ).set( Random.IntRange( 7, 10 ) );
		state = FLEEING;
		return damage;
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		if (gooGeneration < MAX_GENERATION && HP >= damage + 2 && com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedGooLevel.poisonGooCanSplit()) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS4) {
				if (Dungeon.level.passable[pos + n] && Actor.findChar( pos + n ) == null) {
					candidates.add( pos + n );
				}
			}

			if (!candidates.isEmpty()) {
				PoisonGoo clone = split();
				clone.HP = (HP - damage) / 2;
				clone.pos = Random.element( candidates );
				clone.state = clone.HUNTING;

				if (Dungeon.level.map[clone.pos] == Terrain.DOOR) {
					Door.enter( clone.pos );
				}

				GameScene.add( clone, SPLIT_DELAY );
				Actor.addDelayed( new Pushing( clone, pos, clone.pos ), -1 );

				HP -= clone.HP;
				GLog.w( Messages.get( this, "split" ) );
			}
		}
		return super.defenseProc( enemy, damage );
	}

	private PoisonGoo split() {
		PoisonGoo clone = new PoisonGoo();
		clone.gooGeneration = gooGeneration + 1;
		clone.lootChance = 0;
		if (buff( Burning.class ) != null) {
			Buff.affect( clone, Burning.class ).reignite( clone );
		}
		if (buff( Poison.class ) != null) {
			Buff.affect( clone, Poison.class ).set( 2 );
		}
		return clone;
	}

	@Override
	public void notice() {
		super.notice();
		yell( Messages.get( this, "notice" ) );
	}

	@Override
	public void die( Object cause ) {
		if (gooGeneration > 0) lootChance = 0;
		super.die( cause );
		yell( Messages.get( this, "dies" ) );
	}

	private class Fleeing extends Mob.Fleeing {
		@Override
		protected void nowhereToRun() {
			if (buff( Terror.class ) == null) {
				state = HUNTING;
			} else {
				super.nowhereToRun();
			}
		}
	}
}
