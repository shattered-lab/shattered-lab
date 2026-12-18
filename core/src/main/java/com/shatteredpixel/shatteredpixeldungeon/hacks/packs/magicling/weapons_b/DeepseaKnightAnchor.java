/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * DeepseaKnightAnchor: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 5, slow and heavy; every hit cleanses the wielder.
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
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;

public class DeepseaKnightAnchor extends PackWeapon {

	{
		image = WeaponsBSheet.DEEPSEA_ANCHOR;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.8f;

		tier = 5;
		DLY = 2f;
	}

	@Override
	public int min(int lvl) {
		return 10 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 50 + lvl*10;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		PotionOfHealing.cure(attacker);
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 3;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	//fury: a surge of adrenaline
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.affect(hero, Adrenaline.class, 5 + buffedLvl());
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc", 5 + (levelKnown ? buffedLvl() : 0));
	}
}
