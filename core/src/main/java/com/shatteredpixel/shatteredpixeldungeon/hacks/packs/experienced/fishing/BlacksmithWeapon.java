/*
 * Shattered Lab, content pack "Experienced: fishing & smithing".
 * BlacksmithWeapon: from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel
 * Dungeon, where the troll blacksmith crafts these crystal weapons. Here they are library-only rewards.
 * Tier 3 base stats (doubled minimum), Duelist abilities cost 2 charges, sold for 2.2x the usual price.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Callback;

public abstract class BlacksmithWeapon extends MeleeWeapon {

	{
		tier = 3;
	}

	@Override
	public int min(int lvl) {
		return  tier*2 +    //base
				lvl*2;      //level scaling
	}

	@Override
	public int max(int lvl) {
		return  5*(tier+1) +    //base
				lvl*(tier+1);   //level scaling
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	@Override
	public int value() {
		return Math.round(super.value()*2.2f);
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	protected static final Callback NOOP = new Callback() {
		@Override
		public void call() {
		}
	};

	//a short marker on a cell, for areas of effect
	protected static void mark(int cell, int color){
		if (Dungeon.hero() == null || Dungeon.hero().sprite == null || Dungeon.hero().sprite.parent == null) return;
		if (cell < 0 || cell >= Dungeon.level.length()) return;
		TargetedCell tc = new TargetedCell();
		tc.reset(cell, 0);
		tc.hardlight(color);
		Dungeon.hero().sprite.parent.add(tc);
	}

	protected String prompt(){
		return Messages.get(MeleeWeapon.class, "prompt");
	}
}
