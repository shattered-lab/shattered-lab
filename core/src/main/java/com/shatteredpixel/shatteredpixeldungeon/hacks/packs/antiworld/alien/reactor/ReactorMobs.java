// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from Antiworld Pixel Dungeon by artstrnv-code.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.MultiCellBody;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs.HardMob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.*;
import com.watabou.utils.Random;
import java.util.*;

public final class ReactorMobs {
    private ReactorMobs(){}
    public abstract static class Enemy extends HardMob {
        {state=WANDERING;}
        protected int mode;
        protected int[] pending=new int[0];
        protected void warn(int[] cells,int attack){
            pending=cells;mode=attack;
            for(int p:cells)GameScene.targetedCell(p,2);
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("reactor_pending",pending);b.put("reactor_mode",mode);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);pending=b.contains("reactor_pending")?b.getIntArray("reactor_pending"):new int[0];mode=b.getInt("reactor_mode");}
    }
    public static class ThirdArm extends Enemy {
        {spriteClass=Sprites.ThirdArm.class;stats(100,9,15,34,16,6,15,35);properties.add(Property.UNDEAD);}
        @Override protected boolean act(){
            if(paralysed<=0&&seesHero()&&Dungeon.level.adjacent(pos,Dungeon.hero().pos)){
                for(int i=0;i<3&&Dungeon.hero().isAlive();i++)attack(Dungeon.hero());
                spend(TICK);return true;
            }
            return super.act();
        }
    }
    public static class Atomic extends Enemy {
        {spriteClass=Sprites.Atomic.class;stats(100,18,28,30,12,4,15,35);}
        @Override public void move(int step,boolean travelling){
            int from=pos;super.move(step,travelling);
            if(pos!=from&&Dungeon.level instanceof ReactorLevel)ReactorLiquids.put(Dungeon.level,from,ReactorLiquids.WASTE);
        }
    }
    public static class Cleaner extends HardMob {
        {spriteClass=Sprites.Cleaner.class;stats(85,0,0,0,15,6,0,35);properties.add(Property.INORGANIC);alignment=Alignment.NEUTRAL;}
        @Override protected boolean act(){
            Level l=Dungeon.level;
            if(paralysed>0||rooted){spend(TICK);return true;}
            refreshVision();clearTile();
            int nearest=-1,dist=Integer.MAX_VALUE;
            for(int p=0;p<l.length();p++)if(l.map[p]==ReactorLiquids.WASTE&&l.distance(pos,p)<dist){nearest=p;dist=l.distance(pos,p);}
            if(nearest<0)for(Mob m:l.mobs)if(m instanceof Atomic&&l.distance(pos,m.pos)<dist){nearest=m.pos;dist=l.distance(pos,m.pos);}
            int old=pos;
            if(nearest>=0&&getCloser(nearest)){spend(1f/speed());return moveSprite(old,pos);}
            return wander();
        }
        private void clearTile(){
            if(Dungeon.level instanceof ReactorLevel&&Dungeon.level.map[pos]==ReactorLiquids.WASTE)
                ReactorLiquids.put(Dungeon.level,pos,Terrain.EMPTY_DECO);
        }
        @Override public void move(int p,boolean travelling){super.move(p,travelling);clearTile();}
    }
    public static class Temporal extends Enemy {
        {spriteClass=Sprites.Temporal.class;stats(95,16,27,30,18,5,16,35);}
    }
    public static class SlimedSkeleton extends Enemy {
        {spriteClass=Sprites.Slimed.class;stats(110,19,29,33,17,6,16,35);properties.add(Property.UNDEAD);}
        @Override protected boolean act(){
            if(paralysed>0||rooted||!seesHero())return super.act();
            Level l=Dungeon.level;int target=Dungeon.hero().pos;
            if(l.distance(pos,target)<3||l.distance(pos,target)>6)return super.act();
            int best=pos;
            for(int p:AlienGeometry.square(target,1,l.width(),l.height()))
                if(HardMob.free(l,p,true)&&(best==pos||l.distance(pos,p)<l.distance(pos,best)))best=p;
            if(best==pos)return super.act();
            int old=pos;move(best,false);spend(TICK);return moveSprite(old,pos);
        }
        @Override public int attackProc(Char enemy,int damage){int result=super.attackProc(enemy,damage);if(result>0)Buff.affect(enemy,Poison.class).set(6f);return result;}
    }
    public static class Survivor extends Enemy implements MultiCellBody {
        {spriteClass=Sprites.Survivor.class;stats(2400,25,40,36,12,10,35,40);properties.add(Property.BOSS);properties.add(Property.IMMOVABLE);}
        @Override public int[] occupied(Level l){return AlienGeometry.square(pos,1,l.width(),l.height());}
        private ReactorLevel.Arena arena(){return Dungeon.level instanceof ReactorLevel.Arena?(ReactorLevel.Arena)Dungeon.level:null;}
        public int[] pendingCells(){return pending.clone();}
        @Override public void damage(int amount,Object source){
            ReactorLevel.Arena a=arena();
            if(a!=null&&a.phase()<2){int min=a.phase()==0?1200:1;amount=Math.min(amount,Math.max(0,HP-min));}
            super.damage(amount,source);
            if(isAlive()&&a!=null)a.balanceParts();
        }
        @Override public void die(Object cause){
            ReactorLevel.Arena a=arena();
            if(a!=null&&a.phase()<2){HP=a.phase()==0?1200:1;a.balanceParts();return;}
            super.die(cause);
            if(a!=null)a.victory();
        }
        @Override protected boolean act(){
            ReactorLevel.Arena a=arena();
            if(a==null){spend(TICK);return true;}
            if(!a.locked)a.seal();
            a.balanceParts();
            if(!a.parts().isEmpty()&&a.parts().get(0)==this)BossHealthBar.assignBoss(this);
            if(paralysed>0){spend(TICK);return true;}
            if(mode!=0){
                int move=mode;mode=0;
                for(int p:pending){
                    if(move==1){if(ReactorLiquids.put(a,p,ReactorLiquids.ELECTRO+Random.Int(3))){Char c=Actor.findChar(p);if(c!=null)ReactorLiquids.contact(a,c);}}
                    else if(HardMob.free(a,p,true)){
                        int count=0;for(Mob m:a.mobs)if(m instanceof Atomic||m instanceof Temporal)count++;
                        if(count<20){Mob m=Random.Int(2)==0?new Atomic():new Temporal();m.pos=p;GameScene.add(m);}
                    }
                }
                pending=new int[0];spend(TICK);return true;
            }
            if(a.distance(pos,Dungeon.hero().pos)<=2&&Random.Int(3)==0){attack(Dungeon.hero());spend(TICK);return true;}
            int action=turns++%2;
            ArrayList<Integer> cells=new ArrayList<>();
            for(int p:AlienGeometry.square(Dungeon.hero().pos,action==0?2:4,a.width(),a.height()))
                if(a.insideMap(p)&&ReactorLiquids.floor(a.map[p])&&!HardMob.transition(a,p))cells.add(p);
            Random.shuffle(cells);
            int[] targets=new int[Math.min(cells.size(),action==0?8:2)];
            for(int i=0;i<targets.length;i++)targets[i]=cells.get(i);
            warn(targets,action==0?1:2);spend(2*TICK);return true;
        }
    }
    public static final class Sprites {
        public static class ThirdArm extends AlienSprite{public ThirdArm(){super("reactor_thirdarm",16);}}
        public static class Atomic extends AlienSprite{public Atomic(){super("reactor_atomic",16);}}
        public static class Cleaner extends AlienSprite{public Cleaner(){super("reactor_cleaner",16);}}
        public static class Temporal extends AlienSprite{public Temporal(){super("reactor_temporal",16);}}
        public static class Slimed extends AlienSprite{public Slimed(){super("reactor_slimed",16);}}
        public static class Survivor extends AlienSprite{
            public Survivor(){super("reactor_survivor",48);}
            @Override public PointF worldToCamera(int cell){PointF p=super.worldToCamera(cell);p.y+=16;return p;}
        }
    }
}
