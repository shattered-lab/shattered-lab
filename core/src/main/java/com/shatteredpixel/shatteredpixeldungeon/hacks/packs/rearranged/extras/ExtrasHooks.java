/*
 * Shattered Lab, content pack "Re-ARranged: trinkets, spells & katanas".
 * The entry point of the one-line //SHD hooks in the game's code that a held trinket needs. Each does
 * nothing unless its item is held.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.trinkets.CrystalBall;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.trinkets.MagicalCompass;

public class ExtrasHooks {

	//the hero has arrived on a floor (GameScene)
	public static void onSwitchLevel(){
		Party.forEach(h -> {
			MagicalCompass.onSwitchLevel();
			CrystalBall.onSwitchLevel();
		});
	}
}
