/*
 * Shattered Lab, content pack "Warped: weapons II".
 * UnformedBlade: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 5 blade that feeds on surprise attacks and can spend that charge to execute wounded enemies.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.watabou.noosa.Image;

public class UnformedBlade extends WeaponB {

	public static final String AC_USE = "USE";

	private static final int CHARGE_PER_HIT = 2;
	private static final int CHARGE_USE_PER_HIT = 10;
	private static final int CHARGE_CAP = 100;

	private int charge = 0;
	private boolean use = false;

	{
		defaultAction = AC_USE;
		image = MeleeBSheet.UNFORMED_BLADE;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 0.9f;

		tier = 5;
	}

	@Override
	public int max(int lvl) {
		return  4*(tier+1) +    //24 base
				lvl*(tier+1);   //scaling unchanged
	}

	private void powerOff(){
		if (charge < CHARGE_USE_PER_HIT) {
			if (charge < 0) charge = 0;
			use = false;
			GLog.w(Messages.get(this, "power_off"));
		}
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (attacker instanceof Hero && defender instanceof Mob && ((Mob) defender).surprisedBy(attacker)) {
			if (!use) {
				charge = Math.min(charge + CHARGE_PER_HIT, CHARGE_CAP);
			} else {
				charge -= CHARGE_USE_PER_HIT/2;
				int enemyHealth = defender.HP - damage;
				if (enemyHealth <= 0) {
					powerOff();
					return super.proc( attacker, defender, damage ); //no point in proccing if they're already dead
				}
				//scales from 0 - 50% based on how low hp the enemy is, plus 5% per level
				float maxChance = 0.5f + .05f*Math.max(0, buffedLvl());
				float chanceMulti = (float)Math.pow( ((defender.HT - enemyHealth) / (float)defender.HT), 2);
				float chance = maxChance * chanceMulti * Weapon.Enchantment.genericProcChanceMultiplier(attacker);
				if (Random.Float() < chance) {
					defender.damage( defender.HP, this );
					defender.sprite.emitter().burst( ShadowParticle.UP, 5 );
					charge -= CHARGE_USE_PER_HIT/2; //uses more charge
					powerOff();
				}
			}
		}
		updateQuickslot();
		return super.proc( attacker, defender, damage );
	}

	@Override
	public int damageRoll(Char owner) {
		if (owner instanceof Hero) {
			Hero hero = (Hero)owner;
			Char enemy = hero.attackTarget();
			if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) {
				//deals 50% toward max to max on surprise, instead of min to max.
				int diff = max() - min();
				int damage = augment.damageFactor(Hero.heroDamageIntRange(
						min() + Math.round(diff*0.50f),
						max()));
				int exStr = hero.STR() - STRReq();
				if (exStr > 0) {
					damage += Hero.heroDamageIntRange(0, exStr);
				}
				return damage;
			}
		}
		return super.damageRoll(owner);
	}

	@Override
	public String desc() {
		return super.desc() + Messages.get(this, "energy", CHARGE_PER_HIT, CHARGE_USE_PER_HIT/2, charge, CHARGE_CAP);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped( hero )) {
			actions.add(AC_USE);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_USE)) {
			if (!isEquipped(hero)) {
				GLog.w(Messages.get(this, "not_equipped"));
			} else if (charge >= CHARGE_USE_PER_HIT) {
				hero.busy();
				if (use) {
					use = false;
					GLog.n(Messages.get(this, "power_off"));
					SpatialSound.play(Assets.Sounds.UNLOCK, hero, 1f, 1.1f);
				} else {
					use = true;
					GLog.p(Messages.get(this, "power_on"));
					SpatialSound.play(Assets.Sounds.BURNING, hero, 1f, 1.1f);
					hero.sprite.emitter().start( ShadowParticle.UP, 0.05f, 10 );
				}
				hero.sprite.operate(hero.pos);
				hero.spendAndNext(Actor.TICK);
			} else {
				GLog.w(Messages.get(this, "no_charge"));
			}
			updateQuickslot();
		}
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_USE)) return Messages.get(this, "ac_use");
		return super.actionName(action, hero);
	}

	private static final String CHARGE = "charge";
	private static final String USE = "use";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CHARGE, charge);
		bundle.put(USE, use);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		charge = bundle.getInt(CHARGE);
		use = bundle.getBoolean(USE);
	}

	@Override
	public String status() {
		if (super.status() != null) {
			return super.status();
		} else {
			return Messages.format("%d%%", charge);
		}
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public boolean useTargeting(){
		return false;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		Dagger.sneakAbility(hero, target, 2, 2+buffedLvl(), this);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", 2 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(2 + level);
	}
}

