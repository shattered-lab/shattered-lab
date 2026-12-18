/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * Break: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 5; hits on a wounded enemy hit harder.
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
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield;

public class Break extends PackWeapon {

	{
		image = WeaponsBSheet.BREAK;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.9f;

		tier = 5;
	}

	@Override
	public int min(int lvl) {
		return 6 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 28 + lvl*6;
	}

	//+10% damage per level against an enemy at half health or less
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (defender.HP <= defender.HT * 0.5f && buffedLvl() > 0) {
			float multi = 1f + 0.1f * buffedLvl();
			damage = Math.round(damage * multi);
			if (attacker.sprite != null) attacker.sprite.showStatus(0xFF0000, "+%d%%", Math.round(multi * 100) - 100);
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc", 10 * (isIdentified() ? buffedLvl() : 0));
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		RoundShield.guardAbility(hero, 10, this);
	}
}
