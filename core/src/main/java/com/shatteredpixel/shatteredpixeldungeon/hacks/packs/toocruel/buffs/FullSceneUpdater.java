// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's FullSceneUpdater (tcpd/actors/buffs/FullSceneUpdater.kt): after a monster of Moles dug through walls, the
// level's flags, walls and the hero's view are rebuilt once, before the hero acts again.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;

public class FullSceneUpdater extends Buff {

	{
		//act before everything, so even the effects update properly
		actPriority = VFX_PRIO + 1;
		revivePersists = true;
	}

	private boolean walls = false;
	private boolean fog = false;

	public static void requestFog(){
		request(false, true);
	}

	public static void requestFull(){
		request(true, true);
	}

	private static void request(boolean walls, boolean fog){
		if (Dungeon.hero() == null) return;
		FullSceneUpdater buff = Buff.affect(Dungeon.hero(), FullSceneUpdater.class);
		if (buff == null) return;
		buff.walls = buff.walls || walls;
		buff.fog = buff.fog || fog;
		buff.timeToNow();
		//a tiny delay, so the buff acts after the current turn; if the hero's cooldown is negative for some reason, right
		//before the hero acts
		buff.spendConstant(Math.min(0.1f, Dungeon.hero().cooldown() - 0.1f));
	}

	@Override
	public boolean act(){
		if (Dungeon.level != null){
			if (walls){
				Dungeon.level.buildFlagMaps();
				Dungeon.level.cleanWalls();
			}
			if (fog){
				Dungeon.observe(Dungeon.level.length());
				GameScene.updateMap();
			}
		}
		walls = fog = false;
		diactivate();
		return true;
	}

	private static final String WALLS = "walls";
	private static final String FOG = "fog";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(WALLS, walls);
		bundle.put(FOG, fog);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		walls = bundle.getBoolean(WALLS);
		fog = bundle.getBoolean(FOG);
	}
}
