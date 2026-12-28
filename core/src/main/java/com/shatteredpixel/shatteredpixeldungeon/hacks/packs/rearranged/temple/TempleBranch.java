package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.temple;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

public class TempleBranch extends Branch {
	public static final int ID = 6, TEMPLE = 14, CHASM = 15;
	public int id(){ return ID; }
	public int entryDepth(){ return TEMPLE; }
	public int lastDepth(){ return CHASM; }
	public boolean noTeleport(){ return true; }
	public int signColor(){ return 0xFFDE77; }
	public Room mainRoom(int depth){ return depth == TEMPLE ? new TempleGateRoom() : null; }

	public Level newLevel(int depth){
		if (depth == TEMPLE) return new TempleNewLevel();
		if (depth == CHASM) return new TempleChasmLevel();
		return null;
	}

	@Override
	public void enterFromLibrary(Hero hero, LevelTransition gate){
		Game.runOnRenderThread(() -> GameScene.show(new WndBranchGate(this,gate){
			protected void onSelect(int index){
				if (index == 0) Buff.detach(hero, CaveDoor.class);
				super.onSelect(index);
			}
		}));
	}

	// The mine and temple can have distinct doors on the same Caves floor.
	public static boolean enter(Level caves, LevelTransition t){
		if (caves.locked || !Branches.gateOpen(Branches.byId(ID))) return false;
		Buff.affect(Party.keeper(),CaveDoor.class).cell = t.cell();
		Branches.enter(Branches.byId(ID),t);
		return true;
	}

	static boolean leave(Level level){
		if (level.locked) return false;
		CaveDoor door = Party.keeper().buff(CaveDoor.class);
		if (door == null){
			Branches.toLibrary(Branches.byId(ID));
		} else {
			Level.beforeTransition();
			InterlevelScene.mode = InterlevelScene.Mode.RETURN;
			InterlevelScene.returnDepth = TEMPLE;
			InterlevelScene.returnBranch = 0;
			InterlevelScene.returnPos = door.cell;
			door.detach();
			Game.switchScene(InterlevelScene.class);
		}
		return true;
	}

	public static class CaveDoor extends Buff {
		int cell;
		{ revivePersists = true; }
		public void storeInBundle(Bundle b){
			super.storeInBundle(b);
			b.put("door",cell);
		}
		public void restoreFromBundle(Bundle b){
			super.restoreFromBundle(b);
			cell = b.getInt("door");
		}
	}
}
