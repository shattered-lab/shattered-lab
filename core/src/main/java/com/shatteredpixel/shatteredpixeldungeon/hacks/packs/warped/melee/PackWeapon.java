/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * Shared helpers of the ported weapons (Warped Pixel Dungeon by GabriWar, GPLv3, kept these as static
 * methods in each weapon; here they live in one base class because the ability hooks are protected).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class PackWeapon extends MeleeWeapon {

	protected interface Body {
		void run( Hero hero, Char enemy );
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(MeleeWeapon.class, "prompt");
	}

	//the enemy under the cursor, if it is one the hero can reach; null (with a message) if not
	protected Char aim( Hero hero, Integer target ){
		if (target == null) return null;
		Char enemy = Actor.findChar( target );
		if (enemy == null || enemy == hero || hero.isCharmedBy( enemy ) || !Dungeon.level.heroFOV[target]){
			GLog.w( Messages.get( MeleeWeapon.class, "ability_no_target" ) );
			return null;
		}
		hero.belongings.abilityWeapon = this;
		boolean can = hero.canAttack( enemy );
		hero.belongings.abilityWeapon = null;
		if (!can){
			GLog.w( Messages.get( MeleeWeapon.class, "ability_target_range" ) );
			return null;
		}
		return enemy;
	}

	//a swing at a reachable enemy: pays the charge, runs the body at the moment of impact, ends the turn
	protected void strike( Hero hero, Integer target, Body body ){
		final Char enemy = aim( hero, target );
		if (enemy == null) return;
		hero.sprite.attack( enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed( hero, enemy );
				AttackIndicator.target( enemy );
				body.run( hero, enemy );
				Invisibility.dispel();
				hero.spendAndNext( hero.attackDelay() );
				afterAbilityUsed( hero );
			}
		} );
	}

	//enemies the hero sees within range tiles
	protected ArrayList<Char> enemiesNear( Hero hero, int range ){
		ArrayList<Char> out = new ArrayList<>();
		for (Char ch : Actor.chars()){
			if (ch == hero || ch.alignment != Char.Alignment.ENEMY || !ch.isAlive() || hero.isCharmedBy( ch )) continue;
			if (!Dungeon.level.heroFOV[ch.pos] || Dungeon.level.distance( hero.pos, ch.pos ) > range) continue;
			out.add( ch );
		}
		return out;
	}

	//resonance on hit: a share of a damage roll (1/div) to every other enemy beside the target
	protected ArrayList<Char> resonate( Char attacker, Char defender, int div ){
		ArrayList<Char> struck = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar( defender.pos + n );
			if (ch != null && ch != defender && ch != attacker && ch.isAlive()
					&& ch.alignment != attacker.alignment && ch.alignment != Char.Alignment.NEUTRAL) {
				struck.add( ch );
				int dmg = Math.max( augment.damageFactor( Random.NormalIntRange( min(), max() ) ) - Random.IntRange( 0, 1 ), 0 );
				ch.damage( dmg / div, this );
			}
		}
		if (!struck.isEmpty() && defender.sprite != null){
			new Flare( 5, 14 ).color( 0xDDDDFF, true ).show( defender.sprite, 0.4f );
		}
		return struck;
	}

	//ability text for "min+b to max+b" abilities; extra arguments follow the two damage numbers
	protected String boostInfo( int b, Object... extra ){
		Object[] args = new Object[2 + extra.length];
		System.arraycopy( extra, 0, args, 2, extra.length );
		if (levelKnown){
			args[0] = augment.damageFactor( min() + b );
			args[1] = augment.damageFactor( max() + b );
			return Messages.get( this, "ability_desc", args );
		} else {
			args[0] = min( 0 ) + b;
			args[1] = max( 0 ) + b;
			return Messages.get( this, "typical_ability_desc", args );
		}
	}

	protected String boostStat( int level, int b ){
		return augment.damageFactor( min( level ) + b ) + "-" + augment.damageFactor( max( level ) + b );
	}
}
