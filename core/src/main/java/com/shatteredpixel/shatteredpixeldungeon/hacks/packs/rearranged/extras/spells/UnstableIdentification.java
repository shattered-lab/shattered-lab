/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * UnstableIdentification: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Spell: finds out whether an item is cursed, without identifying it. The fork brewed it from an unstable spell and a scroll of identify; here it only drops.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.InventorySpell;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class UnstableIdentification extends InventorySpell {

	{
		image = ExtrasSheet.UNSTABLE_IDENTIFY;
		talentChance = 1/6f;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		return ((item instanceof EquipableItem && !(item instanceof MissileWeapon)) || item instanceof Wand)
				&& !item.isIdentified() && !item.cursedKnown;
	}

	@Override
	protected void onItemSelected(Item item) {
		item.cursedKnown = true;
		if (item.cursed) {
			GLog.n(Messages.get(this, "cursed"));
		} else {
			GLog.p(Messages.get(this, "uncursed"));
		}
		updateQuickslot();
	}

	@Override
	public int value() {
		return Math.round(12 * quantity);
	}

	@Override
	public int energyVal() {
		return 3 * quantity;
	}
}
