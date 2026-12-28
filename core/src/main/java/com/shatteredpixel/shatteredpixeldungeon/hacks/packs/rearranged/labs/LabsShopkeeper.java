/* Re-ARranged Pixel Dungeon by Hoto-Mocha, based on ARranged PD (GPLv3). */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class LabsShopkeeper extends Shopkeeper {
	@Override
	public String chatText(){
		return Dungeon.hero().buff(AscensionChallenge.class) != null ? super.chatText() : Messages.get(this, "talk_labs");
	}
}
