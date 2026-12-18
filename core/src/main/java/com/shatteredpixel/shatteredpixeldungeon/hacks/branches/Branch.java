/*
 * Shattered Lab
 * A branch: levels that a content pack hangs off the dungeon. The game keys every level by two numbers,
 * Dungeon.depth and Dungeon.branch; the main dungeon is branch 0, the vanilla quest areas (mine, vault)
 * are branch 1, and content packs own branch 2 and up (ContentPack.branches()).
 *
 * A branch only says which level class each of its depths has, and how the Library gate, loading screen,
 * monster rotation and teleports treat it. The vanilla hooks are in Branches.
 *
 * Branch ids are part of save file names (depthN-branchM.dat) and of Dungeon.generatedLevels: never change
 * or reuse one once released. Depths of a branch must stay
 * inside 0..29 (Dungeon.seedForDepth).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.branches;

import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public abstract class Branch {

	public Document loreDoc(Document regionDoc){ return regionDoc; }
	public boolean independentLore(){ return false; }


	//the pack that registered the branch (set by Branches); its switch shows or hides the Library gate
	ContentPack pack;

	public ContentPack pack(){
		return pack;
	}

	//the branch number (Dungeon.branch), 2 or more, unique, never changed once released
	public abstract int id();

	//the depth the Library gate leads to: the branch's first floor
	public abstract int entryDepth();

	//the last depth of the branch (one-floor branches end where they start)
	public int lastDepth(){
		return entryDepth();
	}

	//a new level for a depth of this branch, or null if the branch has no floor there (a dead end)
	public abstract Level newLevel(int depth);

	//texts, in the pack's bundle under the branch's class path: title (gate window), desc (gate window),
	//sign (the sign over the gate in the Library)
	public String title(){
		return Messages.get(this, "title");
	}

	public String desc(){
		return Messages.get(this, "desc");
	}

	public String sign(){
		return Messages.get(this, "sign");
	}

	//colour of the gate sign
	public int signColor(){
		return 0xFFCC66;
	}

	//picture in the gate window
	public Image icon(){
		return pack != null ? pack.icon() : Icons.get(Icons.STAIRS);
	}

	//true: the Library has a gate to the branch while the pack is on
	public boolean libraryGate(){
		return true;
	}

	//whether the branch is there now: by default while its pack is on (a shared gate, as the Antiworld door,
	//is open while any of the branches behind it is)
	public boolean open(){
		return pack == null || com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs.enabled(pack);
	}

	//the hero stepped on the branch's gate in the Library: a window with the description and "enter"
	public void enterFromLibrary(Hero hero, final LevelTransition gate){
		Game.runOnRenderThread(() -> GameScene.show(new WndBranchGate(this, gate)));
	}

	//a room for main dungeon floor `depth` while the pack is on, or null: a second way into the branch, as
	//the mine's entrance in the caves. A new room each call; it may use Random (it is made while the floor
	//is built). Floors made with the pack off keep no such room.
	public Room mainRoom(int depth){
		return null;
	}

	//the region (1 sewers .. 5 halls) whose loading art the branch shows; by default the one of the depth
	public int lookRegion(int depth){
		return Math.max(1, Math.min(5, (depth + 4) / 5));
	}

	//monsters of a depth of this branch (what MobSpawner.standardMobRotation gives for main floors), or
	//null to keep the game's rotation for the depth. Random may be used: it is called while a level spawns.
	public ArrayList<Class<? extends Mob>> mobRotation(int depth){
		return null;
	}

	//true: scrolls of passage, beacons, cursed wands and the like can't move the hero between floors here.
	//Use it for branches past depth 26 or levels that must be left their own way: those items compute
	//their target floor from the depth and would land in the main dungeon.
	public boolean noTeleport(){
		return false;
	}

	//true: the Lab's own travel (floor lift, library card) works here even where noTeleport() is true
	public boolean labTravel(){
		return true;
	}

	//an enemy died on a floor of this branch (hook in Mob.die, after its loot): arena rewards and the like
	public void onEnemyDeath(Mob mob, Object cause){
	}

	//the connection room (corridor) of a depth of this branch, or null to keep the game's random choice for
	//the depth. A new room each call; it may use Random (it is made while the floor is built).
	public com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom connectionRoom(int depth){
		return null;
	}
}
