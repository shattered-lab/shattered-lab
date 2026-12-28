/*
 * Shattered Lab, content pack "Warped: Frozen Caves".
 * FrozenBranch: from Warped Pixel Dungeon (GabriWar, GPLv3, based on Shattered Pixel Dungeon by Evan
 * Debenham), which ported the region from Unleashed Pixel Dungeon (FthrNature). Branch 2 as in the fork:
 * ice cave floors at depths 21 to 24 and the demon lord's hall at 25.
 *
 * Two ways in: the Library gate, and (as in the fork) an icy opening on Halls floor 22 (FrozenEntranceRoom,
 * added through Branches.mainRooms). The way back out, up the first floor's stairs or through the hall's
 * door after the demon lord, leads where the hero came from (WayIn).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.WndBranchGate;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.ClayGolem;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.ColdSpirit;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a.KoboldIcemancer;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b.Yeti;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;

public class FrozenBranch extends Branch {

	public static final int ID = 2;
	public static final int FIRST = 21;
	public static final int GUARDIAN = 23;
	public static final int BOSS = 25;
	//the Halls floor with the icy opening
	public static final int HALLS_DEPTH = 22;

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
		if (depth >= FIRST && depth < BOSS) return new FrozenLevel();
		if (depth == BOSS) return new FrozenBossLevel();
		return null;
	}

	@Override
	public int signColor() {
		return 0x8FD8FF;
	}

	//caves loading art: the floors are ice caves
	@Override
	public int lookRegion(int depth) {
		return 3;
	}

	//the fork's frozen roster: wolf packs, with the cold monsters of the Warped monster packs while those
	//packs are on (a wolf takes the place of each one that is off)
	@Override
	public ArrayList<Class<? extends Mob>> mobRotation(int depth) {
		boolean a = packOn("warped_mobs_a"), b = packOn("warped_mobs_b");
		return new ArrayList<>(Arrays.asList(
				BrownWolf.class, BrownWolf.class,
				GrayWolf.class, GrayWolf.class,
				b ? Yeti.class : BrownWolf.class,
				a ? ClayGolem.class : GrayWolf.class,
				a ? ColdSpirit.class : BrownWolf.class,
				a ? KoboldIcemancer.class : GrayWolf.class));
	}

	static boolean packOn(String id){
		ContentPack p = Packs.byId(id);
		return p != null && Packs.enabled(p);
	}

	//as the game does for its own branches (mine, vault): scrolls of passage, beacons and the like would
	//compute their floor from the depth and land in the main dungeon
	@Override
	public boolean noTeleport() {
		return true;
	}

	//the opening on Halls floor 22
	@Override
	public Room mainRoom(int depth) {
		return depth == HALLS_DEPTH ? new FrozenEntranceRoom() : null;
	}

	@Override
	public void enterFromLibrary(Hero hero, final LevelTransition gate) {
		final Branch branch = this;
		Game.runOnRenderThread(() -> GameScene.show(new WndBranchGate(branch, gate){
			@Override
			protected void onSelect(int index) {
				if (index == 0) WayIn.set(true, true);
				super.onSelect(index);
			}
		}));
	}

	// ===== the way in and out =====

	//called by the branch levels when the hero arrives (Dungeon.switchLevel): coming down onto the first
	//floor from outside, the way in is the Library if its gate marked it, the Halls otherwise
	static void arrived(){
		if (Party.keeper() == null || Dungeon.depth != FIRST || InterlevelScene.mode != InterlevelScene.Mode.DESCEND) return;
		WayIn w = Party.keeper().buff(WayIn.class);
		if (w != null && w.pending) w.pending = false;
		else WayIn.set(false, false);
	}

	//true: the hero leaves for the Library (also when the way in is unknown)
	static boolean backToLibrary(){
		WayIn w = Party.keeper() == null ? null : Party.keeper().buff(WayIn.class);
		return w == null || w.library;
	}

	//up the first floor's stairs or out of the demon lord's hall: false lets the level take the transition
	//(to the opening on Halls floor 22)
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
		//set by the Library gate until the hero arrives on the first floor
		public boolean pending;

		static void set(boolean library, boolean pending){
			if (Party.keeper() == null) return;
			WayIn w = Buff.affect(Party.keeper(), WayIn.class);
			w.library = library;
			w.pending = pending;
		}

		private static final String LIBRARY = "library", PENDING = "pending";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(LIBRARY, library);
			bundle.put(PENDING, pending);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			library = bundle.getBoolean(LIBRARY);
			pending = bundle.getBoolean(PENDING);
		}
	}
}
