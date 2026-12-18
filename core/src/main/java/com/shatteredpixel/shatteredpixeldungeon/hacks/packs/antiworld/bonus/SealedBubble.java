/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * SealedBubble: a sphere of air that red blood cells drop in the Pulsating Place. In the fork it is breathed
 * under water for 20 oxygen, only while the Flooded dungeon rule is active.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules.Flood;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules.Oxygen;
import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class SealedBubble extends Item {

	{
		image = BonusSheet.SEALED_BUBBLE;
		stackable = true;
	}

	private static final String BREATHE = "BREATHE";

	@Override
	public ArrayList<String> actions(Hero hero){
		ArrayList<String> actions = super.actions(hero);
		if (Flood.active(Dungeon.level)) actions.add(BREATHE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action){
		super.execute(hero, action);
		if (BREATHE.equals(action) && Flood.active(Dungeon.level) && hero.belongings.contains(this)){
			detach(hero.belongings.backpack);
			Buff.affect(hero, Oxygen.class).change(20);
			hero.spendAndNext(1f);
		}
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}
}
