/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * UpgradeDust: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Spell: your weapon and armor count as upgraded for a short time. The fork used two buffs that lasted 20 hits and were counted in Talent and Hero code; here one buff lasts 20 turns and only Weapon and Armor read it.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class UpgradeDust extends Spell {

	{
		image = ExtrasSheet.UPGRADE_DUST;
		talentChance = 1/3f;
	}

	@Override
	protected void onCast(Hero hero) {
		Enhance enhance = Buff.prolong(hero, Enhance.class, Enhance.DURATION);
		enhance.level = Math.max(enhance.level, 1 + hero.lvl / 10);

		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play( Assets.Sounds.EVOKE );
		CellEmitter.center( hero.pos ).burst( Speck.factory( Speck.STAR ), 7 );

		GLog.p( Messages.get(this, "empower") );

		detach( curUser.belongings.backpack );
		updateQuickslot();
		Invisibility.dispel();
		Catalog.countUse(getClass());
		hero.spendAndNext( 1f );
	}

	//the extra levels the hero's equipped weapon or armor have right now (hook in Weapon and Armor buffedLvl)
	public static int boost( Item item ){
		if (!(item instanceof Weapon || item instanceof Armor)) return 0;
		Hero hero = Party.holder(item);
		if (hero == null || !item.isEquipped(hero)) return 0;
		Enhance enhance = hero.buff(Enhance.class);
		return (enhance == null ? 0 : enhance.level) + com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.itemBoost(item); //SHD: pack class buffs (the knight's smithing)
	}

	@Override
	public int value() {
		return Math.round(23 * quantity);
	}

	@Override
	public int energyVal() {
		return 3 * quantity;
	}

	public static class Enhance extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public static final float DURATION = 20f;

		public int level = 0;

		private static final String LEVEL = "level";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(LEVEL, level);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			level = bundle.getInt(LEVEL);
		}

		@Override
		public boolean attachTo(Char target) {
			if (super.attachTo(target)){
				Item.updateQuickslot();
				return true;
			}
			return false;
		}

		@Override
		public void detach() {
			super.detach();
			Item.updateQuickslot();
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1, 0.8f, 0);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", level, dispTurns());
		}
	}
}
