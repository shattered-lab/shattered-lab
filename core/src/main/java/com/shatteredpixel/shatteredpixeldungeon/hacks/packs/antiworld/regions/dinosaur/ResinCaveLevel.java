/* Adapted from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.Arrays;

/** Six fossil sites, with fixed safe approaches rather than melt-to-progress bottlenecks. */
public class ResinCaveLevel extends Level {
    private static final int W=34,H=24;
    private int[] sites=new int[6];
    boolean defeated;
    @Override public String tilesTex(){return "environment/packs/antiworld_regions/dinosaur/tiles_resin_caves.png";}
    @Override public String waterTex(){return Assets.Environment.WATER_CAVES;}
    @Override protected boolean build(){
        feeling=Feeling.NONE;setSize(W,H);Arrays.fill(map,Terrain.WALL);
        for(int r=0;r<2;r++)for(int c=0;c<3;c++){
            int x=2+c*11,y=2+r*12;
            sites[r*3+c]=x+2+(y+2)*W;
            for(int j=y;j<=y+7;j++)for(int i=x;i<=x+7;i++)map[i+j*W]=Terrain.EMPTY;
            if(c<2)for(int i=x+8;i<=x+10;i++)map[i+(y+4)*W]=Terrain.EMPTY;
            if(r==0)for(int j=y+8;j<=y+11;j++)map[x+4+j*W]=Terrain.EMPTY;
        }
        int entry=3+4*W;
        map[entry]=Terrain.ENTRANCE;
        transitions.add(new LevelTransition(this,entry,LevelTransition.Type.BRANCH_ENTRANCE,Dungeon.depth,0,LevelTransition.Type.BRANCH_EXIT));
        return true;
    }
    private void spawn(Mob m){
        ArrayList<Integer> cells=new ArrayList<>();
        for(int i=0;i<length();i++)if(passable[i]&&distance(i,entrance())>6&&findMob(i)==null){
            boolean safe=true;
            for(int s:sites)if(distance(s,i)<=3){safe=false;break;}
            if(safe)cells.add(i);
        }
        if(!cells.isEmpty()){m.pos=Random.element(cells);mobs.add(m);}
    }
    @Override protected void createMobs(){
        for(int i=0;i<6;i++)spawn(i%2==0?new DinosaurMob.Tyrannosaurus():new Triceratops());
        spawn(new Pterodactyl());
    }
    @Override protected void createItems(){
        for(int c:sites){
            DinosaurTerrain.place(this,c,DinosaurTerrain.Kind.FOSSIL,false);
            DinosaurTerrain.place(this,c+1,DinosaurTerrain.Kind.AMBER,false);
            DinosaurTerrain.place(this,c+W,DinosaurTerrain.Kind.RESIN,false);
            drop(new PotionOfLiquidFlame().quantity(2),c+W+2).type=Heap.Type.CHEST;
        }
        for(com.shatteredpixel.shatteredpixeldungeon.items.Item item:itemsToSpawn){
            for(int cell=0;cell<length();cell++)if(passable[cell]&&!solid[cell]&&cell!=entrance()
                    &&heaps.get(cell)==null&&findMob(cell)==null){
                drop(item,cell);break;
            }
        }
        itemsToSpawn.clear();
    }
    @Override public Mob createMob(){return new DinosaurMob.Tyrannosaurus();}
    @Override public Actor addRespawner(){return null;}
    @Override public boolean activateTransition(Hero h, LevelTransition t){
        if(defeated&&t.type==LevelTransition.Type.BRANCH_ENTRANCE)Buff.affect(h,ResinVictory.class).depth=Dungeon.depth;
        return super.activateTransition(h,t);
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("resin_sites",sites);b.put("pterodactyl_defeated",defeated);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);sites=b.getIntArray("resin_sites");defeated=b.getBoolean("pterodactyl_defeated");}
    static void placeQuest(DinosaurCavesLevel l){
        if(Dungeon.depth!=11+(int)Math.floorMod(Dungeon.seed^0x52455349L,4L))return;
        for(int p=0;p<l.length();p++){
            if(l.hasPortal(p)||l.traps.get(p)!=null||l.distance(p,l.entrance())<3||l.distance(p,l.entrance())>12||!l.passable[p]||l.solid[p]||l.pit[p]||l.water[p]||l.findMob(p)!=null||l.heaps.get(p)!=null||p==l.entrance()||p==l.exit())continue;
            for(int offset:com.watabou.utils.PathFinder.NEIGHBOURS4){
                int q=p+offset;
                if(!l.insideMap(q)||l.hasPortal(q)||l.traps.get(q)!=null||!l.passable[q]||l.solid[q]||l.pit[q]||l.water[q]||l.findMob(q)!=null||q==l.entrance()||q==l.exit())continue;
                DwarfScientist scientist=new DwarfScientist();scientist.pos=p;l.mobs.add(scientist);
                Level.set(q,Terrain.EXIT,l);
                l.transitions.add(new LevelTransition(l,q,LevelTransition.Type.BRANCH_EXIT,Dungeon.depth,1,LevelTransition.Type.BRANCH_ENTRANCE));
                return;
            }
        }
    }
    public static class ResinVictory extends Buff {
        int depth;
        {revivePersists=true;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("resin_depth",depth);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);depth=b.getInt("resin_depth");}
    }
    public static class Triceratops extends DinosaurMob {
        {spriteClass=DinosaurSprite.Triceratops.class;HP=HT=55;low=12;high=20;EXP=10;}
        @Override public void damage(int n,Object src){if(!(src instanceof com.shatteredpixel.shatteredpixeldungeon.actors.Char)&&!(src instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon))super.damage(n,src);}
    }
    public static class Pterodactyl extends DinosaurMob {
        {spriteClass=DinosaurSprite.Pterodactyl.class;HP=HT=180;low=12;high=23;EXP=15;flying=true;properties.add(Property.MINIBOSS);}
        @Override protected boolean act(){
            if(paralysed==0&&strikeWarning(15,25))return true;
            if(paralysed==0&&seesHero()){
                int p=Dungeon.hero().pos;
                switch(++turns%6){
                    case 0:mark(new int[]{p,p-1,p+1});spend(TICK);return true;
                    case 2:if(population()<24)spawnNear(Dungeon.level,p,Random.oneOf(new Hatchling(),new Tyrannosaurus(),new Triceratops()),true);spend(TICK);return true;
                    case 4:for(int off:com.watabou.utils.PathFinder.NEIGHBOURS8)if(DinosaurTerrain.place(Dungeon.level,p+off,DinosaurTerrain.Kind.AMBER,true))break;spend(TICK);return true;
                    case 5:if(Dungeon.level.distance(pos,p)>2){int old=pos;if(getCloser(p)){spend(.5f);return moveSprite(old,pos);}}break;
                    default:break;
                }
            }
            return super.act();
        }
        @Override public void die(Object cause){if(Dungeon.level instanceof ResinCaveLevel)((ResinCaveLevel)Dungeon.level).defeated=true;super.die(cause);}
    }
}
