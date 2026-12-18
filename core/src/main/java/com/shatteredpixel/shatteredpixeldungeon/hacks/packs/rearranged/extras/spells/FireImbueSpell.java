/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * FireImbueSpell: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Spell: sets your weapon hits on fire for 10 turns (vanilla's Fire Imbue buff); it needs a rest of 200 turns before it can be cast again. The fork brewed it from a dragon's blood elixir and embers; here it only drops.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

public class FireImbueSpell extends Spell {

	{
		image = ExtrasSheet.FIRE_IMBUE;

		talentChance = 0;

		unique = true;
		bones = false;
	}

	@Override
	protected void onCast(Hero hero) {
		if (hero.buff(ImbueCooldown.class) == null) {
			Buff.affect(hero, FireImbue.class).set(10f);
			Buff.affect(hero, ImbueCooldown.class, ImbueCooldown.DURATION);
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play( Assets.Sounds.BURNING );
			hero.sprite.emitter().burst(FlameParticle.FACTORY, 10);

			GLog.p(Messages.get(this, "imbue"));
			Catalog.countUse(getClass());

			detach(hero.belongings.backpack);
			updateQuickslot();
			hero.spendAndNext( 1f );
		} else {
			GLog.w(Messages.get(this, "cooldown"));
		}
	}

	public static class ImbueCooldown extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
			announced = false;
		}

		public static final float DURATION	= 200f;

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0xFF0000);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}
	}

	@Override
	public int value() {
		return 0;
	}
}
