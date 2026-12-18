/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * DoomsdayScepter: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 5; can spend a level to read a Psionic Blast. The fork's own vulnerability buff is replaced by the game's Vulnerable.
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
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;

import java.util.ArrayList;

public class DoomsdayScepter extends PackWeapon {

	public static final String AC_BURST = "BURST";

	{
		image = WeaponsBSheet.DOOMSDAY_SCEPTER;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;

		tier = 5;
		ACC = 1.5f;
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 25 + lvl*5;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && trueLevel() >= 1) actions.add(AC_BURST);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_BURST)) return Messages.get(this, "ac_burst");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_BURST)) {
			if (!isEquipped(hero)) {
				GLog.w(Messages.get(this, "need_equip"));
				return;
			}
			if (trueLevel() < 1) {
				GLog.w(Messages.get(this, "no_level"));
				return;
			}
			ScrollOfPsionicBlast scroll = new ScrollOfPsionicBlast();
			Item.curUser = hero;
			degrade();
			updateQuickslot();
			scroll.doRead();
		}
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 2;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	//herald of doom: mind vision, and everything in sight takes more damage for a short while
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.affect(hero, MindVision.class, 4f);
		for (Char ch : enemiesNear(hero, 99)) {
			Buff.affect(ch, Vulnerable.class, 4f);
		}
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		afterAbilityUsed(hero);
	}
}
