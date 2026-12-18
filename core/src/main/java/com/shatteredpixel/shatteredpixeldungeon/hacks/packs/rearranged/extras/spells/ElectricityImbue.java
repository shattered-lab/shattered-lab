/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * ElectricityImbue: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Spell: for 20 turns your hits also shock enemies next to the target (40% of the damage), and you are immune to electricity and paralysis. The proc is called from Char.attack.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class ElectricityImbue extends Spell {

	{
		image = ExtrasSheet.ELECTRICITY_IMBUE;
		talentChance = 1/3f;
	}

	@Override
	protected void onCast(Hero hero) {
		Buff.affect(hero, ElectricityImbueBuff.class).set(ElectricityImbueBuff.DURATION);
		hero.sprite.operate(hero.pos);
		GLog.p(Messages.get(this, "imbue"));
		Catalog.countUse(getClass());
		detach(hero.belongings.backpack);
		updateQuickslot();
		hero.spendAndNext(1f);
	}

	@Override
	public int value() {
		return Math.round(quantity * 10);
	}

	@Override
	public int energyVal() {
		return 3 * quantity;
	}

	public static class ElectricityImbueBuff extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		public static final float DURATION	= 20f;

		protected float left;

		private static final String LEFT	= "left";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( LEFT, left );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			left = bundle.getFloat( LEFT );
		}

		public void set( float duration ) {
			this.left = duration;
		}

		@Override
		public boolean act() {
			spend(TICK);
			left -= TICK;
			if (left <= 0){
				detach();
			}
			return true;
		}

		//called after a hit of the buff's owner (hook in Char.attack)
		public void proc(Char enemy, int damage){
			if (target.sprite != null) target.sprite.flash();
			if (enemy.sprite != null) enemy.sprite.flash();
			ArrayList<Lightning.Arc> arcs = new ArrayList<>();
			ArrayList<Char> affected = new ArrayList<>();

			Shocking.arc(target, enemy, 2, affected, arcs);

			affected.remove(enemy); //the defender isn't hurt by the lightning
			for (Char ch : affected) {
				if (ch.alignment != target.alignment) {
					ch.damage(Math.round(damage * 0.4f), target);
				}
			}
		}

		@Override
		public int icon() {
			return BuffIndicator.IMBUE;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0xFDFA31);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - left) / DURATION);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString((int)left);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns(left));
		}

		{
			immunities.add( Electricity.class );
			immunities.add( Paralysis.class );
		}

		@Override
		public boolean attachTo(Char target) {
			if (super.attachTo(target)){
				Buff.detach(target, Paralysis.class);
				return true;
			} else {
				return false;
			}
		}
	}
}
