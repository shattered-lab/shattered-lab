/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability "reinforced armor": for 20 turns the gunner blocks 5-20 more damage (10-25 to 25-40 with
 * "extra plate", which also slows him), see GunnerClass.drRoll and speed. The fork's vest buff icon is the
 * game's armor icon here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.GunnerClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.GunnerSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class ReinforcedArmor extends ArmorAbility {

	{
		baseChargeUse = 25f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target){
		Buff.prolong(hero, ReinforcedArmorTracker.class, ReinforcedArmorTracker.DURATION);
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public int icon(){
		return GunnerClass.ICONS + GunnerSheet.ICON_REINFORCED_ARMOR;
	}

	@Override
	public Talent[] talents(){
		return new Talent[]{Talent.BAYONET, Talent.TACTICAL_SIGHT, Talent.PLATE_ADD, Talent.HEROIC_ENERGY};
	}

	public static class ReinforcedArmorTracker extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public static final float DURATION = 20f;

		@Override
		public int icon(){
			return BuffIndicator.ARMOR;
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}

		public int blockingRoll(Hero hero){
			int plate = hero.pointsInTalent(Talent.PLATE_ADD);
			return Random.NormalIntRange(5 + 5 * plate, 20 + 5 * plate);
		}
	}
}
