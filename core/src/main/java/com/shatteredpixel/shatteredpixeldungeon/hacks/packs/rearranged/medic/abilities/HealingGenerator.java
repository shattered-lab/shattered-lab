/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability regenerator: for 20 turns every attack of the Medic heals her allies, more the closer they
 * are. The fork's own regenerator icon is replaced by the game's herbal healing icon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class HealingGenerator extends ArmorAbility {

	{
		baseChargeUse = 35f;
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		Buff.affect(hero, RegenBuff.class, RegenBuff.DURATION + 5*hero.pointsInTalent(Talent.DURABLE_GEN));

		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
	}

	@Override
	public int icon() {
		return MedicClass.ICONS + MedicSheet.ICON_HEAL_GENERATOR;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.HEALING_AMP, Talent.SHIELD_GEN, Talent.DURABLE_GEN, Talent.HEROIC_ENERGY};
	}

	public static class RegenBuff extends FlavourBuff {

		public static final float DURATION = 20f;

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon() {
			return BuffIndicator.HERB_HEALING;
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}

		//called on every attack of the hero (MedicClass.attackProc)
		public void attackProc() {
			if (!(target instanceof Hero)) {
				detach();
				return;
			}

			Hero hero = (Hero) target;
			int affected = 0;
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (mob.alignment == Char.Alignment.ALLY) {
					//10 at the hero's cell, so 8 for an ally next to her
					int healAmt = Math.max((2*hero.pointsInTalent(Talent.HEALING_AMP) + 10) - 2*Dungeon.level.distance(hero.pos, mob.pos), 0);
					//allies at full health are not healed and do not count
					if (healAmt > 0 && mob.HP < mob.HT) {
						MedicHooks.heal(mob, healAmt);
						affected++;
					}
				}
			}

			if (affected > 0 && hero.hasTalent(Talent.SHIELD_GEN)) {
				affected = Math.min(affected, 8);
				for (int i = 0; i < affected; i++) {
					Barrier barrier = Buff.affect(hero, Barrier.class);
					//shielding stops at 80% of max health
					if (barrier.shielding() + hero.pointsInTalent(Talent.SHIELD_GEN) > Math.round(hero.HT*0.8f)) {
						barrier.setShield(Math.round(hero.HT*0.8f));
					} else {
						barrier.incShield(hero.pointsInTalent(Talent.SHIELD_GEN));
					}
				}
			}
		}
	}
}
