/*
 * Shattered Lab, content pack "Antiworld: tainted warrior".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * The Tainted Warrior's starting weapon: tier 5, twice the damage of a tier 5 weapon, three attacks a turn,
 * 20 strength. Its hits on enemies may train the warrior (TaintedWarriorClass.train); the strength
 * penalties of the game still apply, so it starts slow and inaccurate.
 *
 * Duelist ability (new, the fork had none; any hero can take it from the Library here): heavy blow, as the
 * war hammer's.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.twarrior;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class Kettlebell extends MeleeWeapon {

	public static final int STRENGTH = 20;

	{
		image = TWSheet.KETTLEBELL;
		tier = 5;
		ACC = 1f;
		DLY = 1f/3f;
	}

	@Override
	public int STRReq(int lvl){
		int req = STRENGTH + STRReq(tier, lvl) - STRReq(tier, 0);
		if (masteryPotionBonus) req -= 2;
		return shdStrReq > 0 ? shdStrReq : req;
	}

	@Override
	public int min(int lvl){
		return 2 * super.min(lvl);
	}

	@Override
	public int max(int lvl){
		return 2 * super.max(lvl);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage){
		if (attacker instanceof Hero && defender.alignment == Char.Alignment.ENEMY){
			TaintedWarriorClass.train((Hero) attacker);
		}
		return super.proc(attacker, defender, damage);
	}

	//---------------- the Duelist's heavy blow ----------------

	private static int abilityBoost(int lvl){
		return 6 + Math.round(1.5f*lvl);
	}

	@Override
	public String targetingPrompt(){
		return Messages.get(MeleeWeapon.class, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target){
		Mace.heavyBlowAbility(hero, target, 1, augment.damageFactor(abilityBoost(buffedLvl())), this);
	}

	@Override
	public String abilityInfo(){
		int dmgBoost = abilityBoost(levelKnown ? buffedLvl() : 0);
		if (levelKnown){
			return Messages.get(Kettlebell.class, "ability_desc", augment.damageFactor(min()+dmgBoost), augment.damageFactor(max()+dmgBoost));
		} else {
			return Messages.get(Kettlebell.class, "typical_ability_desc", min(0)+dmgBoost, max(0)+dmgBoost);
		}
	}

	@Override
	public String upgradeAbilityStat(int level){
		int dmgBoost = abilityBoost(level);
		return augment.damageFactor(min(level)+dmgBoost) + "-" + augment.damageFactor(max(level)+dmgBoost);
	}
}
