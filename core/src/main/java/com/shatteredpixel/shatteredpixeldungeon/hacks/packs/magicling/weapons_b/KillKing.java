/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * KillKing: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 2; ambush attacks are stronger, and its ability grants a smoke-veiled execution. The fork's transmutation tier-up is not ported.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;

public class KillKing extends PackWeapon {

	{
		image = WeaponsBSheet.KILL_KING;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1f;

		tier = 2;
	}

	//an ambush rolls from half way up the damage range, and the smoke veil makes the first blow 1.5x
	@Override
	public int damageRoll(Char owner) {
		int damage = super.damageRoll(owner);
		if (owner instanceof Hero) {
			Hero hero = (Hero) owner;
			Char enemy = hero.attackTarget();
			if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) {
				int diff = max() - min();
				damage = augment.damageFactor(Hero.heroDamageIntRange(min() + Math.round(diff * 0.5f), max()));
				int exStr = hero.STR() - STRReq();
				if (exStr > 0) damage += Hero.heroDamageIntRange(0, exStr);
			}
			SmokeExecutionBuff smoke = hero.buff(SmokeExecutionBuff.class);
			if (smoke != null) {
				smoke.detach();
				damage = Math.round(damage * 1.5f);
			}
		}
		return damage;
	}

	@Override
	public String statsInfo() {
		int diff = max() - min();
		if (isIdentified()) {
			return Messages.get(this, "stats_desc", augment.damageFactor(min() + Math.round(diff * 0.5f)), augment.damageFactor(max()));
		}
		return Messages.get(this, "stats_desc", min(0) + Math.round((max(0) - min(0)) * 0.5f), max(0));
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 2;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	//smoke execution: invisible for 3 turns, and the next blow lands 1.5x
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.prolong(hero, Invisibility.class, 3f);
		Buff.prolong(hero, SmokeExecutionBuff.class, 3f);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	public static class SmokeExecutionBuff extends FlavourBuff {
	}
}
