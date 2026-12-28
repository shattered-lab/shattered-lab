// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class SaucerLevel extends Level {
	private static final int SIZE=35;
	private final ArrayList<Integer> rewards=new ArrayList<>();
	private final HashSet<Integer> sealedVaults=new HashSet<>();
	public boolean arenaFloor(){return false;}
	protected int c(int x,int y){return x+y*width();}

	private void fixture(RegionalBuilder.Layout layout,int cell,int tile){
		if(layout.protectedCell(cell)||!layout.open[cell]||map[cell]!=Terrain.EMPTY)return;
		if((Terrain.flags[tile]&Terrain.SOLID)==0){map[cell]=tile;return;}
		layout.open[cell]=false;
		if(layout.connected()){map[cell]=tile;layout.reserveCell(cell);}
		else layout.open[cell]=true;
	}

	@Override protected boolean build(){
		feeling=Feeling.NONE;
		rewards.clear();sealedVaults.clear();
		int in,out;
		if(arenaFloor()){
			setSize(SIZE,SIZE);in=c(2,32);out=c(32,2);
			for(int y=2;y<33;y++)for(int x=2;x<33;x++)map[c(x,y)]=Terrain.EMPTY;
		}else{
			RegionalBuilder.Layout lo=DungeonStructureBuilder.buildSaucer(Random::Int);
			setSize(lo.width,lo.height);
			for(int p=0;p<length();p++)if(lo.open[p])map[p]=Terrain.EMPTY;
			for(int p:lo.cover)if(!lo.open[p])map[p]=Terrain.SAUCER_PANEL;
			for(int p:lo.doors)map[p]=Terrain.DOOR;
			in=lo.entry;out=lo.exit;
			for(RegionalBuilder.Chamber room:lo.rooms){
				fixture(lo,c(room.x+1,room.y+1),Terrain.SAUCER_PANEL);
				fixture(lo,c(room.x+room.w-2,room.y+1),Terrain.SAUCER_GARDEN);
				fixture(lo,c(room.x+1,room.y+room.h-2),Terrain.SAUCER_REMAINS);
			}
			int count=Random.IntRange(1,2);
			for(int i=0;i<count;i++){
				RegionalBuilder.Annex a=lo.annex(8,Random::Int);
				if(a==null)break;
				RegionalBuilder.Chamber b=a.bounds;
				for(int y=b.y+1;y<b.y+b.h-1;y++)for(int x=b.x+1;x<b.x+b.w-1;x++){
					int p=c(x,y);map[p]=Terrain.EMPTY;sealedVaults.add(p);lo.reserveCell(p);
				}
				map[a.door]=Random.Int(2)==0?Terrain.SAUCER_GLASS:Terrain.SAUCER_METAL;
				rewards.add(b.center(width()));
			}
		}
		map[in]=Terrain.ENTRANCE;map[out]=arenaFloor()?Terrain.EMPTY:Terrain.EXIT;
		if(Dungeon.depth==SaucerBranch.FIRST){
			transitions.add(new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE,
					AlienBranch.LAST,AlienBranch.ID,LevelTransition.Type.REGULAR_EXIT));
		}else transitions.add(new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE));
		if(!arenaFloor())transitions.add(new LevelTransition(this,out,LevelTransition.Type.REGULAR_EXIT));
		return true;
	}
	@Override public int exit(){return arenaFloor()?c(32,2):super.exit();}
	private int free(){
		ArrayList<Integer> cells=new ArrayList<>();
		for(int p=0;p<length();p++)if(!sealedVaults.contains(p)&&map[p]==Terrain.EMPTY&&findMob(p)==null
				&&heaps.get(p)==null&&plants.get(p)==null&&distance(p,entrance())>3)cells.add(p);
		return cells.isEmpty()?-1:Random.element(cells);
	}
	@Override public int randomDestination(Char ch){
		for(int n=0;n<8;n++){int p=super.randomDestination(ch);if(!sealedVaults.contains(p))return p;}
		return entrance();
	}
	@Override public Mob createMob(){
		switch(Random.Int(5)){
			case 0:return new SaucerMobs.Crawler();
			case 1:return new SaucerMobs.Jumper();
			case 2:return new SaucerMobs.Spitter();
			case 3:return new SaucerMobs.Builder();
			default:return new SaucerMobs.Vendor();
		}
	}
	@Override protected void createMobs(){
		if(arenaFloor()){
			if(!((Arena)this).defeated()){
				Mob boss=new SaucerMobs.Commander();boss.pos=c(17,5);mobs.add(boss);
			}
		}else{
			int area=0;for(int t:map)if(t==Terrain.EMPTY)area++;
			int n=Math.max(8,Math.min(16,Math.round(8*(float)Math.sqrt(area/300d))));
			for(int i=0;i<n;i++){int p=free();if(p>=0){Mob m=createMob();m.pos=p;mobs.add(m);}}
		}
	}
	@Override protected void createItems(){
		if(!arenaFloor()){
			for(int p:rewards)drop(Generator.randomUsingDefaults(),p);
			for(int i=0;i<4;i++){int p=free();if(p>=0)drop(new Bomb().quantity(i<2?3:2),p);}
			for(int i=0;i<4;i++){int p=free();if(p>=0){
				Plant f=i%2==0?new SaucerPlants.Cosmo():new SaucerPlants.Light();f.pos=p;plants.put(p,f);
			}}
			for(int i=0;i<4;i++){int p=free();if(p>=0)drop(i%2==0?new SaucerPlants.Cosmo.Seed():new SaucerPlants.Light.Seed(),p);}
		}
		for(Item i:itemsToSpawn){int p=free();if(p>=0)drop(i,p);}
		itemsToSpawn.clear();
	}
	@Override public int mobLimit(){return 0;}
	@Override public boolean spawnMob(int n){return false;}
	@Override public Actor addRespawner(){return null;}
	@Override public int fallCell(boolean pit){return entrance();}
	@Override public String tilesTex(){return AntiworldAlien.ENV+"tiles_saucer.png";}
	@Override public String waterTex(){return Assets.Environment.WATER_CITY;}
	@Override public void playLevelMusic(){
		Music.INSTANCE.play(arenaFloor()&&!((Arena)this).defeated()?Assets.Music.CITY_BOSS:Assets.Music.CITY_1,true);
	}
	@Override public String tileName(int t){return t>=Terrain.SAUCER_GLASS&&t<=Terrain.SAUCER_REMAINS?Messages.get(SaucerLevel.class,"tile_"+t):super.tileName(t);}
	@Override public String tileDesc(int t){return t>=Terrain.SAUCER_GLASS&&t<=Terrain.SAUCER_REMAINS?Messages.get(SaucerLevel.class,"tile_"+t+"_desc"):super.tileDesc(t);}
	@Override public void storeInBundle(Bundle b){
		super.storeInBundle(b);b.put("saucer_vaults",sealedVaults.stream().mapToInt(Integer::intValue).toArray());
	}
	@Override public void restoreFromBundle(Bundle b){
		super.restoreFromBundle(b);sealedVaults.clear();for(int p:b.getIntArray("saucer_vaults"))sealedVaults.add(p);
	}

	public static class Arena extends SaucerLevel {
		private boolean defeated;
		public boolean defeated(){return defeated;}
		@Override public boolean arenaFloor(){return true;}
		protected boolean finishRoute(Hero h,LevelTransition t){
			SaucerBranch.markCommanderDefeated(h);
			if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor.ReactorBranch.enter(h)) return true; //SHD
			Branches.toLibrary(Branches.byId(AntiworldDoor.ID));
			return true;
		}
		@Override public boolean activateTransition(Hero h,LevelTransition t){
			if(!defeated)return false;
			return t.type==LevelTransition.Type.REGULAR_EXIT?finishRoute(h,t):super.activateTransition(h,t);
		}
		public void victory(){
			if(defeated)return;
			defeated=true;unseal();GameScene.bossSlain();
			SaucerBranch.markCommanderDefeated(Dungeon.hero());
			Level.set(exit(),Terrain.EXIT,this);
			transitions.add(new LevelTransition(this,exit(),LevelTransition.Type.REGULAR_EXIT,0,0,LevelTransition.Type.REGULAR_ENTRANCE));
			Game.runOnRenderThread(()->{
				if(Dungeon.level==this){GameScene.updateMap(exit());playLevelMusic();}
			});
		}
		@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("saucer_defeated",defeated);}
		@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);defeated=b.getBoolean("saucer_defeated");}
	}
}
