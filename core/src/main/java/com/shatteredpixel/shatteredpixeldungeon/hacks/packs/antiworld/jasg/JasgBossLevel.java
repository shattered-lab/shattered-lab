// SPDX-License-Identifier: GPL-3.0-or-later
// Ported from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.noosa.Game;
public class JasgBossLevel extends JasgLevel {
    private boolean defeated;
    @Override protected boolean arena(){return true;}
    public boolean defeated(){return defeated;}
    public void victory(int at){
        if(defeated)return;defeated=true;unseal();GameScene.bossSlain();
        Level.set(exit(),Terrain.EXIT,this);
        transitions.add(new LevelTransition(this,exit(),LevelTransition.Type.REGULAR_EXIT,
                6,0,LevelTransition.Type.REGULAR_ENTRANCE));
        Game.runOnRenderThread(()->{if(Dungeon.level==this)GameScene.updateMap(exit());});
        Heap armor = drop(new WinterJacket().identify(),at);
        if(armor.sprite!=null)armor.sprite.drop();
        Heap maker = drop(new SnowballMaker().identify(),at);
        if(maker.sprite!=null)maker.sprite.drop();
        // Optional sign, separate from exit and rewards.
        int p=-1,best=Integer.MAX_VALUE;for(int c=0;c<length();c++)if(clear(c)&&Actor.findChar(c)==null){int d=distance(c,exit());if(d<best){p=c;best=d;}}
        if(p>=0){JasgMobs.Sign sign=new JasgMobs.Sign();sign.pos=p;GameScene.add(sign);}
    }
    @Override protected void createMobs(){
        if(!defeated)super.createMobs();
    }
    @Override public boolean activateTransition(Hero h,LevelTransition t){
        if(t.type==LevelTransition.Type.REGULAR_EXIT){
            if(locked||!defeated)return false;
            if(JasgBranch.returnToLibrary(h))return true;
        }
        return super.activateTransition(h,t);
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("jasg_defeated",defeated);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);defeated=b.getBoolean("jasg_defeated");}
}
