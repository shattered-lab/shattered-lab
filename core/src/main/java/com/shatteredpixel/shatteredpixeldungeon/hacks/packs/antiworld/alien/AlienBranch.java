// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien;

import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.Image;

public class AlienBranch extends Branch {
	public static final int ID=21, FIRST=21, LAST=25;
	@Override public int id(){return ID;}
	@Override public int entryDepth(){return FIRST;}
	@Override public int lastDepth(){return LAST;}
	@Override public boolean libraryGate(){return false;}
	@Override public boolean noTeleport(){return true;}
	@Override public int signColor(){return AntiworldDoor.COLOR;}
	@Override public Document loreDoc(Document regionDoc){return null;}
	@Override public Image icon(){return new Image(AntiworldAlien.SPRITES+"alien_rolling.png",0,0,16,16);}
	@Override public Level newLevel(int depth){
		if(depth<FIRST||depth>LAST||!open())return null;
		return depth==LAST?new AlienLevel.Arena():new AlienLevel();
	}
}
