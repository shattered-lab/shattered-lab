/*
 * Shattered Lab, content pack "Re-ARranged: Gunner".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability "riot" (rampage): for 5 turns the gunner shoots twice as fast (GunTalents.bulletDelay).
 * As in the fork's code: the fork's text said 10 turns and half bullet damage, but its code gave 5 turns
 * (DURATION / 2) and dropped the halved damage (a Math.round whose result was not used), so shots kept
 * their full damage. The texts here say what the code does. The number of "concentrated shot" extensions
 * left is saved with the buff (the fork reset it on load).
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
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Riot extends ArmorAbility {

	{
		baseChargeUse = 25f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target){
		Buff.prolong(hero, RiotTracker.class, RiotTracker.DURATION / 2f);
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.MISS);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public int icon(){
		return GunnerClass.ICONS + GunnerSheet.ICON_RIOT;
	}

	@Override
	public Talent[] talents(){
		return new Talent[]{Talent.HASTE_MOVE, Talent.SHOT_CONCENTRATION, Talent.ROUND_PRESERVE, Talent.HEROIC_ENERGY};
	}

	public static class RiotTracker extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public static final float DURATION = 10f;

		public int extensionsLeft = 10;

		//"concentrated shot": a bullet that hits may add a turn, at most 10 times
		public void extend(Hero hero){
			if (Random.Float() < 0.25f * hero.pointsInTalent(Talent.SHOT_CONCENTRATION) && extensionsLeft > 0){
				spend(1);
				extensionsLeft--;
			}
		}

		@Override
		public int icon(){
			return BuffIndicator.THROWN_WEP;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0.2f, 1f, 0.2f);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (DURATION / 2f - visualcooldown()) / (DURATION / 2f));
		}

		private static final String EXTENSIONS = "extensionsLeft";

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(EXTENSIONS, extensionsLeft);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			if (bundle.contains(EXTENSIONS)) extensionsLeft = bundle.getInt(EXTENSIONS);
		}
	}
}
