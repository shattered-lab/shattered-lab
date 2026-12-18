/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * ExorcistMaul: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 4, slow; each hit raises a short ward against magic (the fork's one-spell block is a short magic immunity here).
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
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class ExorcistMaul extends PackWeapon {

	{
		image = WeaponsBSheet.EXORCIST_MAUL;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.8f;

		tier = 4;
		DLY = 2f;
	}

	@Override
	public int min(int lvl) {
		return 6 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 20 + lvl*5;
	}

	@Override
	public int STRReq(int lvl) {
		return super.STRReq(lvl) + 1;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Buff.prolong(attacker, Ward.class, 3f);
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

	//spellbreak: ten turns of magic immunity
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.affect(hero, MagicImmune.class, 10f);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	public static class Ward extends FlavourBuff {

		{
			type = buffType.POSITIVE;
			immunities.addAll(AntiMagic.RESISTS);
		}

		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0x5B3B8F);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (3 - visualcooldown()) / 3);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}
	}
}
