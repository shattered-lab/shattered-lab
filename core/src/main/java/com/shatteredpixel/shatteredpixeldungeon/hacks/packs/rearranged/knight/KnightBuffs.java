/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The small buffs and trackers of the knight's talents (the fork keeps these in Talent and in buffs/).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class KnightBuffs {

	//tough meal: the next hits are blocked by some extra armor
	public static class ArmorEmpower extends Buff {

		{
			type = buffType.POSITIVE;
		}

		public int armorBoost;
		public int left;

		@Override
		public int icon(){
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(1, 0.5f, 0);
		}

		@Override
		public float iconFadePercent(){
			float max = 1 + (com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero == null ? 0
					: com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.pointsInTalent(Talent.TOUGH_MEAL));
			return Math.max(0, (max - left) / max);
		}

		@Override
		public String iconTextDisplay(){
			return Integer.toString(left);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", armorBoost, left);
		}

		public void set(int armor, int hits){
			if (armor * hits > armorBoost * left){
				armorBoost = armor;
				left = hits;
			}
		}

		public int proc(int damage){
			damage = Math.max(0, damage - armorBoost);
			left--;
			if (left <= 0) detach();
			return damage;
		}

		private static final String BOOST = "boost";
		private static final String LEFT = "left";

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(BOOST, armorBoost);
			bundle.put(LEFT, left);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			armorBoost = bundle.getInt(BOOST);
			left = bundle.getInt(LEFT);
		}
	}

	//kinetic battle: each kill adds 1 damage (up to 5) for a few turns
	public static class KineticBattle extends Buff {

		{
			type = buffType.POSITIVE;
		}

		public float duration = 0f;
		public float maxDuration = 0f;
		public int dmgBoost = 0;

		@Override
		public int icon(){
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0, 1f, 0);
		}

		public void set(){
			dmgBoost = Math.min(5, ++dmgBoost);
			maxDuration = 1 + 2 * com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.pointsInTalent(Talent.KINETIC_BATTLE);
			duration = maxDuration;
		}

		public int proc(int damage){
			damage += this.dmgBoost;
			return damage;
		}

		@Override
		public boolean act(){
			if (--duration <= 0){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public String iconTextDisplay(){
			return Integer.toString((int) duration);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", dmgBoost, duration);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (maxDuration - duration) / maxDuration);
		}

		private static final String DURATION = "duration";
		private static final String MAX_DURATION = "maxDuration";
		private static final String BOOST = "boost";

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(DURATION, duration);
			bundle.put(MAX_DURATION, maxDuration);
			bundle.put(BOOST, dmgBoost);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			duration = bundle.getFloat(DURATION);
			maxDuration = bundle.getFloat(MAX_DURATION);
			dmgBoost = bundle.getInt(BOOST);
		}
	}

	//the horseman has been given his horse once (it is not given again when he dismounts)
	public static class HorseGranted extends Buff {

		{
			revivePersists = true;
		}
	}

	//war cry: marks an enemy that has already given adrenaline
	public static class WarCryTracker extends Buff {}

	//pray for the dead: the hero just killed an enemy
	public static class PrayForDeadTracker extends FlavourBuff {
		public static final float DURATION = 1f;
	}

	//divine judgement: an enemy that hit the praying hero is executed by the next blow if it is weak enough
	public static class JudgementTracker extends FlavourBuff {

		public static final float DURATION = 5f;

		{
			type = buffType.NEUTRAL;
			announced = true;
		}

		@Override
		public int icon(){
			return BuffIndicator.MARK;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0xFFFF66);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}

		@Override
		public void fx(boolean on){
			if (on) target.sprite.add(CharSprite.State.MARKED);
			else target.sprite.remove(CharSprite.State.MARKED);
		}
	}

	//impregnable meal and smithing spell: the worn armor counts as upgraded for some hits
	public static class ArmorEnhance extends Buff {

		{
			type = buffType.POSITIVE;
		}

		private int hit = 0;
		private int maxHit = 0;
		private int level = 0;

		public void set(int level, int hit){
			this.maxHit = hit;
			this.hit = this.maxHit;
			this.level = level;
			Item.updateQuickslot();
		}

		@Override
		public void detach(){
			super.detach();
			Item.updateQuickslot();
		}

		@Override
		public float iconFadePercent(){
			return Math.max((maxHit - hit) / (float) maxHit, 0);
		}

		//the hero was hit
		public void defenseProc(){
			hit--;
			if (hit <= 0){
				detach();
			}
			BuffIndicator.refreshHero();
		}

		public int armorLevel(int armorLevel){
			return armorLevel + this.level;
		}

		@Override
		public int icon(){
			return BuffIndicator.UPGRADE;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0, 0, 1);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", level, hit);
		}

		private static final String HIT = "hit";
		private static final String MAX_HIT = "maxHit";
		private static final String LEVEL = "level";

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(HIT, hit);
			bundle.put(MAX_HIT, maxHit);
			bundle.put(LEVEL, level);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			hit = bundle.getInt(HIT);
			maxHit = bundle.getInt(MAX_HIT);
			level = bundle.getInt(LEVEL);
		}
	}

	//smithing spell: the wielded weapon counts as upgraded for some hits
	public static class WeaponEnhance extends Buff {

		{
			type = buffType.POSITIVE;
		}

		private int hit = 0;
		private int maxHit = 0;
		private int level = 0;

		public void set(int level, int hit){
			this.maxHit = hit;
			this.hit = this.maxHit;
			this.level = level;
			Item.updateQuickslot();
		}

		@Override
		public void detach(){
			super.detach();
			Item.updateQuickslot();
		}

		@Override
		public float iconFadePercent(){
			return Math.max((maxHit - hit) / (float) maxHit, 0);
		}

		//the hero hit an enemy
		public void attackProc(){
			hit--;
			if (hit <= 0){
				detach();
			}
			BuffIndicator.refreshHero();
		}

		public int weaponLevel(int weaponLevel){
			return weaponLevel + this.level;
		}

		@Override
		public int icon(){
			return BuffIndicator.UPGRADE;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(1, 0, 0);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", level, hit);
		}

		private static final String HIT = "hit";
		private static final String MAX_HIT = "maxHit";
		private static final String LEVEL = "level";

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(HIT, hit);
			bundle.put(MAX_HIT, maxHit);
			bundle.put(LEVEL, level);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			hit = bundle.getInt(HIT);
			maxHit = bundle.getInt(MAX_HIT);
			level = bundle.getInt(LEVEL);
		}
	}
}
