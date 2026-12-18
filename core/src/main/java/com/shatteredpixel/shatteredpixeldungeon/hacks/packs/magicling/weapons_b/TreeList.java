/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * TreeList: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 2; hits store up a barrier that can be released as a shield, and its ability is a defensive stance. The fork's own shield buff is replaced by the game's Barrier, and its stance by the Quarterstaff's.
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
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Quarterstaff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

import java.util.ArrayList;

public class TreeList extends PackWeapon {

	private static final String AC_BARRIER = "BARRIER";

	{
		image = WeaponsBSheet.TREE_LIST;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;

		tier = 2;
	}

	@Override
	public int STRReq(int lvl) {
		return super.STRReq(lvl) + 1;
	}

	@Override
	public int min(int lvl) {
		return 3 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 14 + lvl;
	}

	@Override
	public int defenseFactor(Char owner) {
		return 3 + buffedLvl();
	}

	@Override
	public void activate(Char ch) {
		super.activate(ch);
		Buff.affect(ch, TreeBarrier.class);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		TreeBarrier tb = hero.buff(TreeBarrier.class);
		if (isEquipped(hero) && tb != null && tb.stored > 0) actions.add(AC_BARRIER);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_BARRIER)) return Messages.get(this, "ac_barrier");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_BARRIER)) {
			TreeBarrier tb = hero.buff(TreeBarrier.class);
			if (tb == null || tb.stored <= 0) return;
			Buff.affect(hero, Barrier.class).setShield(tb.stored);
			tb.stored = 0;
			hero.sprite.operate(hero.pos);
			hero.spend(Actor.TICK);
			hero.busy();
			Sample.INSTANCE.play(Assets.Sounds.READ);
			hero.sprite.centerEmitter().start(Speck.factory(Speck.BUBBLE), 0.05f, 20);
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		TreeBarrier tb = attacker.buff(TreeBarrier.class);
		if (tb != null) tb.gain(2 + buffedLvl() / 5, 20 + 2 * buffedLvl());
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc", 3 + (isIdentified() ? buffedLvl() : 0), 20 + 2 * (isIdentified() ? buffedLvl() : 0), 2 + (isIdentified() ? buffedLvl() / 5 : 0));
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 2;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.prolong(hero, Quarterstaff.DefensiveStance.class, 3 + buffedLvl());
		hero.sprite.operate(hero.pos);
		hero.next();
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc", 4 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(4 + level);
	}

	//the stored barrier: grows with every blow, up to a cap, until it is released as a shield
	public static class TreeBarrier extends Buff {

		{
			type = buffType.POSITIVE;
		}

		public int stored = 0;
		public int cap = 20;

		public void gain(int amount, int newCap) {
			cap = newCap;
			stored = Math.min(stored + amount, cap);
		}

		@Override
		public boolean act() {
			if (!(target instanceof Hero) || !(((Hero) target).belongings.weapon() instanceof TreeList)) {
				detach();
				return true;
			}
			spend(TICK);
			return true;
		}

		@Override
		public int icon() {
			return stored > 0 ? BuffIndicator.ARMOR : BuffIndicator.NONE;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(stored);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", stored, cap);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("stored", stored);
			bundle.put("cap", cap);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			stored = bundle.getInt("stored");
			cap = bundle.getInt("cap");
		}
	}
}
