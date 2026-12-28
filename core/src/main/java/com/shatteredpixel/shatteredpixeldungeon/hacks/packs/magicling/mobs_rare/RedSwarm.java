/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * RedSwarm: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//"blood fly": a big red fly of the caves that spits fire bolts from afar (slowly) and bites hard. The blood
//fly swarm (BloodsSwarm) splits into these; such flies give no experience or loot and gather back around
//their swarm while they have no enemy in sight.
public class RedSwarm extends Mob {

	private static final float TIME_TO_ZAP = 3f;
	public static final float SPLIT_DELAY = 1f;

	{
		spriteClass = RareSprites.RedSwarmSprite.class;

		HP = HT = 32;
		defenseSkill = 4;

		EXP = 15;
		maxLvl = 18;

		flying = true;

		loot = Generator.Category.POTION;
		lootChance = 0.1f;

		WANDERING = new Wandering();

		properties.add( Property.UNDEAD );
	}

	//split off a blood fly swarm
	public boolean spawnBloods = false;

	//a fly that split off a swarm: as in the fork it carries none of the swarm's buffs, and with no level to
	//grow out of it gives no experience and drops nothing
	public static RedSwarm splitFrom( Mob swarm ) {
		RedSwarm fly = new RedSwarm();
		fly.spawnBloods = true;
		fly.maxLvl = -1;
		return fly;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 12 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 6;
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 1, 4 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )) {
			return super.doAttack( enemy );
		} else if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos );
			return false;
		} else {
			zap();
			return true;
		}
	}

	//used so resistances can differentiate between melee and magical attacks
	public static class FireBolt {}

	private void zap() {
		spend( TIME_TO_ZAP );
		Char enemy = this.enemy;
		if (enemy == null) return;

		if (hit( this, enemy, true )) {
			if (Party.isHero(enemy) && Random.Int( 2 ) == 0) {
				Buff.affect( enemy, Burning.class ).reignite( enemy );
				Sample.INSTANCE.play( Assets.Sounds.DEBUFF );
			}
			enemy.damage( Random.NormalIntRange( 6, 7 ), new FireBolt() );
			if (Party.isHero(enemy) && !enemy.isAlive()) {
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "fire_kill" ) );
			}
		} else if (enemy.sprite != null) {
			enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}

	//its potions follow the fork: often healing, sharing the dwarf warlocks' healing count (none after 8)
	@Override
	public Item createLoot() {
		if (Random.Int( 2 ) == 0 && Random.Int( 8 ) > Dungeon.LimitedDrops.WARLOCK_HP.count) {
			//the fork calls WARLOCK_HP.drop(), which sets the warlocks' count back to 1; counted up as they do
			Dungeon.LimitedDrops.WARLOCK_HP.count++;
			return new PotionOfHealing();
		} else {
			Item i = Generator.random( Generator.Category.POTION );
			int healingTried = 0;
			while (i instanceof PotionOfHealing) {
				healingTried++;
				i = Generator.random( Generator.Category.POTION );
			}

			//return the attempted healing potion drops to the pool
			if (healingTried > 0) {
				for (int j = 0; j < Generator.Category.POTION.classes.length; j++) {
					if (Generator.Category.POTION.classes[j] == PotionOfHealing.class) {
						Generator.Category.POTION.probs[j] += healingTried;
					}
				}
			}

			return i;
		}
	}

	//it goes for any enemy it sees at once; flies of a swarm drift back to the nearest swarm within 5 cells
	private class Wandering extends Mob.Wandering {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV) {
				enemySeen = true;
				alerted = true;
				state = HUNTING;
				target = enemy.pos;
			} else if (spawnBloods) {
				enemySeen = false;

				int oldPos = pos;
				int minDistance = 5;
				int nearestPos = -1;

				for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
					if (mob instanceof BloodsSwarm) {
						int distance = Dungeon.level.distance( pos, mob.pos );
						if (distance < minDistance) {
							minDistance = distance;
							nearestPos = mob.pos;
						}
					}
				}

				if (nearestPos != -1) {
					target = nearestPos;
				}

				if (getCloser( target )) {
					spend( 1 / speed() );
					return moveSprite( oldPos, pos );
				} else {
					spend( TICK );
				}
			} else {
				return super.act( false, justAlerted );
			}

			return true;
		}
	}

	private static final String SPAWN_BLOODS = "spawnBloods";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SPAWN_BLOODS, spawnBloods );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		spawnBloods = bundle.getBoolean( SPAWN_BLOODS );
	}
}
