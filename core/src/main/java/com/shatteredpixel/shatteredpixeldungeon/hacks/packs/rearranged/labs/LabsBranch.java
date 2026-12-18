// From Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged and Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.Arrays;

public class LabsBranch extends Branch {

	@Override
	public Document loreDoc(Document regionDoc){
		return independentLore() ? Document.LABS_MEDIC : null;
	}

	@Override
	public boolean independentLore(){
		return !LabsStory.hidden(Document.LABS_MEDIC);
	}

	public static final int ID = 5, FIRST = 21, LAST = 25;
	public int id(){ return ID; }
	public int entryDepth(){ return FIRST; }
	public int lastDepth(){ return LAST; }
	public boolean noTeleport(){ return true; }
	public int signColor(){ return 0xA6DBB7; }

	public Level newLevel(int depth){
		if (depth == LAST) return new LabsBossLevel();
		if (depth >= FIRST && depth < LAST) return new LabsLevel();
		return null;
	}

	static boolean leave(Level level){
		if (level.locked) return false;
		Branches.toLibrary(Branches.byId(ID));
		return true;
	}

	public ArrayList<Class<? extends Mob>> mobRotation(int depth){
		ArrayList<Class<? extends Mob>> mobs;
		switch (depth){
		case 21:
			// 3x soldier, 1x researcher
			mobs = new ArrayList<>(Arrays.asList(
					Soldier.class, Soldier.class, Soldier.class,
					Researcher.class));
			break;
		case 22:
			// 2x Soldier, 2x researcher, 1x suppression
			mobs = new ArrayList<>(Arrays.asList(
					Soldier.class, Soldier.class,
					Researcher.class, Researcher.class,
					Suppression.class));
			break;
		case 23:
			// 2x soldier, 1x researcher, 1x suppression, 1x tank, 1x medic
			mobs = new ArrayList<>(Arrays.asList(
					Soldier.class, Soldier.class,
					Researcher.class,
					Suppression.class,
					Tank.class,
					Medic.class));
			break;
		case 24: default:
			// 1x soldier, 2x researcher, 2x suppression, 1x tank, 2x medic
			mobs = new ArrayList<>(Arrays.asList(
					Soldier.class,
					Researcher.class, Researcher.class,
					Suppression.class, Suppression.class,
					Tank.class,
					Medic.class, Medic.class));
			break;
		}
		for (int i=0; i<mobs.size(); i++){
			if (mobs.get(i)==Soldier.class && Random.Float()<RatSkull.exoticChanceMultiplier()/50f) mobs.set(i,SWAT.class);
		}
		return mobs;
	}
}
