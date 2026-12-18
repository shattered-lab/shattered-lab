/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * ReedPipe: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 3, reach 10; strikes with lightning that weakens with distance.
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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;

public class ReedPipe extends PackWeapon {

	{
		image = WeaponsBSheet.REED_PIPE;
		hitSound = Assets.Sounds.HIT_MAGIC;
		hitSoundPitch = 1.2f;

		tier = 3;
		RCH = 10;
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 9 + lvl*2;
	}

	//the blow becomes a bolt: 10% weaker for every tile beyond the first
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		int distance = Dungeon.level.distance(attacker.pos, defender.pos);
		float multi = Math.max(0.1f, 1f - distance * 0.1f);
		int actual = Math.round(damage * multi);
		if (distance > 1 && attacker.sprite != null) {
			attacker.sprite.showStatus(0xFF8800, "-%d%%", (distance - 1) * 10);
		}
		defender.damage(actual, new DM100.LightningBolt());
		return super.proc(attacker, defender, 0);
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		//+(5+1.5*lvl) damage
		int dmgBoost = augment.damageFactor(5 + Math.round(1.5f * buffedLvl()));
		Mace.heavyBlowAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		return boostInfo(levelKnown ? 5 + Math.round(1.5f * buffedLvl()) : 5);
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 5 + Math.round(1.5f * level));
	}
}
