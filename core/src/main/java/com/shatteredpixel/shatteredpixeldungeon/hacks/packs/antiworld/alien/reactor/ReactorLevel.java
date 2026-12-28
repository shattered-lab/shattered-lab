// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from Antiworld Pixel Dungeon by artstrnv-code.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs.HardMob;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;

public class ReactorLevel extends Level {
    private final Set<Integer> moved=new HashSet<>();
    private int seconds=7;
    private volatile float remaining=7;
    protected boolean arena(){return false;}
    protected boolean finished(){return false;}
    public boolean timed(){return !finished();}
    private int cell(int x,int y){return x+y*width();}
    @Override protected boolean build(){
        feeling=Feeling.NONE;int in,out;
        if(arena()){
            setSize(35,35);
            for(int y=2;y<33;y++)for(int x=2;x<33;x++)map[cell(x,y)]=Terrain.EMPTY;
            in=cell(2,32);out=cell(32,2);
        }else{
            RegionalBuilder.Layout layout=ReactorBuilder.build(Random::Int);
            setSize(layout.width,layout.height);
            for(int i=0;i<length();i++)if(layout.open[i])map[i]=Terrain.EMPTY;
            in=layout.entry;out=layout.exit;
            ArrayList<Integer> sites=new ArrayList<>();
            for(int p=0;p<length();p++)if(map[p]==Terrain.EMPTY&&distance(p,in)>3&&distance(p,out)>3)sites.add(p);
            for(int i=0;i<42&&!sites.isEmpty();i++){
                int p=Random.element(sites),tile=ReactorLiquids.ELECTRO+Random.Int(3);
                for(int q:AlienGeometry.square(p,Random.Int(2),width(),height()))if(map[q]==Terrain.EMPTY&&distance(q,in)>3&&distance(q,out)>3)map[q]=tile;
            }
            for(int i=0;i<24&&!sites.isEmpty();i++){int p=Random.element(sites);if(map[p]==Terrain.EMPTY)map[p]=ReactorLiquids.REMAINS;}
        }
        map[in]=Terrain.ENTRANCE;map[out]=arena()?Terrain.EMPTY:Terrain.EXIT;
        if(Dungeon.depth==ReactorBranch.FIRST)transitions.add(new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE,
                ReactorBranch.SAUCER_BOSS_DEPTH,ReactorBranch.SAUCER_ID,LevelTransition.Type.REGULAR_EXIT));
        else transitions.add(new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE));
        if(!arena())transitions.add(new LevelTransition(this,out,LevelTransition.Type.REGULAR_EXIT));
        return true;
    }
    @Override public int exit(){return arena()?cell(32,2):super.exit();}
    private int free(){
        ArrayList<Integer> cells=new ArrayList<>();
        for(int p=0;p<length();p++)if(map[p]==Terrain.EMPTY&&HardMob.free(this,p,false)&&heaps.get(p)==null&&distance(p,entrance())>4)cells.add(p);
        return cells.isEmpty()?-1:Random.element(cells);
    }
    @Override public Mob createMob(){
        switch(Random.Int(5)){
            case 0:return new ReactorMobs.ThirdArm();
            case 1:return new ReactorMobs.Atomic();
            case 2:return new ReactorMobs.Cleaner();
            case 3:return new ReactorMobs.Temporal();
            default:return new ReactorMobs.SlimedSkeleton();
        }
    }
    @Override protected void createMobs(){
        if(arena()){
            ReactorMobs.Survivor boss=new ReactorMobs.Survivor();boss.pos=cell(17,9);mobs.add(boss);
        }else{
            int area=0;for(int t:map)if(ReactorLiquids.floor(t))area++;
            int count=Math.max(9,Math.min(18,Math.round(9*(float)Math.sqrt(area/500d))));
            for(int i=0;i<count;i++){int p=free();if(p<0)break;Mob m=i==0?new ReactorMobs.Atomic():i==1?new ReactorMobs.Cleaner():createMob();m.pos=p;mobs.add(m);}
        }
    }
    @Override protected void createItems(){
        if(!arena())for(int i=0;i<5;i++){int p=free();if(p>=0)drop(Generator.randomUsingDefaults(),p);}
        for(Item i:itemsToSpawn){int p=free();if(p>=0)drop(i,p);}itemsToSpawn.clear();
    }
    @Override public int mobLimit(){return 0;}
    @Override public boolean spawnMob(int n){return false;}
    @Override public Actor addRespawner(){return null;}
    @Override public int fallCell(boolean pit){return entrance();}
    @Override public String tilesTex(){return AntiworldAlien.ENV+"tiles_reactor.png";}
    @Override public String waterTex(){return Assets.Environment.WATER_CITY;}
    @Override public void playLevelMusic(){Music.INSTANCE.play(arena()&&!finished()?Assets.Music.CITY_BOSS:Assets.Music.CITY_1,true);}
    @Override public String tileName(int t){return t>=ReactorLiquids.ELECTRO&&t<=ReactorLiquids.REMAINS?Messages.get(ReactorLevel.class,"tile_"+t):super.tileName(t);}
    @Override public String tileDesc(int t){return t>=ReactorLiquids.ELECTRO&&t<=ReactorLiquids.REMAINS?Messages.get(ReactorLevel.class,"tile_"+t+"_desc"):super.tileDesc(t);}
    void markMoved(int id){moved.add(id);}
    public int interval(){
        int nearby=0;
        for(Mob m:mobs)if(m instanceof ReactorMobs.Temporal&&m.isAlive()&&Party.anyHero(h->distance(m.pos,h.pos)<=3))nearby++;
        return Math.max(2,seconds-2*nearby);
    }
    public float remaining(){return remaining;}
    synchronized void afterAction(){
        ReactorLiquids.pull(this,moved);moved.clear();
        seconds=arena()?Random.IntRange(2,20):7;remaining=interval();
    }
    public synchronized boolean tickClock(float delta){
        if(!timed()||!Float.isFinite(delta)||delta<=0)return false;
        remaining=Math.min(remaining,interval())-delta;
        if(remaining>0)return false;
        remaining=interval();return true;
    }
    @Override public void storeInBundle(Bundle b){
        super.storeInBundle(b);b.put("reactor_moved",moved.stream().mapToInt(Integer::intValue).toArray());
        b.put("reactor_seconds",seconds);b.put("reactor_remaining",remaining);
    }
    @Override public void restoreFromBundle(Bundle b){
        super.restoreFromBundle(b);moved.clear();
        if(b.contains("reactor_moved"))for(int id:b.getIntArray("reactor_moved"))moved.add(id);
        seconds=b.contains("reactor_seconds")?Math.max(2,Math.min(20,b.getInt("reactor_seconds"))):7;
        remaining=b.contains("reactor_remaining")?Math.max(0,Math.min(seconds,b.getFloat("reactor_remaining"))):seconds;
    }
    public static final class Arena extends ReactorLevel {
        public static final int TOTAL_HP=2400;
        private int phase;
        private boolean defeated;
        @Override protected boolean arena(){return true;}
        @Override protected boolean finished(){return defeated;}
        public int phase(){return phase;}
        public boolean defeated(){return defeated;}
        public ArrayList<ReactorMobs.Survivor> parts(){
            ArrayList<ReactorMobs.Survivor> out=new ArrayList<>();
            for(Mob m:mobs)if(m instanceof ReactorMobs.Survivor&&m.isAlive())out.add((ReactorMobs.Survivor)m);
            out.sort(Comparator.comparingInt(Actor::id));return out;
        }
        public int totalHealth(){int hp=0;for(ReactorMobs.Survivor m:parts())hp+=m.HP;return hp;}
        public void balanceParts(){
            if(defeated||phase>=2)return;
            ArrayList<ReactorMobs.Survivor> prior=parts();if(prior.isEmpty())return;
            int hp=totalHealth(),threshold=phase==0?1200:600;
            if(hp<=threshold){
                ArrayList<Integer> choices=new ArrayList<>();
                for(int p=0;p<length();p++){
                    int[] occupied=AlienGeometry.square(p,1,width(),height());boolean safe=occupied.length==9;
                    for(int q:occupied)if(!HardMob.free(this,q,true)||Party.heroAt(q)!=null){safe=false;break;}
                    if(safe)choices.add(p);
                }
                ArrayList<Integer> sites=new ArrayList<>();
                for(ReactorMobs.Survivor m:prior){
                    if(choices.isEmpty())return;
                    int best=choices.get(0);for(int p:choices)if(distance(p,m.pos)<distance(best,m.pos))best=p;
                    int chosen=best;sites.add(chosen);choices.removeIf(p->distance(p,chosen)<=2);
                }
                phase++;
                for(int p:sites){
                    ReactorMobs.Survivor copy=new ReactorMobs.Survivor();copy.HP=1;copy.pos=p;GameScene.add(copy);
                }
            }
            ArrayList<ReactorMobs.Survivor> current=parts();int cap=phase==0?2400:phase==1?1200:600;
            for(int i=0;i<current.size();i++){
                ReactorMobs.Survivor mob=current.get(i);mob.HT=cap/current.size();
                mob.HP=Math.max(1,hp/current.size()+(i<hp%current.size()?1:0));mob.EXP=phase==2?(i==0?9:8):0;
            }
        }
        @Override public boolean activateTransition(Hero h,LevelTransition t){
            if(!defeated)return false;
            if(t.type==LevelTransition.Type.REGULAR_EXIT){Branches.toLibrary(Branches.byId(AntiworldDoor.ID));return true;}
            return super.activateTransition(h,t);
        }
        public void victory(){
            if(defeated||!parts().isEmpty())return;
            defeated=true;unseal();GameScene.bossSlain();
            Level.set(exit(),Terrain.EXIT,this);
            transitions.add(new LevelTransition(this,exit(),LevelTransition.Type.REGULAR_EXIT,0,0,LevelTransition.Type.REGULAR_ENTRANCE));
            Game.runOnRenderThread(()->{if(Dungeon.level==this){GameScene.updateMap(exit());playLevelMusic();}});
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("reactor_phase",phase);b.put("reactor_defeated",defeated);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);phase=b.getInt("reactor_phase");defeated=b.getBoolean("reactor_defeated");}
    }
}
