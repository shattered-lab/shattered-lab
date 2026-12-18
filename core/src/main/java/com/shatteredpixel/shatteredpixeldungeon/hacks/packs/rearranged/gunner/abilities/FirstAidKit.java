/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability "first aid kit": heals 20 health over time, 1 per turn (more and faster with talents), and
 * with "therapeutic bandages" cures some ailments.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.GunnerClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.GunnerSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.watabou.noosa.audio.Sample;

public class FirstAidKit extends ArmorAbility {

	{
		baseChargeUse = 50f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target){
		Buff.affect(hero, Healing.class).setHeal(20 + 5 * hero.pointsInTalent(Talent.ADDITIONAL_MEDS), 0,
				1 + hero.pointsInTalent(Talent.FASTER_HEALING));
		int bandage = hero.pointsInTalent(Talent.THERAPEUTIC_BANDAGE);
		if (bandage >= 1){
			Buff.detach(hero, Vertigo.class);
			Buff.detach(hero, Weakness.class);
		}
		if (bandage >= 2){
			Buff.detach(hero, Slow.class);
			Buff.detach(hero, Vulnerable.class);
		}
		if (bandage >= 3){
			Buff.detach(hero, Blindness.class);
			Buff.detach(hero, Cripple.class);
		}
		if (bandage == 4){
			Buff.detach(hero, Poison.class);
			Buff.detach(hero, Bleeding.class);
		}
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		hero.sprite.emitter().burst(LeafParticle.GENERAL, 10);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public int icon(){
		return GunnerClass.ICONS + GunnerSheet.ICON_FIRST_AID_KIT;
	}

	@Override
	public Talent[] talents(){
		return new Talent[]{Talent.ADDITIONAL_MEDS, Talent.THERAPEUTIC_BANDAGE, Talent.FASTER_HEALING, Talent.HEROIC_ENERGY};
	}
}
