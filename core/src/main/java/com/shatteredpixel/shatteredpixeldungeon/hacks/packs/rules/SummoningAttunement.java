/*
 * Shattered Lab
 * Mod rule of the pack "Summoning: staffs" (from Summoning Pixel Dungeon by TrashboxBobylev, GPLv3): the hero
 * starts the run with 1 more attunement, so two cheap minions fit from the start. Offered with the pack (its
 * rules()), as attunement only matters with the pack's staffs. No game hook: the pack's Attunement adds bonus().
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;

public class SummoningAttunement extends ModRule {

	public static final String ID = "summoning_attunement";

	@Override
	public String id(){
		return ID;
	}

	//extra attunement for the whole run while the rule is on
	public static float bonus(){
		return ModRules.on(ID) ? 1f : 0f;
	}
}
