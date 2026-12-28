// From Warped Pixel Dungeon by GabriWar (GPLv3), based on Remixed Dungeon by NYRDS.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.*;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.WndBranchGate;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;

public class SpiderBranch extends Branch {

	public static final int ID = 3;
	public static final int FIRST = 6, BOSS = 10, PRISON_DEPTH = 6;

	@Override
	public int id() {
		return ID;
	}

	@Override
	public int entryDepth() {
		return FIRST;
	}

	@Override
	public int lastDepth() {
		return BOSS;
	}

	@Override
	public Level newLevel(int depth) {
		if (depth >= FIRST && depth <= BOSS) return new SpiderNestLevel();
		return null;
	}

	@Override
	public int signColor() {
		return 0xCEADEE;
	}

	@Override
	public int lookRegion(int depth) {
		return 3;
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobRotation(int depth){
		ArrayList<Class<? extends Mob>> mobs = new ArrayList<>(Arrays.asList(
				SpiderServant.class, SpiderServant.class, SpiderServant.class,
				SpiderGuard.class, SpiderExploding.class));
		if (depth >= 8){
			mobs.add(SpiderMind.class);
			mobs.add(SpiderGuard.class);
		}
		if (depth >= 9) mobs.add(SpiderExploding.class);
		return mobs;
	}

	//as the game does for its own branches (mine, vault): scrolls of passage, beacons and the like would
	//compute their floor from the depth and land in the main dungeon
	@Override
	public boolean noTeleport() {
		return true;
	}

	@Override
	public Room mainRoom(int depth) {
		return depth == PRISON_DEPTH && ModRules.on("spider_nest") ? new SpiderNestEntranceRoom() : null;
	}

	@Override
	public void enterFromLibrary(Hero hero, final LevelTransition gate) {
		final Branch branch = this;
		Game.runOnRenderThread(() -> GameScene.show(new WndBranchGate(branch, gate){
			@Override
			protected void onSelect(int index) {
				if (index == 0) WayIn.set(true);
				super.onSelect(index);
			}
		}));
	}

	// ===== the way in and out =====

	//A loop must keep the original way in.
	static void arrived(){
		if (Party.keeper() == null || Dungeon.depth != FIRST || InterlevelScene.mode != InterlevelScene.Mode.DESCEND) return;
		WayIn w = Party.keeper().buff(WayIn.class);
		if (w != null) return;
		WayIn.set(false);
	}

	//true: the hero leaves for the Library (also when the way in is unknown)
	static boolean backToLibrary(){
		WayIn w = Party.keeper() == null ? null : Party.keeper().buff(WayIn.class);
		return w == null || w.library;
	}

	static boolean leave(Level level){
		if (level.locked) return false;
		boolean library = backToLibrary();
		WayIn w = Party.keeper().buff(WayIn.class);
		if (w != null) w.detach();
		if (library){
			Branches.toLibrary(Branches.byId(ID));
			return true;
		}
		return false;
	}

	//how the hero came into the branch; kept on the hero, so it lasts through saves and Lab travel
	public static class WayIn extends Buff {

		{
			revivePersists = true;
		}

		public boolean library;

		static void set(boolean library){
			if (Party.keeper() == null) return;
			WayIn w = Buff.affect(Party.keeper(), WayIn.class);
			w.library = library;
		}

		private static final String LIBRARY = "library";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(LIBRARY, library);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			library = bundle.getBoolean(LIBRARY);
		}
	}
}
