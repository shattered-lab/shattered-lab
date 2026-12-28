/*
 * Shattered Lab, content pack "Warped: food, potions & spells".
 * Evolution: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon).
 * Spell: like a scroll of transmutation for melee weapons, but the weapon may move up a tier.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.pantry;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.InventorySpell;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Evolution extends InventorySpell {

	{
		image = PantrySheet.EVOLUTION;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		return item instanceof MeleeWeapon && !(item instanceof Pickaxe);
	}

	@Override
	protected void onItemSelected(Item item) {
		Item result = changeWeapon((MeleeWeapon) item);

		int slot = Dungeon.hero().quickslot.getSlot(item);
		if (item.isEquipped(Dungeon.hero())) {
			item.cursed = false; //to allow it to be unequipped
			if (item instanceof KindOfWeapon && Dungeon.hero().belongings.secondWep() == item) {
				((EquipableItem) item).doUnequip(Dungeon.hero(), false);
				((KindOfWeapon) result).equipSecondary(Dungeon.hero());
			} else {
				((EquipableItem) item).doUnequip(Dungeon.hero(), false);
				((EquipableItem) result).doEquip(Dungeon.hero());
			}
			Dungeon.hero().spend(-Dungeon.hero().cooldown()); //cancel equip/unequip time
		} else {
			item.detach(Dungeon.hero().belongings.backpack);
			if (!result.collect()) {
				Dungeon.level.drop(result, curUser.pos).sprite.drop();
			}
		}
		if (slot != -1
				&& result.defaultAction() != null
				&& !Dungeon.hero().quickslot.isNonePlaceholder(slot)
				&& Dungeon.hero().belongings.contains(result)) {
			Dungeon.hero().quickslot.setSlot(slot, result);
		}
		if (result.isIdentified()) {
			Catalog.setSeen(result.getClass());
			Statistics.itemTypesDiscovered.add(result.getClass());
		}
		Transmuting.show(curUser, item, result);
		curUser.sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);
		GLog.p(Messages.get(this, "evolve"));
	}

	//a quarter of the time the next tier (tier 4 and up stay in the top two), otherwise the same tier
	private static Weapon changeWeapon(MeleeWeapon w) {
		Generator.Category c;
		if (Random.Float() < 0.25f) {
			c = Generator.wepTiers[Math.min(w.tier, 4)];
		} else {
			c = Generator.wepTiers[Math.min(w.tier, 5) - 1];
		}
		Weapon n;
		do {
			n = (Weapon) Generator.randomUsingDefaults(c);
		} while (Challenges.isItemBlocked(n) || n.getClass() == w.getClass());

		n.level(0);
		n.quantity(1);
		int level = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit.transferredLevel( w, n, w.trueLevel() );
		if (level > 0) {
			n.upgrade(level);
		} else if (level < 0) {
			n.degrade(-level);
		}
		n.enchantment = w.enchantment;
		n.curseInfusionBonus = w.curseInfusionBonus;
		n.masteryPotionBonus = w.masteryPotionBonus;
		n.levelKnown = w.levelKnown;
		n.cursedKnown = w.cursedKnown;
		n.cursed = w.cursed;
		n.augment = w.augment;
		n.enchantHardened = w.enchantHardened;
		return n;
	}

	@Override
	public int value() {
		return 90 * quantity;
	}

	@Override
	public int energyVal() {
		return 22 * quantity;
	}
}
