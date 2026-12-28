/*
 * Shattered Lab, content pack "Magic Ling: rare monsters".
 * DM111: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_rare;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//rare variant of the DM-100: heavier and slow. Its charged discharge paralyses for 3 turns, then it needs
//2 to 8 turns to charge again (it can still fight up close meanwhile).
public class DM111 extends Mob {

	private static final float TIME_TO_ZAP = 2f;
	public static final float PARALYSIS = 3f;

	public int attackCooldown;

	{
		spriteClass = RareSprites.DM111Sprite.class;

		HP = HT = 35;
		defenseSkill = 8;

		EXP = 7;
		maxLvl = 13;

		baseSpeed = 0.5f;

		loot = ScrollOfRecharging.class;
		lootChance = 0.25f;

		properties.add( Property.ELECTRIC );
		properties.add( Property.INORGANIC );
	}

	//as in the fork, it shuts down while it recharges: it doesn't move or fight until the charge is back
	@Override
	protected boolean act() {
		if (attackCooldown > 0) {
			attackCooldown--;
			spend( TICK );
			return true;
		}
		return super.act();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 4, 10 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 11;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 6 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		if (attackCooldown <= 0) {
			return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
		} else {
			return super.canAttack( enemy );
		}
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )
				|| new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos != enemy.pos) {
			return super.doAttack( enemy );
		}

		spend( TIME_TO_ZAP );
		discharge( enemy );

		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos );
			return false;
		} else {
			return true;
		}
	}

	//the charged bolt: damage, paralysis and the recharge time when it hits
	void discharge( Char enemy ) {
		Invisibility.dispel( this );
		if (hit( this, enemy, true )) {
			int dmg = Random.NormalIntRange( 5, 13 );
			dmg = Math.round( dmg * AscensionChallenge.statModifier( this ) );
			enemy.damage( dmg, new DM100.LightningBolt() );

			//not on a dead target: paralysis would freeze its dying sprite in place
			if (enemy.isAlive()) {
				Buff.affect( enemy, Paralysis.class, PARALYSIS );
			}
			attackCooldown = Random.Int( 2, 9 );

			if (enemy.sprite != null && enemy.sprite.visible) {
				enemy.sprite.centerEmitter().burst( SparkParticle.FACTORY, 3 );
				enemy.sprite.flash();
			}

			if (Party.isHero(enemy)) {
				PixelScene.shake( 2, 0.3f );
				if (!enemy.isAlive()) {
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail( this );
					GLog.n( Messages.get( this, "zap_kill" ) );
				}
			}
		} else if (enemy.sprite != null) {
			enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}
	}

	private static final String ATTACK_COOLDOWN = "attack_cooldown";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ATTACK_COOLDOWN, attackCooldown );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		attackCooldown = bundle.getInt( ATTACK_COOLDOWN );
	}
}
