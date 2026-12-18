/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability: the Adventurer reads a magic treasure map. He senses the items of the floor, and for 20
 * turns he is lucky: enemies he kills drop extra loot (the game's luck of the Lucky enchantment).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Foresight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.Identification;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

public class TreasureMap extends ArmorAbility {

	{
		baseChargeUse = 50f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		Sample.INSTANCE.play( Assets.Sounds.READ );
		Buff.prolong(hero, Awareness.class, Awareness.DURATION);
		Buff.prolong(hero, LuckTracker.class, LuckTracker.DURATION * (1 + 0.2f * hero.pointsInTalent(Talent.LONG_LUCK)));
		if (hero.hasTalent(Talent.FORESIGHT)) {
			Buff.prolong(hero, Foresight.class, 5f * hero.pointsInTalent(Talent.FORESIGHT));
		}
		Dungeon.observe();

		hero.sprite.parent.add( new Identification( hero.sprite.center().offset( 0, -16 ) ) );

		hero.busy();
		if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).read();

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public int icon() {
		return AdventurerClass.ICONS + AdventurerSheet.ICON_TREASUREMAP;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.LONG_LUCK, Talent.FORESIGHT, Talent.GOLD_HUNTER, Talent.HEROIC_ENERGY};
	}

	//lucky: enemies the Adventurer kills drop extra loot
	public static class LuckTracker extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public static final float DURATION = 20f;

		@Override
		public int icon() {
			return BuffIndicator.BLESS;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.2f, 1f, 0.2f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}

	//gold hunter: gold picked up while lucky makes the next attack stronger
	public static class GoldTracker extends Buff {
		{
			type = buffType.POSITIVE;
		}
	}
}
