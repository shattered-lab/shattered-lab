/*
 * Shattered Lab, content pack "Re-ARranged: Samurai".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability: for a while the samurai deals and takes more physical damage.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.SamuraiClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai.SamuraiSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

public class Awake extends ArmorAbility {

	{
		baseChargeUse = 35f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target){
		Buff.prolong(hero, AwakeTracker.class, duration(hero));
		if (hero.hasTalent(Talent.INSURANCE)){
			Buff.affect(hero, Barrier.class).setShield(10 * hero.pointsInTalent(Talent.INSURANCE));
		}
		SpellSprite.show(hero, SpellSprite.BERSERK);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		GameScene.flash(0x80FF0000);

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	public static float duration(Hero hero){
		return 10f + 5f * hero.pointsInTalent(Talent.AWAKE_DURATION);
	}

	//damage factor of plain attacks between an awake samurai and his enemies, both ways
	public static float damageFactor(Hero hero){
		return 1.2f + 0.2f * hero.pointsInTalent(Talent.AWAKE_LIMIT);
	}

	@Override
	public int icon(){
		return SamuraiClass.ICONS + SamuraiSheet.ICON_AWAKE;
	}

	@Override
	public Talent[] talents(){
		return new Talent[]{Talent.AWAKE_LIMIT, Talent.AWAKE_DURATION, Talent.INSURANCE, Talent.HEROIC_ENERGY};
	}

	public static class AwakeTracker extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public static final float DURATION = 30f;

		@Override
		public int icon(){
			return BuffIndicator.FURY;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(1f, 0.3f, 0.1f);
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}
}
