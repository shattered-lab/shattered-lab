/*
 * Shattered Lab, content pack "Experienced: Black Mimic".
 * MimicBranch: from Experienced Pixel Dungeon Redone (TrashboxBobylev, GPLv3),
 * based on Shattered Pixel Dungeon (Evan Debenham, GPLv3).
 *
 * Branch 9, depth 27: the Darkened Mimic's boss arena, entered from the Amulet's
 * BLACK action (with Endless cycles enabled) and also available in the Library's
 * Boss arenas gate.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;

public class MimicBranch extends Branch {

	public static final int ID = 9;
	public static final int DEPTH = 27;

	//Return coordinates captured before entering via the Amulet BLACK action
	public static int pendingDepth = -1;
	public static int pendingBranch = 0;
	public static int pendingPos = -1;

	@Override
	public int id() {
		return ID;
	}

	@Override
	public int entryDepth() {
		return DEPTH;
	}

	@Override
	public int lastDepth() {
		return DEPTH;
	}

	@Override
	public Level newLevel(int depth) {
		return depth == DEPTH ? new BlackMimicLevel() : null;
	}

	@Override
	public boolean noTeleport() {
		return true;
	}

	@Override
	public boolean libraryGate() {
		return false;
	}

	@Override
	public int lookRegion(int depth) {
		return 3;
	}

	@Override
	public int signColor() {
		return 0xAA66FF;
	}

	public static void start() {
		if (Dungeon.hero() == null || !Dungeon.hero().isAlive()) return;
		pendingDepth = Dungeon.depth;
		pendingBranch = Dungeon.branch;
		pendingPos = Dungeon.hero().pos;
		Dungeon.generatedLevels.remove(Integer.valueOf(ID * 1000 + DEPTH));
		Level.beforeTransition();
		InterlevelScene.curTransition = new LevelTransition(Dungeon.level, -1,
				LevelTransition.Type.BRANCH_EXIT, DEPTH, ID, LevelTransition.Type.REGULAR_ENTRANCE);
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene(InterlevelScene.class);
	}
}
