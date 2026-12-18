/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * Xray: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Spell: for a moment shows every item on the floor (an Awareness effect). The fork brewed it from a potion of magical sight and a scroll of foresight; here it only drops.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class Xray extends Spell {

	{
		image = ExtrasSheet.XRAY;
		talentChance = 1/2f;
	}

	@Override
	protected void onCast(Hero hero) {
		Buff.affect(hero, Awareness.class, 2f);

		detach(hero.belongings.backpack);
		GLog.p(Messages.get(this, "xray"));
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.READ);

		updateQuickslot();
		hero.spendAndNext( 1f );
		Catalog.countUse(getClass());
	}

	@Override
	public int value() {
		return Math.round(quantity * 70);
	}

	@Override
	public int energyVal() {
		return 14 * quantity;
	}
}
