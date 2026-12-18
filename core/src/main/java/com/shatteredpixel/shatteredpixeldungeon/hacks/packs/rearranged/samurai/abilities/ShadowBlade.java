/*
 * Shattered Lab, content pack "Re-ARranged: Samurai".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability: for a while the samurai attacks twice as fast for half damage, and half of his hits
 * ignore armor.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.SamuraiClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.SamuraiSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

public class ShadowBlade extends ArmorAbility {

	{
		baseChargeUse = 25f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target){
		Buff.prolong(hero, ShadowBladeTracker.class, ShadowBladeTracker.DURATION);
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.MISS);
		hero.sprite.emitter().burst(ShadowParticle.UP, 10);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	public static float speedFactor(Hero hero){
		return 2f + 0.05f * hero.pointsInTalent(Talent.DOUBLE_BLADE_PRACTICE);
	}

	@Override
	public int icon(){
		return SamuraiClass.ICONS + SamuraiSheet.ICON_SHADOW_BLADE;
	}

	@Override
	public Talent[] talents(){
		return new Talent[]{Talent.DOUBLE_BLADE_PRACTICE, Talent.CRITICAL_SHADOW, Talent.HERBAL_SHADOW, Talent.HEROIC_ENERGY};
	}

	public static class ShadowBladeTracker extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public static final float DURATION = 10f;

		//damage bonus of the critical shadow talent for the hit being made (set when it ignores armor)
		public int pendingBonus = 0;

		@Override
		public int icon(){
			return BuffIndicator.SHADOWS;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0.55f, 0.3f, 0.75f);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}
}
