/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * RiceSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder legend. A legendary tier 5 spear-sword (library only); the fork's coin shop value is dropped.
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
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;

public class RiceSword extends PackWeapon {

	{
		image = WeaponsBSheet.RICE_SWORD;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1.3f;

		tier = 5;
		RCH = 2;
	}

	@Override
	public int min(int lvl) {
		return 5 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 30 + lvl*2;
	}

	//bonus damage: level x fullness x rate, where the rate is 150% when well fed, 100% when sated and 50% when
	//hungry, and nothing when starving
	private static int hungerBonus(Hero hero, int level) {
		Hunger hunger = hero.buff(Hunger.class);
		if (hunger == null || hunger.isStarving()) return 0;
		int satiety = Math.max(0, Math.round(Hunger.STARVING - hunger.hunger()));
		int rate = hero.buff(WellFed.class) != null ? 150 : hunger.hunger() >= Hunger.HUNGRY ? 50 : 100;
		return (int) Math.floor(level * satiety * rate / 10000f);
	}

	@Override
	public int damageRoll(Char owner) {
		int damage = super.damageRoll(owner);
		if (owner instanceof Hero) damage += hungerBonus((Hero) owner, buffedLvl());
		return damage;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker instanceof Hero && defender instanceof Mob && ((Mob) defender).surprisedBy((Hero) attacker)) {
			Buff.affect(defender, Hex.class, 2 + buffedLvl() / 2f);
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		int bonus = Dungeon.hero() == null ? 0 : hungerBonus(Dungeon.hero(), buffedLvl());
		return Messages.get(this, "xdesc", bonus, 2 + (isIdentified() ? buffedLvl() / 2f : 0));
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		//+(4+1.5*lvl) damage
		int dmgBoost = augment.damageFactor(4 + Math.round(1.5f * buffedLvl()));
		Mace.heavyBlowAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		return boostInfo(levelKnown ? 4 + Math.round(1.5f * buffedLvl()) : 4);
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 4 + Math.round(1.5f * level));
	}
}
