/*
 * Shattered Lab, content pack "Summoning: monsters".
 * WardingWraith: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.mobs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//A spirit left by a dwarf guard. It does nothing until it is hurt, then fires fast dark bolts, and fades
//away after its lifespan. A spirit that fades leaves nothing.
public class WardingWraith extends Mob {

	private static final float TIME_TO_ZAP = 0.5f;

	public boolean enraged = false;
	//turns it stays (0: it stays until killed)
	public float lifespan = 0;

	{
		spriteClass = SummoningMobSprites.WardingWraithSprite.class;

		HP = HT = 65;
		defenseSkill = 27;

		EXP = 8;
		maxLvl = 23;

		loot = Generator.Category.SCROLL;
		lootChance = 1f;

		properties.add( Property.INORGANIC );

		immunities.add( Grim.class );
		immunities.add( Terror.class );
		immunities.add( Weakness.class );
		immunities.add( Charm.class );
	}

	@Override
	public int attackSkill( Char target ) {
		return alignment == Alignment.ALLY ? 40 : 30;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 5 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return enraged && new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		boolean visible = fieldOfView[pos] || fieldOfView[enemy.pos];
		if (visible) {
			sprite.zap( enemy.pos );
		} else {
			zap();
		}
		return !visible;
	}

	//used so resistances can differentiate between melee and magical attacks
	public static class DarkBolt {}

	private void zap() {
		spend( TIME_TO_ZAP );
		Invisibility.dispel( this );
		Char enemy = this.enemy;
		if (hit( this, enemy, true )) {
			int dmg = alignment == Alignment.ALLY ? Random.Int( 15, 20 ) : Random.Int( 11, 16 );
			enemy.damage( dmg, new DarkBolt() );
			if (!enemy.isAlive() && Party.isHero(enemy)) {
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "bolt_kill" ) );
			}
		} else {
			enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}

	@Override
	public boolean reset() {
		state = WANDERING;
		return true;
	}

	//until it is hurt it has no enemy
	@Override
	protected Char chooseEnemy() {
		if (alignment == Alignment.ALLY || enraged) {
			return super.chooseEnemy();
		}
		return null;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!enraged) {
			enraged = true;
			Sample.INSTANCE.play( Assets.Sounds.DEGRADE );
			if (Dungeon.level.heroFOV[pos]) {
				sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "enraged" ) );
			}
		}
		Sample.INSTANCE.play( Assets.Sounds.GHOST );
		super.damage( dmg, src );
	}

	@Override
	public void die( Object cause ) {
		//a spirit that fades away gives nothing
		if (cause == null) EXP = 0;
		super.die( cause );
	}

	@Override
	public Item createLoot() {
		return EXP != 0 ? super.createLoot() : null;
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		if (lifespan > 0 && isAlive()) {
			lifespan -= 1f;
			if (lifespan <= 0) die( null );
		}
		return result;
	}

	private static final String ENRAGED = "enraged";
	private static final String LIFESPAN = "lifespan";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ENRAGED, enraged );
		bundle.put( LIFESPAN, lifespan );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		enraged = bundle.getBoolean( ENRAGED );
		lifespan = bundle.getFloat( LIFESPAN );
	}
}
