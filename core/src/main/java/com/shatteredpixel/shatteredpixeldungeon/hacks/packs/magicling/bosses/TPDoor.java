// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;

public class TPDoor extends NPC {
	{
		spriteClass = TPDoorSprites.class;
		state = PASSIVE;
		properties.add(Property.IMMOVABLE);
	}
	public boolean isInvulnerable(Class effect) { return true; }

	public boolean interact(Char c) {
		if (!Party.isHero(c))
			return false;
		boolean back = Dungeon.level instanceof MiniChestMazeLevel;
		Game.runOnRenderThread(
		    ()
		        -> GameScene.show(new WndOptions(name(), Messages.get(this, back ? "return" : "prompt"),
		            Messages.get(this, "enter"), Messages.get(this, "stay")) {
			    protected void onSelect(int i) {
				    if (i == 0)
					    travel();
			    }
		    }));
		return true;
	}

	public void travel() {
		boolean back = Dungeon.level instanceof MiniChestMazeLevel;
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = Dungeon.depth;
		InterlevelScene.returnBranch = back ? (Dungeon.depth == 9 ? 12 : 0) : MiniChestMazeLevel.Gate.ID;
		InterlevelScene.returnPos = back ? ColdChestBossLevel.STARTPOS : -1;
		ShatteredPixelDungeon.switchScene(InterlevelScene.class);
	}
}
