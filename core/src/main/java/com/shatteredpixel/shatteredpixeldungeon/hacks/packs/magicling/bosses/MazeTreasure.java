// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

// The counter travels with the hero across the portal. Count a treasure only once.
public abstract class MazeTreasure extends Item {
	private boolean counted;
	public boolean isUpgradable() { return false; }
	public boolean isIdentified() { return true; }
	public boolean doPickUp(Hero hero, int pos) {
		if (!super.doPickUp(hero, pos))
			return false;
		if (!counted && (Dungeon.level instanceof ColdChestBossLevel || Dungeon.level instanceof MiniChestMazeLevel)) {
			counted = true;
			Buff.affect(Party.keeper(), Score.class).finds++;
		}
		return true;
	}
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("counted", counted);
	}
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		counted = b.getBoolean("counted");
	}

	public static class Score extends Buff {
		int finds;
		int kills;
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("finds", finds);
			b.put("kills", kills);
		}
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			finds = b.getInt("finds");
			kills = b.getInt("kills");
		}
	}
	static int finds() {
		Score score = Party.keeper().buff(Score.class);
		return score == null ? 0 : score.finds;
	}
	static boolean extraKills() {
		Score score = Party.keeper().buff(Score.class);
		return score != null && score.kills > 5;
	}

	// The fork tracks first victories with its own badges.
	static boolean swordReward(String key) {
		if (SPDSettings.getBoolean(key, false))
			return Random.Float() < .18f;
		SPDSettings.put(key, true);
		return true;
	}

	public static class Moon extends MazeTreasure {
		{
			image = MagicLingBosses.SHEET.base + 4;
		}
		public int value() { return 750 * quantity; }
	}
	public static class Emerald extends MazeTreasure {
		{
			image = MagicLingBosses.SHEET.base + 5;
		}
		public int value() { return 450 * quantity; }
	}
	public static class Cooldown extends FlavourBuff {
		public int icon() { return BuffIndicator.TIME; }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 300); }
	}
	public static class Dust extends MazeTreasure {
		{
			image = MagicLingBosses.SHEET.base + 6;
		}
		public int value() { return 150 * quantity; }
	}
	public static class Seal extends MazeTreasure {
		{
			image = MagicLingBosses.SHEET.base + 7;
		}
		public int value() { return 250 * quantity; }
	}
	public static class Heart extends Item {
		{
			image = MagicLingBosses.SHEET.base + 8;
		}
		public boolean isUpgradable() { return false; }
		public boolean isIdentified() { return true; }
		public int value() { return 1000 * quantity; }
	}

	public static boolean hasHeart(Char target) {
		return target instanceof Hero && ((Hero) target).belongings.getItem(Heart.class) != null;
	}
	public static boolean saveHero(Hero hero) {
		Heart heart = hero.belongings.getItem(Heart.class);
		if (heart == null)
			return false;
		heart.detach(hero.belongings.backpack);
		hero.HP = hero.HT;
		hero.interrupt();
		PotionOfHealing.cure(hero);
		Buff.prolong(hero, Invulnerability.class, 10 * Invulnerability.DURATION);
		GameScene.flash(0x80FFFF40);
		return true;
	}
	public static void onMove(Hero hero) {
		if (hero.HP < hero.HT / 5 && hero.buff(Cooldown.class) == null
		    && hero.belongings.getItem(Emerald.class) != null) {
			Buff.affect(hero, Invisibility.class, 40f);
			Buff.affect(hero, Cooldown.class, 300f);
		}
	}
}
