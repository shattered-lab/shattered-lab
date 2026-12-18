/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * SaiPlus: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder legend. A legendary tier 5 dagger (library only); the fork's coin shop value is dropped.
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
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;

public class SaiPlus extends PackWeapon {

	{
		image = WeaponsBSheet.SAI_PLUS;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.3f;

		tier = 5;
	}

	@Override
	public int min(int lvl) {
		return 5 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 22 + lvl*6;
	}

	@Override
	public int STRReq(int lvl) {
		int req = (7 + tier * 2) - (int) (Math.sqrt(8 * lvl + 1) - 1) / 2;
		if (masteryPotionBonus) req -= 2;
		return req;
	}

	//an ambush rolls 85% to 115% of the maximum
	@Override
	public int damageRoll(Char owner) {
		if (owner instanceof Hero) {
			Hero hero = (Hero) owner;
			Char enemy = hero.attackTarget();
			if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) {
				int damage = augment.damageFactor(Random.NormalIntRange(Math.round(max() * 0.85f), Math.round(max() * 1.15f)));
				int exStr = hero.STR() - STRReq();
				if (exStr > 0) damage += Hero.heroDamageIntRange(0, exStr);
				return damage;
			}
		}
		return super.damageRoll(owner);
	}

	//from +3 on, a fifth of the blows carry Grim's finishing strike
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (Random.Float() < 0.2f && buffedLvl() >= 3) {
			damage = new Grim().proc(this, attacker, defender, damage);
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "xdesc");
	}

	@Override
	public boolean useTargeting() {
		return false;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		Dagger.sneakAbility(hero, target, 4, 2 + buffedLvl(), this);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc", 2 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(2 + level);
	}
}
