/*
 * Shattered Lab, content pack "Warped: weapons II".
 * Chainsaw: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 5 unique hand-saw: fast and accurate; turned on, each hit may bite again on fuel. Its ability rips three bites in one swing.
 * The fork drew fuel from the waterskin; here the saw has its own tank, refilling with time.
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
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class Chainsaw extends WeaponB {

	{
		image = MeleeBSheet.CHAINSAW;
		tier = 5;
		DLY = 0.75f;
		ACC = 1.2f;

		bones = false;
		unique = true;
	}

	public boolean turnedOn = false;

	public static final String AC_ON  = "ON";
	public static final String AC_OFF = "OFF";

	private static final int FUEL_CAP = 20;
	private static final float TURNS_PER_FUEL = 5f;
	private int fuel = FUEL_CAP;
	private float fuelTime = 0f;

	private int fuel(){
		float now = Actor.now();
		if (fuelTime > now) fuelTime = now;
		int gain = (int)((now - fuelTime) / TURNS_PER_FUEL);
		if (gain > 0){
			fuel = Math.min(FUEL_CAP, fuel + gain);
			fuelTime += gain * TURNS_PER_FUEL;
		}
		if (fuel >= FUEL_CAP) fuelTime = now;
		return fuel;
	}

	private void burn(){
		fuel();
		if (fuel >= FUEL_CAP) fuelTime = Actor.now();
		fuel--;
	}

	@Override
	public int min(int lvl) { return 1 + lvl; }

	@Override
	public int max(int lvl) { return 12 + lvl * 6; }

	@Override
	public int STRReq(int lvl) {
		int req = 16 - lvl;
		return shdStrReq > 0 ? shdStrReq : req;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero)) {
			actions.add(turnedOn ? AC_OFF : AC_ON);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_ON)) return Messages.get(this, "ac_on");
		if (action.equals(AC_OFF)) return Messages.get(this, "ac_off");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_ON)) {
			turnedOn = true;
			GLog.i(Messages.get(this, "turn_on"));
			hero.next();
		} else if (action.equals(AC_OFF)) {
			turnedOn = false;
			GLog.i(Messages.get(this, "turn_off"));
			hero.next();
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (turnedOn){
			if (fuel() <= 0){
				GLog.n(Messages.get(this, "no_fuel"));
			} else {
				int hits = Random.Int(Math.max(1, fuel() / 10));
				for (int i = 1; i <= hits + 1; i++) {
					if (fuel() <= 0 || !defender.isAlive()) break;
					burn();
					int dmg = Math.max(1, Math.round((attacker.damageRoll() - i) * 2f));
					defender.damage(dmg, this);
					GLog.h(Messages.get(this, "vrr"));
				}
			}
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "fuel", fuel(), FUEL_CAP);
	}

	private static final String TURNED_ON = "turnedOn";
	private static final String FUEL = "fuel";
	private static final String FUEL_TIME = "fuelTime";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TURNED_ON, turnedOn);
		bundle.put(FUEL, fuel);
		bundle.put(FUEL_TIME, fuelTime);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		turnedOn = bundle.getBoolean(TURNED_ON);
		fuel = bundle.contains(FUEL) ? bundle.getInt(FUEL) : FUEL_CAP;
		fuelTime = bundle.getFloat(FUEL_TIME);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	//rip: the saw is held in the wound, three bites in one swing, each at 60% damage and each opening a bleed
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		strike(hero, target, (h, enemy) -> {
			int bleed = 2 + buffedLvl() / 2;
			boolean any = false;
			for (int i = 0; i < 3 && enemy.isAlive(); i++){
				if (h.attack(enemy, 0.6f, 0, Char.INFINITE_ACCURACY)){
					any = true;
					SpatialSound.play(Assets.Sounds.HIT_SLASH, enemy, 1f, 0.7f + 0.15f * i);
					if (enemy.isAlive()) Buff.affect(enemy, Bleeding.class).set(bleed);
					if (enemy.sprite != null) enemy.sprite.emitter().burst(BloodParticle.BURST, 4);
				}
			}
			if (any){
				Wound.hit(enemy);
				PixelScene.shake(2, 0.3f);
			}
			if (!enemy.isAlive()) onAbilityKill(h, enemy);
		});
	}

	@Override
	public String abilityInfo() {
		int bleed = levelKnown ? 2 + buffedLvl() / 2 : 2;
		if (levelKnown){
			return Messages.get(this, "ability_desc", augment.damageFactor(Math.round(min()*0.6f)), augment.damageFactor(Math.round(max()*0.6f)), bleed);
		} else {
			return Messages.get(this, "typical_ability_desc", Math.round(min(0)*0.6f), Math.round(max(0)*0.6f), bleed);
		}
	}

	@Override
	public String upgradeAbilityStat(int level){
		return augment.damageFactor(Math.round(min(level)*0.6f)) + "-" + augment.damageFactor(Math.round(max(level)*0.6f)) + " x3, " + (2 + level/2);
	}
}

