/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * Plutonium: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Radioactive ore found in an ideal bag: picking it up poisons the hero.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class Plutonium extends Item {

	{
		image = LootSheet.PLUTONIUM;
		stackable = true;
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		irradiate(hero);
		return super.doPickUp(hero, pos);
	}

	//also used by treasure bags, which hand items over without doPickUp
	public void irradiate(Hero hero) {
		Buff.affect(hero, Poison.class).set(hero.HT / 6f);
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public int value() {
		return 66 * quantity;
	}
}
