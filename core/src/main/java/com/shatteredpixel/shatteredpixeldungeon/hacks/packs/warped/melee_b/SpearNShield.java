/*
 * Shattered Lab, content pack "Warped: weapons II".
 * SpearNShield: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 3 spear and shield: switch between an attack stance (reach, spike) and a defence stance (guard).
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
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.watabou.noosa.Image;
import java.text.DecimalFormat;

public class SpearNShield extends WeaponB {

	public boolean stance;
	public static final String AC_CHANGE = "CHANGE";

	{
		image = MeleeBSheet.SPEAR_N_SHIELD;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.1f;

		tier = 3;
		stance = true;
		defaultAction = AC_CHANGE;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero)) {
			actions.add(AC_CHANGE);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_CHANGE)) {
			if (!isEquipped(hero)) {
				GLog.w(Messages.get(this, "not_equipped"));
			} else {
				stance = !stance;
				GLog.p(Messages.get(this, stance ? "change_attack" : "change_defense"));
				SpatialSound.play(Assets.Sounds.MISS, hero, 1f, 0.8f);
				hero.sprite.emitter().burst(Speck.factory(Speck.JET), 5);
				updateQuickslot();
			}
		}
	}

	@Override
	public int reachFactor(Char owner) {
		int reach = super.reachFactor(owner);
		if (stance) {
			reach += 1;
		}
		return reach;
	}

	@Override
	public int max(int lvl) {
		if (stance) {
			return  Math.round(6.67f*tier) +    //20 base
					lvl*Math.round(1.33f*tier); //+4 per level
		} else {
			return  Math.round(2.5f*(tier+1)) + //10 base
					lvl*(tier-1);               //+2 per level
		}
	}

	@Override
	public int defenseFactor( Char owner ) {
		return stance ? 0 : 4+buffedLvl(); //4 extra defence, plus 1 per level
	}

	@Override
	public String statsInfo(){
		if (stance) {
			return Messages.get(this, isIdentified() ? "stats_desc_attack" : "typical_stats_desc_attack");
		} else if (isIdentified()){
			return Messages.get(this, "stats_desc_defense", 4+buffedLvl());
		} else {
			return Messages.get(this, "typical_stats_desc_defense", 4);
		}
	}

	@Override
	protected float baseDelay( Char owner ){
		float delay = augment.delayFactor(this.DLY);
		if (stance) {
			delay *= 1.5f;
		}
		return delay;
	}

	private static final String STANCE = "stance";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( STANCE, stance );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		stance = bundle.getBoolean( STANCE );
	}

	@Override
	public String targetingPrompt() {
		return stance ? Messages.get(this, "prompt") : null;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (stance) {
			//roughly +65% base damage, +60% scaling
			Spear.spikeAbility(hero, target, 1, augment.damageFactor(7 + Math.round(1.5f*buffedLvl())), this);
		} else {
			RoundShield.guardAbility(hero, 5+buffedLvl(), this);
		}
	}

	@Override
	public String abilityInfo() {
		if (stance) {
			int dmgBoost = levelKnown ? 7 + Math.round(1.5f*buffedLvl()) : 7;
			return Messages.get(this, levelKnown ? "ability1_desc" : "typical_ability1_desc",
					augment.damageFactor(levelKnown ? min()+dmgBoost : min(0)+dmgBoost), augment.damageFactor(levelKnown ? max()+dmgBoost : max(0)+dmgBoost));
		} else {
			int duration = levelKnown ? 5+buffedLvl() : 5;
			return Messages.get(this, levelKnown ? "ability2_desc" : "typical_ability2_desc", duration);
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		if (stance) return boostStat(level, 7 + Math.round(1.5f*level));
		return Integer.toString(5 + level);
	}
}

