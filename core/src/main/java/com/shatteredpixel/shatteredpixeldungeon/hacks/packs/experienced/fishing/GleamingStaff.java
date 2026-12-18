/*
 * Shattered Lab, content pack "Experienced: fishing & smithing".
 * GleamingStaff: from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon.
  * A sturdy staff that blocks damage and, every 21 hits, materializes a lucky bag (from the "Experienced: treasure" pack). Its Duelist ability trades safety for lucky bags.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot.BiggerGambleBag;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot.GambleBag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class GleamingStaff extends BlacksmithWeapon {

	{
		image = FishingSheet.GLEAMING_STAFF;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;

		DLY = 1f;
	}

	public int counter = 0;

	private static final int COMBO_COUNT = 21;

	@Override
	public int min(int lvl) {
		return Math.round(super.min(lvl)*0.6f);
	}

	@Override
	public int max(int lvl) {
		return Math.round(super.max(lvl)*0.75f);
	}

	private int defense(){
		return tier + buffedLvl();
	}

	@Override
	public int defenseFactor( Char owner ) {
		if (owner.buff(GuardTracker.class) != null)
			return defense() * 2;
		return defense();
	}

	@Override
	public String statsInfo(){
		return Messages.get(this, "stats_desc", defense(), COMBO_COUNT-1);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		counter++;
		Sample.INSTANCE.play( Assets.Sounds.GOLD, 2f, 1f + 3.5f * ((COMBO_COUNT * 1f - counter) / (COMBO_COUNT * 1f)) );
		if (counter >= COMBO_COUNT){
			counter = 0;
			defender.sprite.showStatus(0xF3F600, "!!!");
			Sample.INSTANCE.play( Assets.Sounds.BADGE );
			defender.sprite.centerEmitter().start( Speck.factory( Speck.STAR ), 0.025f, 20);
			Dungeon.level.drop(new GambleBag(), defender.pos).sprite.drop();
		} else {
			defender.sprite.showStatusWithIcon(0xF3F600, Integer.toString(COMBO_COUNT - counter), FloatingText.GOLD);
		}

		return super.proc(attacker, defender, damage);
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		GuardTracker.start(hero, 9 * hero.attackDelay());
		hero.sprite.operate(hero.pos, () -> {
			hero.spendAndNext(10 * hero.attackDelay());
			hero.sprite.idle();
			afterAbilityUsed(hero);
		});
	}

	private static final String LOOT_COMBO = "combo";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(LOOT_COMBO, counter);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		counter = bundle.getInt(LOOT_COMBO);
	}

	//In the fork the hero's damage code triples the damage and pays the bags; here the buff watches the
	//health of its target each turn instead, so no game code needs a hook.
	public static class GuardTracker extends Buff {

		{
			announced = true;
			type = buffType.POSITIVE;
		}

		private float left = 10;
		private float total = 10;
		private int lastHP = -1;

		public static void start(Char ch, float duration){
			GuardTracker g = Buff.affect(ch, GuardTracker.class);
			g.left = g.total = Math.max(1, duration);
			g.lastHP = ch.HP;
		}

		@Override
		public boolean act() {
			if (lastHP < 0) lastHP = target.HP;
			if (target.HP < lastHP){
				int taken = lastHP - target.HP;
				if (target instanceof Hero && Random.Int(2) == 0){
					BiggerGambleBag bag = new BiggerGambleBag();
					if (!bag.collect()) Dungeon.level.drop(bag, target.pos).sprite.drop();
				}
				//triple damage: two more shares
				target.damage(taken * 2, this);
			}
			lastHP = target.HP;
			left -= TICK;
			if (left <= 0) {
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.DUEL_GUARD;
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (total - left) / total);
		}

		@Override
		public void fx(boolean on) {
			if (on) target.sprite.add(CharSprite.State.ILLUMINATED);
			else target.sprite.remove(CharSprite.State.ILLUMINATED);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc");
		}

		private static final String LEFT = "left";
		private static final String TOTAL = "total";
		private static final String LAST = "last";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(LEFT, left);
			bundle.put(TOTAL, total);
			bundle.put(LAST, lastHP);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			left = bundle.getFloat(LEFT);
			total = bundle.getFloat(TOTAL);
			lastHP = bundle.getInt(LAST);
		}
	}
}
