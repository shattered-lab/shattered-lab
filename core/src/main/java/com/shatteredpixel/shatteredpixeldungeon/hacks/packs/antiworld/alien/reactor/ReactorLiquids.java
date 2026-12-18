package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.AlienGeometry;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs.HardMob;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import java.util.*;

public final class ReactorLiquids {
    public static final int ELECTRO=68,WASTE=69,GRAVITY=70,REMAINS=71;
    private ReactorLiquids(){}
    public static boolean liquid(int t){return t>=ELECTRO&&t<=GRAVITY;}
    public static boolean floor(int t){return t==Terrain.EMPTY||t==Terrain.EMPTY_DECO||t==Terrain.EMPTY_SP||t==REMAINS||liquid(t);}
    public static boolean put(Level l,int p,int t){
        if(!l.insideMap(p)||!floor(l.map[p])||HardMob.transition(l,p)||(!liquid(t)&&t!=Terrain.EMPTY_DECO))return false;
        Level.set(p,t,l);if(l==Dungeon.level)GameScene.updateMap(p);return true;
    }
    public static void entered(Level l,Char ch){
        if(!(l instanceof ReactorLevel))return;
        ((ReactorLevel)l).markMoved(ch.id());contact(l,ch);
    }
    public static void contact(Level l,Char ch){
        if(!ch.isAlive()||ch.flying||!l.insideMap(ch.pos))return;
        int tile=l.map[ch.pos];
        if(tile==ELECTRO)ch.damage(10,new ElectricalContact());
        if(tile==WASTE&&!(ch instanceof ReactorMobs.Atomic)&&!(ch instanceof ReactorMobs.Cleaner))Buff.affect(ch,Ooze.class).set(8f);
    }
    public static void pull(ReactorLevel l,Set<Integer> moved){
        ArrayList<Integer> pools=new ArrayList<>();for(int p=0;p<l.length();p++)if(l.map[p]==GRAVITY)pools.add(p);
        if(pools.isEmpty())return;
        boolean changed=false;
        for(Char ch:new ArrayList<Char>(Actor.chars())){
            if(!ch.isAlive()||ch.rooted||!l.insideMap(ch.pos)||ch.properties().contains(Char.Property.IMMOVABLE)||moved.contains(ch.id()))continue;
            int nearest=-1,dist=9;
            for(int p:pools){int d=l.distance(ch.pos,p);if(d<dist){nearest=p;dist=d;}}
            if(nearest<0||dist==0)continue;
            int best=-1;double score=Double.MAX_VALUE;int x=nearest%l.width(),y=nearest/l.width();
            for(int p:AlienGeometry.square(ch.pos,1,l.width(),l.height())){
                if(!l.insideMap(p)||p==ch.pos||!l.passable[p]||l.solid[p]||l.pit[p]||l.distance(p,nearest)>=dist||Actor.findChar(p)!=null||HardMob.transition(l,p))continue;
                if(ch.properties().contains(Char.Property.LARGE)&&!l.openSpace[p])continue;
                double s=Math.hypot(p%l.width()-x,p/l.width()-y);if(s<score){score=s;best=p;}
            }
            if(best>=0){ch.move(best,false);if(ch.sprite!=null)ch.sprite.place(ch.pos);changed=true;}
        }
        if(changed)Dungeon.observe();
    }
    public static class ElectricalContact{}
}
