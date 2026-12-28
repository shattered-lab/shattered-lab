/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability angel wing: the Medic flies at three times her speed for 20 turns (Hero.speed asks
 * MedicClass.speedFactor).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.abilities;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class AngelWing extends ArmorAbility {

	{
		baseChargeUse = 25f;
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		Buff.prolong(hero, AngelWingBuff.class, AngelWingBuff.DURATION);
		if (hero.hasTalent(Talent.ANGELS_BLESS)) {
			Buff.affect(hero, Bless.class, 10*hero.pointsInTalent(Talent.ANGELS_BLESS));
		}
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(Actor.TICK);

		armor.charge -= chargeUse(hero);
		Item.updateQuickslot();
		Invisibility.dispel();
	}

	@Override
	public int icon() {
		return MedicClass.ICONS + MedicSheet.ICON_ANGEL_WING;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.LIGHT_LIKE_FEATHER, Talent.ANGELS_BLESS, Talent.HEALING_WING, Talent.HEROIC_ENERGY};
	}

	public static class AngelWingBuff extends FlavourBuff {

		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		public static final float DURATION = 20f;

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )) {
				target.flying = true;
				Roots.detach( target, Roots.class );
				return true;
			} else {
				return false;
			}
		}

		@Override
		public void detach() {
			target.flying = false;
			super.detach();
			if (Party.of(this) != null && Party.of(this).hasTalent(Talent.LIGHT_LIKE_FEATHER)) {
				Buff.affect(Party.of(this), ElixirOfFeatherFall.FeatherBuff.class, 2*Party.of(this).pointsInTalent(Talent.LIGHT_LIKE_FEATHER));
			}
			//only press tiles if we're current in the game screen
			if (ShatteredPixelDungeon.scene() instanceof GameScene) {
				Dungeon.level.occupyCell( target );
			}
		}

		@Override
		public void fx( boolean on ) {
			if (on) target.sprite.add(CharSprite.State.LEVITATING);
			else target.sprite.remove(CharSprite.State.LEVITATING);
		}

		@Override
		public int icon() {
			return BuffIndicator.LEVITATION;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight(1f, 1f, 0);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}
}
