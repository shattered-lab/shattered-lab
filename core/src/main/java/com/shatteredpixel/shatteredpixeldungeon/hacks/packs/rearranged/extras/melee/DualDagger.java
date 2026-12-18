/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * DualDagger: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Tier 2, twice as fast as a normal weapon, and like a dagger it hits harder from surprise. Its Duelist
 * ability, Reverse Grip, doubles its attack speed for a few turns, halves its damage and makes every hit
 * bleed. The fork applied the buff to any weapon through Hero, Weapon and Talent code; here only the
 * dual daggers read it, so nothing outside the pack changes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class DualDagger extends PackWeapon {

	{
		image = ExtrasSheet.DUAL_DAGGER;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.1f;

		tier = 2;
		DLY = 0.5f; //2x speed
	}

	@Override
	public int max(int lvl) {
		return Math.round(2.5f*(tier+1)) +
				lvl*Math.round(0.5f*(tier+1));
	}

	@Override
	public int damageRoll(Char owner) {
		if (owner instanceof Hero) {
			Hero hero = (Hero)owner;
			Char enemy = hero.attackTarget();
			if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) {
				//deals 75% toward max to max on surprise, instead of min to max.
				int diff = max() - min();
				int damage = augment.damageFactor(Hero.heroDamageIntRange(
						min() + Math.round(diff*0.75f),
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
	protected float speedMultiplier(Char owner) {
		float multi = super.speedMultiplier(owner);
		if (owner.buff(ReverseBlade.class) != null) multi *= 2f;
		return multi;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker.buff(ReverseBlade.class) != null) {
			damage = Math.round(damage * 0.5f);
			Buff.affect(defender, Bleeding.class).extend(Random.NormalIntRange(1, 3));
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.prolong(hero, ReverseBlade.class, 5f + buffedLvl()); //1 turn less than the text says, as the ability is instant
		Sample.INSTANCE.play(Assets.Sounds.MISS);
		hero.sprite.emitter().burst( Speck.factory( Speck.JET ), 20);
		hero.next();
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		if (levelKnown){
			return Messages.get(this, "ability_desc", 6+buffedLvl());
		} else {
			return Messages.get(this, "typical_ability_desc", 6);
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(6 + level);
	}

	public static class ReverseBlade extends FlavourBuff {

		public static final float DURATION = 6f;

		{
			announced = true;
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.DUEL_COMBO;
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}
	}
}
