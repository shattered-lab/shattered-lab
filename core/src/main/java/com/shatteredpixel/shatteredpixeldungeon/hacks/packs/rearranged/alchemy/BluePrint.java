/* Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), with Warped PD by GabriWar. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.UpgradeLimit;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.Gun;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class BluePrint extends Item {

	private static final String AC_USE		= "USE";

	{
		image = AlchemySheet.BLUEPRINT;
		defaultAction = AC_USE;
		stackable = false;
		levelKnown = true;

		unique = true;
		bones = false;
	}

	private MeleeWeapon newWeapon;

	public MeleeWeapon target(){
		return newWeapon;
	}

	public BluePrint(MeleeWeapon wep) {
		this.newWeapon = wep;
	}

	public BluePrint() {}

	private static final String NEW_WEAPON	= "newWeapon";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( NEW_WEAPON, newWeapon );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		newWeapon = (MeleeWeapon) bundle.get( NEW_WEAPON );
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_USE)) {
			GameScene.selectItem( itemSelector );
		}
	}

	private MeleeWeapon changeWeapon(MeleeWeapon wep) {
		MeleeWeapon result = this.newWeapon;

		result.level(0);
		result.quantity(1);
		int level = UpgradeLimit.transferredLevel(wep, result, wep.trueLevel());
		if (level > 0) {
			result.upgrade( level );
		} else if (level < 0) {
			result.degrade( -level );
		}

		if (wep instanceof Gun && result instanceof Gun) {
			((Gun) result).barrelMod = ((Gun) wep).barrelMod;
			((Gun) result).magazineMod = ((Gun) wep).magazineMod;
			((Gun) result).bulletMod = ((Gun) wep).bulletMod;
			((Gun) result).weightMod = ((Gun) wep).weightMod;
			((Gun) result).attachMod = ((Gun) wep).attachMod;
			((Gun) result).enchantMod = ((Gun) wep).enchantMod;
			((Gun) result).inscribeMod = ((Gun) wep).inscribeMod;
		}

		result.enchantment = wep.enchantment;
		result.curseInfusionBonus = wep.curseInfusionBonus;
		result.masteryPotionBonus = wep.masteryPotionBonus;
		result.levelKnown = wep.levelKnown;
		result.cursedKnown = wep.cursedKnown;
		result.cursed = wep.cursed;
		result.augment = wep.augment;
		result.enchantHardened = wep.enchantHardened;

		return result;

	}

	private String inventoryTitle(){
		return Messages.get(this, "inv_title");
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (this.newWeapon != null) {
			desc += "\n\n" + Messages.get(this, "item_desc",
					newWeapon.tier,
					newWeapon.trueName(),
					Math.max(0, Math.min(100, 100-20*(newWeapon.tier-1)+10*this.level())),
					Math.max(0, Math.min(100, 100-20*(newWeapon.tier-2)+10*this.level())),
					Math.max(0, Math.min(100, 100-20*(newWeapon.tier-3)+10*this.level())),
					Math.max(0, Math.min(100, 100-20*(newWeapon.tier-4)+10*this.level())),
					Math.max(0, Math.min(100, 100-20*(newWeapon.tier-5)+10*this.level())));
		}

		return newWeapon == null ? desc : desc + "\n\n" + AlchemyRecipes.hint(newWeapon.getClass());
	}

	public float chance(MeleeWeapon weapon){
		return 1 - 0.2f*(newWeapon.tier - weapon.tier) + 0.1f*level();
	}

	protected void onItemSelected(Item item) {
		if (newWeapon == null || !(item instanceof MeleeWeapon)) return;
		MeleeWeapon weapon = (MeleeWeapon)item;
		if (Random.Float() >= chance(weapon)){
			GLog.n(Messages.get(this, "nothing"));
		} else {
			MeleeWeapon result = changeWeapon(weapon);
			if (result != item) {
				int slot = Dungeon.hero().quickslot.getSlot(item);
				if (item.isEquipped(Dungeon.hero())) {
					item.cursed = false; //to allow it to be unequipped
					if (Dungeon.hero().belongings.secondWep() == item){
						weapon.doUnequip(Dungeon.hero(), false);
						result.equipSecondary(Dungeon.hero());
					} else {
						weapon.doUnequip(Dungeon.hero(), false);
						result.doEquip(Dungeon.hero());
					}
					Dungeon.hero().spend(-Dungeon.hero().cooldown()); //cancel equip/unequip time
				} else {
					item.detach(Dungeon.hero().belongings.backpack);
					if (!result.collect()) {
						Dungeon.level.drop(result, Dungeon.hero().pos).sprite.drop();
					}
				}
				if (slot != -1
						&& result.defaultAction() != null
						&& !Dungeon.hero().quickslot.isNonePlaceholder(slot)
						&& Dungeon.hero().belongings.contains(result)){
					Dungeon.hero().quickslot.setSlot(slot, result);
				}
			}
			if (result.isIdentified()){
				Catalog.setSeen(result.getClass());
			}
			Sample.INSTANCE.play(Assets.Sounds.READ);
			Dungeon.hero().spendAndNext(Actor.TICK);
			Transmuting.show(Dungeon.hero(), item, result);
			Dungeon.hero().sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);
			GLog.p( Messages.get(this, "morph") );
		}
		detach(Dungeon.hero().belongings.backpack);

		Catalog.countUse(getClass());
	}

	@Override
	public boolean isUpgradable() {
		return true;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return -1;
	}

	protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return inventoryTitle();
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item instanceof MeleeWeapon;
		}

		@Override
		public void onSelect( Item item ) {

			if (curItem != BluePrint.this){
				return;
			}

			if (item != null && itemSelectable(item)) {
				onItemSelected(item);
			}
		}
	};
}
