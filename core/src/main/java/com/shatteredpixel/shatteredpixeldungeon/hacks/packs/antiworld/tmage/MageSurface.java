/* Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
/** Permanent floor-local object. Its production timer and position are part of the floor save. */
public class MageSurface extends CustomTilemap {
    public static final int VENT=0,TABLET=1;
    private int kind,turns,frame;private float elapsed;
    public MageSurface(){configure();}
    private MageSurface(int kind){this.kind=kind;configure();}
    private void configure(){texture=kind==VENT?MageSheet.DIR+"apd_vespene_vent.png":MageSheet.DIR+"apd_shadow_tablet.png";}
    @Override public Tilemap create(){Tilemap t=super.create();t.map(new int[]{0},1);return t;}
    public void animate(float dt){if(vis==null||!vis.alive)return;elapsed+=dt;if(elapsed>=.2f){elapsed=0;frame=(frame+1)%3;vis.map(new int[]{frame},1);}}
    private int cell(Level l){return tileX+tileY*l.width();}
    public static boolean canPlace(Level l,int p,int kind){
        if(!l.insideMap(p)||!l.passable[p]||l.solid[p]||l.pit[p]||l.water[p]||(Actor.findChar(p)!=null&&!(kind==VENT&&com.shatteredpixel.shatteredpixeldungeon.coop.Party.isHero(Actor.findChar(p)))))return false;
        int tile=l.map[p];if(tile==Terrain.ENTRANCE||tile==Terrain.ENTRANCE_SP||tile==Terrain.EXIT||tile==Terrain.UNLOCKED_EXIT||tile==Terrain.DOOR||tile==Terrain.OPEN_DOOR)return false;
        for(CustomTilemap t:l.customTiles)if(t instanceof MageSurface&&((MageSurface)t).cell(l)==p)return false;
        return true;
    }
    public static void place(int p,int kind){
        Level l=Dungeon.level;MageSurface t=new MageSurface(kind);t.pos(p,l);l.customTiles.add(t);GameScene.add(t,false);
        if(!l.blobs.containsKey(Clock.class))GameScene.add(Blob.seed(p,1,Clock.class));
    }
    private void tick(Level l){
        int p=cell(l);if(!l.insideMap(p))return;
        if(l.solid[p]||l.pit[p])return;
        if(++turns<(kind==VENT?3:50))return;turns=0;
        if(kind==VENT){emit(l,p);}
        else {
            Item potion=Generator.randomUsingDefaults(Generator.Category.POTION);
            if(potion!=null&&!Challenges.isItemBlocked(potion))l.drop(potion,p).sprite.drop();
        }
    }
    private static void emit(Level l,int p){
        Class<? extends Blob> gas=Dungeon.depth>=21?Inferno.class:Dungeon.depth>=16?ParalyticGas.class:Dungeon.depth>=11?CorrosiveGas.class:ToxicGas.class;
        if(Blob.volumeAt(p,gas)<8)GameScene.add(Blob.seed(p,12,gas));
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("kind",kind);b.put("turns",turns);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);kind=b.getInt("kind");turns=b.getInt("turns");configure();}
    /** Actor lives in the level's native blob collection. Unloaded levels do not tick. */
    public static class Clock extends Blob {
        @Override public boolean act(){spend(TICK);Level l=Dungeon.level;if(l!=null)for(CustomTilemap t:new ArrayList<>(l.customTiles))if(t instanceof MageSurface)((MageSurface)t).tick(l);return true;}
    }
}
