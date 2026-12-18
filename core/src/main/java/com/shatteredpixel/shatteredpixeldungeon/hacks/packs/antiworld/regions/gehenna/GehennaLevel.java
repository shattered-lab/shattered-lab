// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.RegionRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.Mutation;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GehennaLevel extends PrisonLevel {
	public static final String TILES="environment/packs/antiworld_regions/gehenna/tiles_gehenna.png";
	public static final String WATER="environment/packs/antiworld_regions/gehenna/water_gehenna.png";
	public static final String MUSIC="music/packs/antiworld_regions/apd_gehenna_prison.ogg";
	private GehennaQuest.RoomVariant localQuest;
	{ color1=0x8a4430; color2=0xc47640; }

	@Override public String tilesTex() { return TILES; }
	@Override public String waterTex() { return WATER; }
	@Override public void playLevelMusic() { Music.INSTANCE.play(MUSIC,true); }
	@Override public void updateWandmakerQuestMusic() {}
	@Override protected int nTraps() { return 2*super.nTraps(); }
	@Override protected Class<?>[] trapClasses() { return new Class<?>[]{BurningTrap.class,BlazingTrap.class,GrippingTrap.class,PoisonDartTrap.class,BearTrap.class}; }
	@Override protected float[] trapChances() { return new float[]{5,2,4,3,4}; }

	@Override protected ArrayList<Room> questRooms(ArrayList<Room> rooms) {
		localQuest=null;
		if (!RegionRule.gehennaQuestSpawned && Dungeon.depth>6 && Dungeon.depth<10 && Random.Int(10-Dungeon.depth)==0) {
			localQuest=Random.Int(2)==0?new GehennaQuest.DevilGarden():new GehennaQuest.PutridCrypt();
			rooms.add(localQuest);
		}
		return rooms;
	}

	@Override protected void spawnQuestWandmaker() {
		if(localQuest==null) return;
		ArrayList<Integer> cells=new ArrayList<>();
		for(int y=roomEntrance.top+1;y<roomEntrance.bottom;y++) for(int x=roomEntrance.left+1;x<roomEntrance.right;x++) {
			int p=x+y*width();
			if(p!=entrance() && passable[p] && !solid[p] && traps.get(p)==null && heaps.get(p)==null && findMob(p)==null) cells.add(p);
		}
		if(cells.isEmpty()) return;
		GehennaQuest.Wandmaker npc=new GehennaQuest.Wandmaker();
		npc.pos=Random.element(cells); npc.garden=localQuest instanceof GehennaQuest.DevilGarden;
		mobs.add(npc);
		RegionRule.gehennaQuestSpawned=true;
	}

	@Override public Mob createMob() { return replace(super.createMob()); }

	public static Mob replace(Mob mob) {
		Mob result;
		if (mob.getClass()==Skeleton.class && Random.Int(2)==0) result=new BurntSkeleton();
		else if (mob.getClass()==DM100.class && Random.Int(2)==0) result=new DM50();
		else if (mob.getClass()==Thief.class) result=new AngryThief();
		else return mob;
		for(ChampionEnemy champion:mob.buffs(ChampionEnemy.class)) { mob.remove(champion); champion.attachTo(result); }
		Mutation mutation=mob.buff(Mutation.class);
		if(mutation!=null) { mob.remove(mutation); mutation.attachTo(result); }
		return result;
	}

	@Override protected void createItems() {
		super.createItems();
		placeContainer(Heap.Type.IRON_MAIDEN);
		if(Random.Int(3)==0) placeContainer(Heap.Type.IMPOSSIBLE_CHEST);
	}

	private void placeContainer(Heap.Type type) {
		int p=randomDropCell(StandardRoom.class);
		if(p>=0 && p!=entrance() && p!=exit() && heaps.get(p)==null && findMob(p)==null && traps.get(p)==null)
			drop(new Gold(type==Heap.Type.IRON_MAIDEN ? Random.IntRange(30,80) : 1),p).type=type;
	}

	public static boolean maidenTrap(Heap h) {
		if (!(Dungeon.level instanceof GehennaLevel) || Random.Int(2)!=0) return false;
		for(int o:PathFinder.NEIGHBOURS9) {
			int p=h.pos+o;
			if(Dungeon.level.insideMap(p) && Dungeon.level.passable[p] && Actor.findChar(p)==null) {
				Skeleton skeleton=new Skeleton();
				skeleton.pos=p;
				GameScene.add(skeleton);
				h.destroy();
				return true;
			}
		}
		return false;
	}
}
