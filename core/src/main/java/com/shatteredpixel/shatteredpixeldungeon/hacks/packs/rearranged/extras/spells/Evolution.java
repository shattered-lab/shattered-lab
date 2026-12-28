/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * Evolution: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * Spell: turns a melee weapon into a random other one of the same tier (a quarter of the time of the tier above), keeping its upgrades and enchantment. The fork brewed it from a scroll of transmutation and an unstable spell; here it only drops. Taken from vanilla's transmutation code.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.spells;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.InventorySpell;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class Evolution extends InventorySpell {

	{
		image = ExtrasSheet.EVOLUTION;

		unique = true;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		//melee weapons, except the mage's staff (it has no tier) and the pickaxe in a mining level
		return item instanceof MeleeWeapon && !(item instanceof MagesStaff)
				&& !(item instanceof Pickaxe && Dungeon.level instanceof MiningLevel);
	}

	@Override
	protected void onItemSelected(Item item) {

		Item result = changeItem(item);

		if (result == null){
			//This shouldn't ever trigger
			GLog.n( Messages.get(this, "nothing") );
			curItem.collect( curUser.belongings.backpack );
		} else {
			if (item.isEquipped(Dungeon.hero())) {
				item.cursed = false; //to allow it to be unequipped
				int slot = Dungeon.hero().quickslot.getSlot(item);
				if (item instanceof KindOfWeapon && Dungeon.hero().belongings.secondWep() == item){
					((EquipableItem) item).doUnequip(Dungeon.hero(), false);
					((KindOfWeapon) result).equipSecondary(Dungeon.hero());
				} else {
					((EquipableItem) item).doUnequip(Dungeon.hero(), false);
					((EquipableItem) result).doEquip(Dungeon.hero());
				}
				Dungeon.hero().spend(-Dungeon.hero().cooldown()); //cancel equip/unequip time
				if (slot != -1 && !Dungeon.hero().quickslot.isNonePlaceholder(slot) && Dungeon.hero().belongings.contains(result)){
					Dungeon.hero().quickslot.setSlot(slot, result);
				}
			} else {
				int slot = Dungeon.hero().quickslot.getSlot(item);
				item.detach(Dungeon.hero().belongings.backpack);
				if (!result.collect()) {
					Dungeon.level.drop(result, curUser.pos).sprite.drop();
				}
				if (slot != -1
						&& !Dungeon.hero().quickslot.isNonePlaceholder(slot)
						&& Dungeon.hero().belongings.contains(result)){
					Dungeon.hero().quickslot.setSlot(slot, result);
				}
			}
			if (result.isIdentified()){
				Catalog.setSeen(result.getClass());
				Statistics.itemTypesDiscovered.add(result.getClass());
			}
			Transmuting.show(curUser, item, result);
			curUser.sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);
			GLog.p( Messages.get(this, "evolve") );
		}
	}

	public static Item changeItem( Item item ){
		return item instanceof MeleeWeapon ? changeWeapon((Weapon) item) : null;
	}

	private static Weapon changeWeapon( Weapon w ) {

		int tier = ((MeleeWeapon)w).tier;
		Generator.Category c;
		if (Random.Float() < 0.25f) {
			//one tier up (tier 4 and 5 weapons give tier 5 ones)
			c = Generator.wepTiers[Math.min(tier, 4)];
		} else {
			//the same tier
			c = Generator.wepTiers[Math.max(0, Math.min(tier, 5) - 1)];
		}

		Weapon n;
		int tries = 0;
		do {
			n = (Weapon) Reflection.newInstance(c.classes[Random.chances(c.probs)]);
			tries++;
		} while ((Challenges.isItemBlocked(n) || n.getClass() == w.getClass()) && tries < 50);
		if (n.getClass() == w.getClass()) return null;

		n.level(0);
		n.quantity(1);
		int level = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit.transferredLevel( w, n, w.trueLevel() );
		if (level > 0) {
			n.upgrade( level );
		} else if (level < 0) {
			n.degrade( -level );
		}

		n.enchantment = w.enchantment;
		n.curseInfusionBonus = w.curseInfusionBonus;
		n.masteryPotionBonus = w.masteryPotionBonus;
		n.levelKnown = w.levelKnown;
		n.cursedKnown = w.cursedKnown;
		n.cursed = w.cursed;
		n.augment = w.augment;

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
