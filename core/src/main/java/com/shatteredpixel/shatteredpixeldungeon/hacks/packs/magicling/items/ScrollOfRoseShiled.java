/*
 * Shattered Lab, content pack "Magic Ling: items".
 * ScrollOfRoseShiled: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;

//a stand-alone scroll (the fork's was an exotic scroll): always known, fixed look. The fork's rose shield buff
//made the reader untouchable for 8 turns through a hook in the combat code; the game's own invulnerability
//does the same, so it is used here. The class keeps the fork's spelling of "shield".
public class ScrollOfRoseShiled extends Scroll {

	{
		image = MLItemSheet.SCROLL_ROSE;
		talentChance = 0;
	}

	@Override
	public void reset() {
		super.reset();
		image = MLItemSheet.SCROLL_ROSE;
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void doRead() {
		detach(curUser.belongings.backpack);
		Buff.prolong(curUser, Invulnerability.class, 8f);
		new Flare(5, 32).color(0xFF00FF, true).show(curUser.sprite, 2f);
		identify();
		readAnimation();
	}

	@Override
	public int value() {
		return 60 * quantity;
	}

	@Override
	public int energyVal() {
		return 12 * quantity;
	}
}
