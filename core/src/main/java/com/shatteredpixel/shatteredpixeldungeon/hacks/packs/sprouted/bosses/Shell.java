/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/Shell.java): the lightning shell of the Crab King's lair. It never moves or attacks and
 * shrugs off every effect. Hits on the hermit crabs charge it (LairHermitCrab). Each turn, when
 * Random.Int(charge) > 20, it zaps everything alive that is not next to it: the monsters for 1, the hero for
 * a quarter to a half of the charge, which the charge loses; standing in water takes half again as much. A
 * hit on the shell zaps everything next to it first: the hero for one to two times the charge, which then
 * loses 1. Its charge feeds the Crab King.
 * Port notes:
 * - the fork kept the charge in the run (Dungeon.shellCharge, 20 at the start, 0 once a shell died); here each
 *   shell keeps its own, starting at the fork's 20;
 * - the fork made the damage to monsters in water grow with every one zapped (the 1.5 times stacked); here each
 *   takes 1, or 1.5 rounded down in water, as meant;
 * - the fork's ranged attack could never happen (the shell is passive) and is left out;
 * - Without the dew pack, the shell drops a plain dewdrop instead of a red one.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.KeyHooks;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Shell extends Mob {

	//Dungeon.shellCharge of the fork, as a new run had it
	public static final int START_CHARGE = 20;

	{
		spriteClass = BossSprites.Shell.class;

		HP = HT = 600;
		defenseSkill = 0;

		EXP = 25;

		alignment = Alignment.NEUTRAL;
		state = PASSIVE;

		lootChance = 1f;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.ELECTRIC );

		resistances.add( Grim.class );
		resistances.add( ScrollOfPsionicBlast.class );

		immunities.add( ToxicGas.class );
		immunities.add( Terror.class );
	}

	public int charge = START_CHARGE;

	//the living shell of the level, or null
	public static Shell find() {
		if (Dungeon.level == null) return null;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof Shell && mob.isAlive()) return (Shell) mob;
		}
		return null;
	}

	@Override
	public Item createLoot() {
		Item red = KeyHooks.later( "dew.RedDewdrop" );
		return red != null ? red : new Dewdrop();
	}

	@Override
	public void beckon( int cell ) {
		//does nothing
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public int damageRoll() {
		return 0;
	}

	@Override
	public int attackSkill( Char target ) {
		return 100;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (charge > 0) zapAround( 1 );
		super.damage( dmg, src );
	}

	@Override
	protected boolean act() {
		if (Random.Int( charge ) > 20 && Dungeon.hero().isAlive()) {
			zapAll( 1 );
		}
		return super.act();
	}

	//everything alive not next to the shell
	public void zapAll( int dmg ) {
		yell( Messages.get( Shell.class, "zap" ) );

		int mobDmg = Random.Int( 1, 2 + Math.round( dmg / 4 ) );

		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob != this && Dungeon.level.distance( pos, mob.pos ) > 1 && mob.isAlive()) {
				int d = mobDmg;
				if (Dungeon.level.water[mob.pos] && !mob.flying) {
					d = (int) (d * 1.5f);
				}
				strike( mob, d );
			}
		}

		for (Hero hero : Party.standing()) {
			if (Dungeon.level.distance( pos, hero.pos ) <= 1) continue;
			int heroDmg = Random.Int( Math.round( charge / 4 ), Math.round( charge / 2 ) );
			charge -= heroDmg;
			if (Dungeon.level.water[hero.pos] && !hero.flying) {
				heroDmg = (int) (heroDmg * 1.5f);
			}
			strike( hero, heroDmg );
		}
	}

	//everything alive next to the shell
	public void zapAround( int dmg ) {
		yell( Messages.get( Shell.class, "zap" ) );

		int mobDmg = Random.Int( 1, 2 + Math.round( dmg / 4 ) );

		for (int n : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar( pos + n );
			if (ch == null || !ch.isAlive()) continue;
			if (!Party.isHero(ch)) {
				int d = mobDmg;
				if (Dungeon.level.water[ch.pos] && !ch.flying) {
					d = (int) (d * 1.5f);
				}
				strike( ch, d );
			} else {
				int heroDmg = Random.Int( charge, charge * 2 );
				if (dmg < charge) {
					charge -= dmg;
				} else {
					charge = 0;
				}
				if (Dungeon.level.water[ch.pos] && !ch.flying) {
					heroDmg = (int) (heroDmg * 1.5f);
				}
				strike( ch, heroDmg );
			}
		}
	}

	private void strike( Char ch, int dmg ) {
		if (sprite != null && sprite.parent != null && ch.sprite != null
				&& (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[ch.pos])) {
			sprite.parent.add( new Lightning( sprite.center(), ch.sprite.center(), null ) );
			Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
		}
		ch.damage( dmg, new DM100.LightningBolt() );
		if (ch.sprite != null) {
			ch.sprite.centerEmitter().burst( SparkParticle.FACTORY, 3 );
			ch.sprite.flash();
		}
		if (Party.isHero(ch)) {
			PixelScene.shake( 2, 0.3f );
			if (!ch.isAlive()) {
				Badges.validateDeathFromEnemyMagic();
				Dungeon.fail( this );
				GLog.n( Messages.get( Shell.class, "zap_kill" ) );
			}
		}
	}

	@Override
	public void die( Object cause ) {
		charge = 0;
		super.die( cause );
	}

	private static final String CHARGE = "charge";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CHARGE, charge );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		charge = bundle.getInt( CHARGE );
	}
}
