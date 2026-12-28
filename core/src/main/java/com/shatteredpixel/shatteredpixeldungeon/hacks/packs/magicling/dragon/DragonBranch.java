/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.WndBranchGate;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

public class DragonBranch extends Branch {
	public static boolean slain(){
		return com.shatteredpixel.shatteredpixeldungeon.SPDSettings.getBoolean("shd_dragon_slain",false);
	}

	static LevelTransition wayOut(Level level, int pos){
		return new LevelTransition(level,pos,LevelTransition.Type.BRANCH_ENTRANCE,PRISON_DEPTH,0,LevelTransition.Type.BRANCH_EXIT);
	}

	public static final int ID = 8;
	public static final int FIRST = 7, BOSS = 9, PRISON_DEPTH = 9;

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
		if (depth == BOSS) return new LaveCavesBossLevel();
		if (depth >= FIRST && depth < BOSS) return new DragonCaveLevel();
		return null;
	}

	@Override
	public int signColor() {
		return 0xFF6A3A;
	}

	@Override
	public int lookRegion(int depth) {
		return 3;
	}

	@Override
	public boolean noTeleport() {
		return true;
	}

	@Override
	public Room mainRoom(int depth) {
		return depth == PRISON_DEPTH && ModRules.on("dragon_cave_room") ? new DragonCaveRoom() : null;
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

	static void arrived(){
		if (Party.keeper() == null || Dungeon.depth != FIRST || InterlevelScene.mode != InterlevelScene.Mode.DESCEND) return;
		WayIn w = Party.keeper().buff(WayIn.class);
		if (w != null) return;
		WayIn.set(false);
	}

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
