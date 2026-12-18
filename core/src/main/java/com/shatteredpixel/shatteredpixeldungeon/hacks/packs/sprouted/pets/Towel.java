/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * items/Towel.java. Ten uses; each wipes Bleeding and Ooze off the hero, or off the pet standing next to
 * them, and takes no time. The fork counted the uses in the item's level (a "+10 towel"); here they are a
 * counter shown on the icon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class Towel extends Item {

	public static final String AC_APPLY = "APPLY";
	public static final String AC_APPLY_PET = "APPLY_PET";

	public static final int USES = 10;

	{
		image = PetSheet.TOWEL;
		unique = true;
		defaultAction = AC_APPLY;
	}

	public int uses = USES;

	//the hero's pet if it stands next to the hero
	static PET petNear(Hero hero){
		PET pet = PET.current();
		return pet != null && Dungeon.level.adjacent(pet.pos, hero.pos) ? pet : null;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_APPLY);
		if (petNear(hero) != null) actions.add(AC_APPLY_PET);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_APPLY)){
			wipe(hero, hero);
		} else if (action.equals(AC_APPLY_PET)){
			PET pet = petNear(hero);
			if (pet != null) wipe(hero, pet);
		}
	}

	private void wipe(Hero hero, Char ch){
		Buff.detach(ch, Bleeding.class);
		Buff.detach(ch, Ooze.class);
		GLog.w(Messages.get(this, "apply"));
		uses--;
		updateQuickslot();
		if (uses <= 0){
			detach(hero.belongings.backpack);
			GLog.w(Messages.get(this, "end"));
		}
	}

	@Override
	public String status() {
		return Integer.toString(uses);
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 500 * quantity;
	}

	private static final String USES_KEY = "uses";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(USES_KEY, uses);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		uses = bundle.contains(USES_KEY) ? bundle.getInt(USES_KEY) : USES;
	}
}
