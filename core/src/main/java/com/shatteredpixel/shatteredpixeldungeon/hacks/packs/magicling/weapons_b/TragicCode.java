/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * TragicCode: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 3; a kill may identify one of the wielder's items, and its ability is the game's cleave.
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
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;

import java.util.ArrayList;

public class TragicCode extends PackWeapon {

	{
		image = WeaponsBSheet.TRAGIC_CODE;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1f;

		tier = 3;
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl*2;
	}

	@Override
	public int max(int lvl) {
		return 20 + lvl*2;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		final Char def = defender;
		final Char atk = attacker;
		Actor.add(new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove(this);
				if (!def.isAlive() && atk instanceof Hero && atk.sprite != null && Random.Float() < 0.20f + 0.05f * buffedLvl()) {
					ArrayList<Item> unidentified = new ArrayList<>();
					for (Item item : ((Hero) atk).belongings) {
						if (!item.isIdentified()) unidentified.add(item);
					}
					if (!unidentified.isEmpty()) {
						Item toIdentify = Random.element(unidentified);
						toIdentify.identify();
						GLog.p(Messages.get(TragicCode.this, "identify", toIdentify.name()));
						atk.sprite.emitter().burst(Speck.factory(Speck.QUESTION), 6);
						Sample.INSTANCE.play(Assets.Sounds.READ);
					}
				}
				return true;
			}
		});
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc", 20 + (isIdentified() ? 5 * buffedLvl() : 0));
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return hero.buff(Sword.CleaveTracker.class) != null ? 0 : 1;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		//+(5+lvl) damage
		int dmgBoost = augment.damageFactor(5 + buffedLvl());
		Sword.cleaveAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		return boostInfo(levelKnown ? 5 + buffedLvl() : 5);
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, 5 + level);
	}
}
