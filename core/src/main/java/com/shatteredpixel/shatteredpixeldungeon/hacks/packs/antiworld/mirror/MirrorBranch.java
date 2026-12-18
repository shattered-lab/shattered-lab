/*
 * Shattered Lab, content pack "Antiworld: Mirror".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * MirrorBranch: branch 18, the fork's Mirror route (its branch 3), depths 21 to 25: four floors of the Mirror
 * and You's floor. It has no gate of its own: the Antiworld door of the Library leads to its first floor, and
 * the first floor's stairs up lead back to that door, as does the way out that opens on floor 25 once You
 * is beaten. The game's floor-to-floor teleports would land in the main dungeon, so they are off here; the
 * Lab's own travel works.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror;

import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.Image;

public class MirrorBranch extends Branch {

	public static final int ID = 18;
	public static final int FIRST = 21, LAST = 25;

	@Override
	public int id(){
		return ID;
	}

	@Override
	public int entryDepth(){
		return FIRST;
	}

	@Override
	public int lastDepth(){
		return LAST;
	}

	//a floor not made yet while the pack is off is a dead end, as a missing floor is
	@Override
	public Level newLevel( int depth ){
		if (depth < FIRST || depth > LAST || !open()) return null;
		return depth == LAST ? new MirrorBossLevel() : new MirrorLevel();
	}

	@Override
	public boolean libraryGate(){
		return false;
	}

	@Override
	public boolean noTeleport(){
		return true;
	}

	@Override
	public int signColor(){
		return AntiworldDoor.COLOR;
	}

	//the Mirror has no lore pages (the fork turns the region's off), and the halls' do not belong here
	@Override
	public Document loreDoc( Document regionDoc ){
		return null;
	}

	@Override
	public Image icon(){
		return AntiworldMirror.youIcon();
	}
}
