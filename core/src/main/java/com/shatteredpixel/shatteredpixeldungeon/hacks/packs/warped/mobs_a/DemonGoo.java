/*
 * Shattered Lab, content pack "Warped: monsters I".
 * DemonGoo: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//A raging slime that splits when struck and feeds on water
public class DemonGoo extends Mob {

	private static final float SPLIT_DELAY = 1f;

	private int generation = 0;
	private static final String GENERATION = "generation";

	{
		spriteClass = MobsASprites.DemonGooSprite.class;

		HP = HT = 200;
		defenseSkill = 10;
		baseSpeed = 2f;

		EXP = 10;
		maxLvl = 30;

		loot = PotionOfHealing.class;
		lootChance = 1f;

		immunities.add( Roots.class );
		resistances.add( ToxicGas.class );
		resistances.add( Grim.class );
		resistances.add( ScrollOfPsionicBlast.class );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( GENERATION, generation );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		generation = bundle.getInt( GENERATION );
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		if (Dungeon.level.water[pos] && HP < HT) {
			if (sprite != null) sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
			HP++;
		}
		return result;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 30, 60 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 35;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 20 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 3 ) == 0) {
			Buff.affect( enemy, Ooze.class ).set( Ooze.DURATION );
			if (enemy.sprite != null) enemy.sprite.burst( 0x000000, 5 );
		}
		return damage;
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		damage = super.defenseProc( enemy, damage );
		if (HP >= damage + 2) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS4) {
				if (Dungeon.level.passable[pos + n] && Actor.findChar( pos + n ) == null) {
					candidates.add( pos + n );
				}
			}
			if (!candidates.isEmpty()) {
				GLog.n( Messages.get( this, "split" ) );
				DemonGoo clone = split();
				clone.HP = (HP - damage) / 2;
				clone.pos = Random.element( candidates );
				clone.state = clone.HUNTING;
				if (Dungeon.level.map[clone.pos] == Terrain.DOOR) {
					Door.enter( clone.pos );
				}
				GameScene.add( clone, SPLIT_DELAY );
				Actor.addDelayed( new Pushing( clone, pos, clone.pos ), -1 );
				HP -= clone.HP;
			}
		}
		return damage;
	}

	private DemonGoo split() {
		DemonGoo clone = new DemonGoo();
		clone.generation = generation + 1;
		//only the original pays out
		clone.lootChance = 0f;
		clone.EXP = 0;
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
		if (generation == 0) yell( Messages.get( this, "notice" ) );
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		yell( Messages.get( this, "glurp" ) );
	}
}
