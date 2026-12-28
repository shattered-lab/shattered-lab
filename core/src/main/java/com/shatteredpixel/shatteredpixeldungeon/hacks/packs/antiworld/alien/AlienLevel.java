// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs.HardMob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class AlienLevel extends Level {
	private static final int SIZE=35;
	protected boolean arena(){return false;}
	private int c(int x,int y){return x+y*width();}
	private int ground(){return Random.Int(7)==0?Terrain.EMPTY_DECO:Terrain.EMPTY;}

	@Override protected boolean build(){
		feeling=Feeling.NONE;
		int in,out;
		if(arena()){
			setSize(SIZE,SIZE);
			for(int y=2;y<SIZE-2;y++)for(int x=2;x<SIZE-2;x++)map[c(x,y)]=ground();
			for(int y=5;y<30;y+=3)for(int x=3;x<32;x++){
				if(x!=4&&x!=30&&!(Math.abs(x-17)<=2&&Math.abs(y-17)<=2)) map[c(x,y)]=Terrain.ALIEN_SHELF;
			}
			for(int y=15;y<=19;y++)for(int x=15;x<=19;x++)map[c(x,y)]=Terrain.EMPTY;
			in=c(4,4);out=c(30,30);
		}else{
			RegionalBuilder.Layout layout=DungeonStructureBuilder.buildAlien(Random::Int);
			setSize(layout.width,layout.height);
			for(int i=0;i<length();i++)if(layout.open[i])map[i]=ground();
			for(int p:layout.cover)if(!layout.open[p])map[p]=Terrain.ALIEN_SHELF;
			for(int p:layout.doors)map[p]=Terrain.DOOR;
			for(RegionalBuilder.Chamber room:layout.rooms){
				int y=room.y+1;
				for(int x=room.x+1;x<room.x+room.w-1;x+=2){
					int p=c(x,y);
					if(Random.Int(3)!=0||layout.protectedCell(p)||!layout.open[p]||map[p]!=Terrain.EMPTY)continue;
					layout.open[p]=false;
					if(layout.connected()){map[p]=Terrain.ALIEN_SHELF;layout.reserveCell(p);}
					else layout.open[p]=true;
				}
			}
			in=layout.entry;out=layout.exit;
		}
		map[in]=Terrain.ENTRANCE;
		map[out]=arena()?Terrain.EMPTY:Terrain.EXIT;
		transitions.add(new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE));
		if(!arena())transitions.add(new LevelTransition(this,out,LevelTransition.Type.REGULAR_EXIT));
		return true;
	}

	@Override public int exit(){return arena()?c(30,30):super.exit();}
	private int free(int d){
		ArrayList<Integer> cells=new ArrayList<>();
		for(int p=0;p<length();p++)if(map[p]==Terrain.EMPTY&&HardMob.free(this,p,false)
				&&heaps.get(p)==null&&distance(p,entrance())>=d&&distance(p,exit())>=2)cells.add(p);
		return cells.isEmpty()?-1:Random.element(cells);
	}
	private int population(int base){
		int area=0;
		for(int t:map)if(t==Terrain.EMPTY||t==Terrain.EMPTY_DECO)area++;
		return Math.max(base, Math.min(base*2,Math.round(base*(float)Math.sqrt(area/330d))));
	}
	public static Mob droid(){
		int n=Random.Int(10);
		return n<4?new AlienMobs.Rolling():n<7?new AlienMobs.Linear():n<9?new AlienMobs.Aimed():new AlienMobs.Scatter();
	}
	@Override public Mob createMob(){ return droid(); }
	@Override protected void createMobs(){
		if(arena()){
			if(!((Arena)this).defeated()){
				AlienMobs.Guardian g=new AlienMobs.Guardian();g.pos=c(17,17);mobs.add(g);
			}
		}else for(int i=0;i<population(6);i++){
			int p=free(5);
			if(p>=0){Mob m=createMob();m.pos=p;mobs.add(m);}
		}
	}
	@Override protected void createItems(){
		if(!arena()){
			for(int i=0;i<population(14);i++){
				int p=free(4);if(p<0)break;
				Trap trap=i%14<8?new SummoningTrap():i%14<12?new AlienMobs.Spikes():new AlienMobs.GasTrap();
				trap.visible=i%3!=0;
				Level.set(p,trap.visible?Terrain.TRAP:Terrain.SECRET_TRAP,this);
				setTrap(trap,p);
			}
			for(int i=0;i<3;i++){int p=free(4);if(p>=0)Blob.seed(p,40,AlienGas.class,this);}
			for(int i=0;i<population(3);i++){int p=free(3);if(p>=0)drop(Generator.randomUsingDefaults(),p);}
		}
		for(Item i:itemsToSpawn){int p=free(2);if(p>=0)drop(i,p);}
		itemsToSpawn.clear();
	}
	@Override public int mobLimit(){return 0;}
	@Override public boolean spawnMob(int n){return false;}
	@Override public Actor addRespawner(){return null;}
	@Override public int fallCell(boolean pit){return entrance();}
	@Override public String tilesTex(){return AntiworldAlien.ENV+"tiles_alien.png";}
	@Override public String waterTex(){return Assets.Environment.WATER_CITY;}
	@Override public void playLevelMusic(){
		Music.INSTANCE.play(arena()&&!((Arena)this).defeated()?Assets.Music.CITY_BOSS:Assets.Music.CITY_1,true);
	}
	@Override public String tileName(int tile){return tile==Terrain.ALIEN_SHELF?Messages.get(AlienLevel.class,"shelf"):super.tileName(tile);}
	@Override public String tileDesc(int tile){return tile==Terrain.ALIEN_SHELF?Messages.get(AlienLevel.class,"shelf_desc"):super.tileDesc(tile);}
	protected boolean leave(){
		Branches.toLibrary(Branches.byId(AntiworldDoor.ID));
		return true;
	}
	@Override public boolean activateTransition(Hero h,LevelTransition t){
		if(Dungeon.depth==AlienBranch.FIRST&&t.type==LevelTransition.Type.REGULAR_ENTRANCE&&!locked)return leave();
		return super.activateTransition(h,t);
	}

	public static class Arena extends AlienLevel {
		private boolean defeated;
		public boolean defeated(){return defeated;}
		@Override protected boolean arena(){return true;}

		//A later chapter can override this returned destination in the merged pack.
		protected LevelTransition postVictoryExit(){
			return new LevelTransition(this,exit(),LevelTransition.Type.REGULAR_EXIT,SaucerBranch.FIRST,SaucerBranch.ID,LevelTransition.Type.REGULAR_ENTRANCE);
		}
		protected boolean finishRoute(Hero h,LevelTransition t){
			SaucerBranch.markGuardianDefeated(h);
			com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch saucer=Branches.byId(SaucerBranch.ID);
			if(saucer==null||!saucer.open())return leave();
			t.destDepth=SaucerBranch.FIRST;t.destBranch=SaucerBranch.ID;t.destType=LevelTransition.Type.REGULAR_ENTRANCE;
			return super.activateTransition(h,t);
		}

		@Override public boolean activateTransition(Hero h,LevelTransition t){
			if(!defeated)return false;
			return t.type==LevelTransition.Type.REGULAR_EXIT?finishRoute(h,t):super.activateTransition(h,t);
		}
		public void victory(){
			if(defeated)return;
			defeated=true;
			SaucerBranch.markGuardianDefeated(Dungeon.hero());
			unseal();
			GameScene.bossSlain();
			Level.set(exit(),Terrain.EXIT,this);
			transitions.add(postVictoryExit());
			Game.runOnRenderThread(()->{
				if(Dungeon.level==this){GameScene.updateMap(exit());playLevelMusic();}
			});
		}
		@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("alien_defeated",defeated);}
		@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);defeated=b.getBoolean("alien_defeated");}
	}
}
