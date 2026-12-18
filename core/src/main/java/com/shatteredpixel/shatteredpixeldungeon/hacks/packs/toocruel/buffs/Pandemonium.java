// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Pandemonium (tcpd/actors/buffs/Pandemonium.kt): after an attack the hero's weapon may be transmuted (5%,
// +5% after each attack that didn't do it); a used wand and a thrown weapon that hit may be transmuted (10%, +10%);
// the spirit bow turns into a random thrown weapon of the floor's tiers.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.PityRandom;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util.TcItems;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.watabou.utils.Bundle;

public class Pandemonium extends Buff implements TcBuffs.AttackProc {

	{
		revivePersists = true;
	}

	public static final float WEP_CHANCE_BASE = 0.05f;
	public static final float WEP_CHANCE_INCREMENT = 0.05f;
	public static final float RANGED_CHANCE_BASE = 0.1f;
	public static final float RANGED_CHANCE_INCREMENT = 0.1f;

	private final PityRandom weaponRandom = new PityRandom(WEP_CHANCE_BASE, WEP_CHANCE_INCREMENT);
	private final PityRandom wandRandom = new PityRandom(RANGED_CHANCE_BASE, RANGED_CHANCE_INCREMENT);
	private final PityRandom misRandom = new PityRandom(RANGED_CHANCE_BASE, RANGED_CHANCE_INCREMENT);

	@Override
	public boolean attachTo(Char target){
		if (!(target instanceof Hero)) return false;
		return super.attachTo(target);
	}

	public void wandUsed(Wand wand){
		if (!wandRandom.roll()) return;
		Hero hero = (Hero) target;
		MagesStaff staff = hero.belongings.getItem(MagesStaff.class);
		if (staff != null && staffWand(staff) == wand){
			Item changed = TcItems.changeItem(wand);
			if (!(changed instanceof Wand)) return;
			Wand newWand = (Wand) changed;
			newWand.level(0);
			newWand.identify();
			newWand.curCharges = 0;
			TcItems.showItemTransmuted(hero, wand, newWand);
			staff.imbueWand(newWand, null);
		} else {
			TcItems.transmuteInventoryItem(wand, hero);
		}
	}

	private static java.lang.reflect.Field staffWand;

	//the wand in the staff (MagesStaff has no getter for it; the fork added one)
	private static Wand staffWand(MagesStaff staff){
		try {
			if (staffWand == null){
				staffWand = MagesStaff.class.getDeclaredField("wand");
				staffWand.setAccessible(true);
			}
			return (Wand) staffWand.get(staff);
		} catch (Exception e){
			throw new RuntimeException(e);
		}
	}

	public MissileWeapon missileUsed(MissileWeapon missile){
		if (misRandom.roll()){
			Item changed = TcItems.changeItem(missile);
			if (changed instanceof MissileWeapon){
				TcItems.showItemTransmuted((Hero) target, missile, changed);
				return (MissileWeapon) changed;
			}
		}
		return missile;
	}

	public void spiritBowUsed(SpiritBow bow){
		if (!misRandom.roll()) return;
		Hero hero = (Hero) target;
		MissileWeapon mis = TcItems.randomMissile();
		mis.quantity(1);
		bow.detach(hero.belongings.backpack);
		mis.collect();
		mis.upgrade(bow.level());
		if (bow.enchantment != null) mis.enchant();
		TcItems.showItemTransmuted(hero, bow, mis);
	}

	@Override
	public void attackProc(Char enemy, int damage){
		Hero hero = (Hero) target;
		if (!weaponRandom.roll()) return;
		KindOfWeapon weapon = hero.belongings.attackingWeapon();
		//thrown weapons have their own roll
		if (weapon instanceof MissileWeapon) return;
		//a weapon used for an ability rerolls alone
		if (weapon != null && weapon == hero.belongings.abilityWeapon){
			reroll(weapon);
		} else {
			reroll(hero.belongings.weapon(), hero.belongings.secondWep());
		}
	}

	private void reroll(Item... items){
		Hero hero = (Hero) target;
		for (Item item : items){
			if (item != null) TcItems.transmuteInventoryItem(item, hero);
		}
	}

	//for tests
	public float weaponChance(){
		return weaponRandom.chance;
	}

	private static final String WEP_REROLL_CHANCE = "weapon_reroll_chance";
	private static final String WAND_REROLL_CHANCE = "wand_reroll_chance";
	private static final String MISSILE_REROLL_CHANCE = "missile_reroll_chance";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(WEP_REROLL_CHANCE, weaponRandom.chance);
		bundle.put(WAND_REROLL_CHANCE, wandRandom.chance);
		bundle.put(MISSILE_REROLL_CHANCE, misRandom.chance);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		weaponRandom.chance = bundle.getFloat(WEP_REROLL_CHANCE);
		wandRandom.chance = bundle.getFloat(WAND_REROLL_CHANCE);
		if (bundle.contains(MISSILE_REROLL_CHANCE)) misRandom.chance = bundle.getFloat(MISSILE_REROLL_CHANCE);
	}
}
