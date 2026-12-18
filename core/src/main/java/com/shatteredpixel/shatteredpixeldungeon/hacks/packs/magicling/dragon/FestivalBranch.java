/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import java.util.ArrayList;
import java.util.Arrays;

public class FestivalBranch extends Branch {
	public static final int ID = 11;
	public int id(){ return ID; }
	public int entryDepth(){ return 11; }
	public int lastDepth(){ return 14; }
	public int lookRegion(int depth){ return 3; }
	public int signColor(){ return 0x7ADFFF; }
	public boolean noTeleport(){ return true; }
	public Level newLevel(int depth){
		return depth>=11 && depth<=14 ? new DragonFestivalMiniLevel() : null;
	}
	public ArrayList<Class<? extends Mob>> mobRotation(int depth){
		return new ArrayList<>(Arrays.asList(PiraLand.class,RiceRat.class));
	}
}
