// SPDX-License-Identifier: GPL-3.0-or-later
// Ported from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

public class JasgBranch extends Branch {

	public static final int ID = 24, FIRST = 6, LAST = 10;
	@Override public int id(){ return ID; }
	@Override public int entryDepth(){ return FIRST; }
	@Override public int lastDepth(){ return LAST; }
	@Override public boolean libraryGate(){ return false; }
	@Override public boolean noTeleport(){ return true; }
	@Override public int signColor(){ return AntiworldDoor.COLOR; }
	@Override public Image icon(){ return AntiworldJasg.playerIcon(); }
	@Override public Document loreDoc(Document regionDoc){ return null; }

	@Override public Level newLevel(int depth){
		if(depth < FIRST || depth > LAST || !open()) return null;
		return depth == LAST ? new JasgBossLevel() : new JasgLevel();
	}

	//A saved, invisible origin marker. JASG has two entry points, not two branches.
	public static class FromLibrary extends Buff {
		{ revivePersists = true; }
	}
	public static void markLibraryEntry(Branch b, Hero h){
		if(b instanceof JasgBranch && h != null && h.isAlive()) Buff.affect(h,FromLibrary.class);
	}
	public static boolean returnToLibrary(Hero h){
		FromLibrary marker = h.buff(FromLibrary.class);
		if(marker == null) return false;
		marker.detach();
		Branches.toLibrary(Branches.byId(AntiworldDoor.ID));
		return true;
	}

	//Call after the Ice Golem's successful Hard-mode defeat (not when it is simply generated).
	public static boolean offerAfterIceGolem(boolean hard){
		Hero h = Dungeon.hero();
		Level l = Dungeon.level;
		Branch b = Branches.byId(ID);
		if(!hard || h==null || !h.isAlive() || l==null || Dungeon.depth!=5 || Dungeon.branch!=0
				|| Dungeon.daily || Dungeon.dailyReplay || b==null || !b.open()) return false;
		for(LevelTransition t:l.transitions) if(t.destBranch==ID) return false;
		int best=-1,dist=Integer.MAX_VALUE;
		for(int c=0;c<l.length();c++){
			if(!l.insideMap(c)||!l.passable[c]||l.solid[c]||l.getTransition(c)!=null||l.heaps.get(c)!=null
					||l.traps.get(c)!=null||l.plants.get(c)!=null||Actor.findChar(c)!=null) continue;
			if(l.map[c]!=Terrain.EMPTY && l.map[c]!=Terrain.EMPTY_DECO && l.map[c]!=Terrain.EMPTY_SP) continue;
			int d=l.distance(c,h.pos);
			if(d<dist){best=c;dist=d;}
		}
		if(best<0) return false;
		l.transitions.add(new LevelTransition(l,best,LevelTransition.Type.BRANCH_EXIT,
				FIRST,ID,LevelTransition.Type.REGULAR_ENTRANCE));
		Level.set(best,Terrain.EXIT,l);
		final int cell=best;
		Game.runOnRenderThread(()->{if(Dungeon.level==l)GameScene.updateMap(cell);});
		GLog.i(Messages.get(JasgBranch.class,"opens"));
		return true;
	}
}
