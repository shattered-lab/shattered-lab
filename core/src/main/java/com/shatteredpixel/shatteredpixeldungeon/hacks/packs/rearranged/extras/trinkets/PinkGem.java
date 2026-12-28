/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * PinkGem: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Trinket: enemies sometimes drop an extra consumable, but you get fewer of the regular drops.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

public class PinkGem extends Trinket {

	{
		image = ExtrasSheet.PINK_GEM;
	}

	//a freshly picked up gem needs a while before it works, so it can't be dropped and picked up again
	//to farm drops
	@Override
	public boolean doPickUp(Hero hero, int pos) {
		if (super.doPickUp(hero, pos)) {
			Buff.prolong(hero, PreventDropBuff.class, PreventDropBuff.DURATION);
			return true;
		} else {
			return false;
		}
	}

	@Override
	protected int upgradeEnergyCost() {
		return 18+6*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", (int)(100*dropChance(buffedLvl())), ringLevel(buffedLvl()), Messages.decimalFormat("#.#", dropChanceMultiplier(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", (int)(100*dropChance(buffedLvl())), ringLevel(buffedLvl()), Messages.decimalFormat("#.#", dropChanceMultiplier(buffedLvl())));
		}
	}

	//a drop from a dying enemy (hook in Mob.rollToDropLoot)
	public static void drop(Char enemy) {
		if (trinketLevel(PinkGem.class) != -1 && Random.Float() < dropChance()) {
			Item loot = RingOfWealth.genConsumableDrop(ringLevel());
			if (loot == null) return;
			Dungeon.level.drop(loot, enemy.pos).sprite.drop();
			if (!(enemy.sprite == null || enemy.sprite.parent == null)) {
				new Flare(8, 24).color(0xFF66FF, true).show(enemy.sprite, 3f);
			}
		}
	}

	public static float dropChance() {
		return dropChance(trinketLevel(PinkGem.class));
	}

	public static float dropChance(int level) {
		if (Dungeon.hero() != null && Dungeon.hero().buff(PreventDropBuff.class) != null) {
			return 0;
		}
		switch (level) {
			default:
				return 0;
			case 0:
				return 0.05f;
			case 1:
				return 0.1f;
			case 2:
				return 0.15f;
			case 3:
				return 0.2f;
		}
	}

	public static int ringLevel(int level) {
		switch (level) {
			case 0: default:
				return 0; //60% common, 30% uncommon, 10% rare
			case 1:
				return 2; //52% common, 34% uncommon, 14% rare
			case 2:
				return 4; //44% common, 38% uncommon, 18% rare
			case 3:
				return 6; //36% common, 42% uncommon, 22% rare
		}
	}

	public static int ringLevel() {
		return ringLevel(trinketLevel(PinkGem.class));
	}

	//the share of the regular drops that still happen (hook in Mob.lootChance); 1 if the trinket isn't held
	public static float dropChanceMultiplier() {
		int level = trinketLevel(PinkGem.class);
		return level == -1 ? 1 : dropChanceMultiplier(level);
	}

	public static float dropChanceMultiplier(int level) {
		switch (level) {
			default:
				return 1;
			case 0:
				return 0.8f;
			case 1:
				return 0.5f;
			case 2:
				return 0.3f;
			case 3:
				return 0f;
		}
	}

	public static class PreventDropBuff extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		public static final float DURATION = 300f;

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0xFFB2FF);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown())/DURATION);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}
	}
}
