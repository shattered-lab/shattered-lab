/*
 * Shattered Lab, content pack "Summoning: items".
 * ArcaneCatalyst: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: reads a random scroll of the game's regular set. (The fork's list also had its scroll of attunement.)
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.*;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.HashMap;

public class ArcaneCatalyst extends Spell {

	{
		image = SummonSheet.ARCANE_CATALYST;
	}

	private static final HashMap<Class<? extends Scroll>, Float> SCROLL_CHANCES = new HashMap<>();
	static {
		SCROLL_CHANCES.put(ScrollOfIdentify.class, 3f);
		SCROLL_CHANCES.put(ScrollOfRemoveCurse.class, 2f);
		SCROLL_CHANCES.put(ScrollOfMagicMapping.class, 2f);
		SCROLL_CHANCES.put(ScrollOfMirrorImage.class, 2f);
		SCROLL_CHANCES.put(ScrollOfRecharging.class, 2f);
		SCROLL_CHANCES.put(ScrollOfLullaby.class, 2f);
		SCROLL_CHANCES.put(ScrollOfRetribution.class, 2f);
		SCROLL_CHANCES.put(ScrollOfRage.class, 2f);
		SCROLL_CHANCES.put(ScrollOfTeleportation.class, 2f);
		SCROLL_CHANCES.put(ScrollOfTransmutation.class, 1f);
	}

	@Override
	protected void onCast(Hero hero) {
		detach(curUser.belongings.backpack);
		updateQuickslot();

		Scroll s = Reflection.newInstance(Random.chances(SCROLL_CHANCES));
		s.anonymize();
		curItem = s;
		s.doRead();
	}

	@Override
	public int value() {
		return 58 * quantity;
	}

	@Override
	public int energyVal() {
		return 8 * quantity;
	}
}
