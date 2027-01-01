/*
 * Shattered Lab, content pack "Antiworld: Archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * MemoryBranch: branch 25, one floor (depth 21, as in the fork), the memory of the Archaeologist's quest. The
 * strange rooms on floors 16 to 24 lead into it, and so does the Antiworld gate of the Library.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

public class MemoryBranch extends Branch {

	public static final int ID = 25, DEPTH = 21;

	@Override public int id(){ return ID; }
	@Override public int entryDepth(){ return DEPTH; }
	@Override public boolean libraryGate(){ return false; }
	@Override public boolean noTeleport(){ return true; }
	@Override public int signColor(){ return AntiworldDoor.COLOR; }

	@Override
	public Level newLevel(int depth){
		return depth == DEPTH ? new ArchaeologyMemoryLevel() : null;
	}

	@Override
	public Image icon(){
		return new Image(ArchaeologistSheet.LORE_FIXTURES, LoreFixture.GOLD_STATUE * 16, 0, 16, 16);
	}

	//a strange room on one floor in ten, floors 16 to 24 without the boss's
	@Override
	public Room mainRoom(int depth){
		if (depth < 16 || depth > 24 || Dungeon.bossLevel(depth) || Dungeon.daily || Dungeon.dailyReplay || Random.Int(10) != 0) return null;
		return new LoreRoom(Random.Int(LoreRoom.KINDS));
	}
}
