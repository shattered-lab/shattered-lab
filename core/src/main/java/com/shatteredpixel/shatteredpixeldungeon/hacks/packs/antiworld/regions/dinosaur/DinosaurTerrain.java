// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
/** Persistent overlays. Temporary pillars restore the original terrain after their timer. */
public class DinosaurTerrain extends CustomTilemap {
 public enum Kind { RESIN, PILLAR, AMBER, FOSSIL }
 private Kind kind=Kind.RESIN; private int original=Terrain.EMPTY;
 private static final String DIR="environment/packs/antiworld_regions/dinosaur/";
 public DinosaurTerrain(){texture=DIR+"sticky_resin_0.png";}
 private void textureFor(){texture=DIR+(kind==Kind.RESIN?"sticky_resin_0":kind==Kind.PILLAR?"stone_pillar":kind==Kind.AMBER?"amber_wall":"amber_fossil_wall")+".png";}
 @Override public Tilemap create(){textureFor();Tilemap t=super.create();t.map(new int[]{0},1);return t;}
 public static DinosaurTerrain at(Level l,int p){if(!(l instanceof DinosaurCavesLevel || l instanceof DinosaurBossLevel || l instanceof ResinCaveLevel)||l.customTiles==null||!l.insideMap(p))return null;for(CustomTilemap t:l.customTiles)if(t instanceof DinosaurTerrain&&t.tileX==p%l.width()&&t.tileY==p/l.width())return (DinosaurTerrain)t;return null;}
 public static boolean resin(Level l,int p){DinosaurTerrain t=at(l,p);return t!=null&&t.kind==Kind.RESIN;}
 public static boolean place(Level l,int p,Kind k,boolean live){if(!(l instanceof DinosaurCavesLevel || l instanceof DinosaurBossLevel || l instanceof ResinCaveLevel)||!l.insideMap(p)||!l.passable[p]||l.pit[p]||l.water[p]||l.findMob(p)!=null||l.heaps.get(p)!=null||l.traps.get(p)!=null||p==l.entrance()||p==l.exit()||at(l,p)!=null||(live&&Actor.findChar(p)!=null))return false;DinosaurTerrain t=new DinosaurTerrain();t.kind=k;t.original=l.map[p];t.pos(p,l);t.textureFor();l.customTiles.add(t);if(k!=Kind.RESIN)Level.set(p,k==Kind.PILLAR?Terrain.WALL:Terrain.BARRICADE,l);if(live){GameScene.add(t,false);GameScene.updateMap(p);Dungeon.observe();}return true;}
 private void remove(Level l,int p){l.customTiles.remove(this);if(vis!=null)vis.killAndErase();Level.set(p,original,l);GameScene.updateMap(p);Dungeon.observe();}
 public static boolean melt(Level l,int p,boolean live){
  if(l==null)return false;
  DinosaurTerrain t=at(l,p);
  if(t==null||(t.kind!=Kind.AMBER&&t.kind!=Kind.FOSSIL))return false;
  boolean fossil=t.kind==Kind.FOSSIL;
  if(live)t.remove(l,p);else{l.customTiles.remove(t);Level.set(p,t.original,l);}
  if(fossil){Heap h=l.drop(new AmberMosquito(),p);if(live&&h.sprite!=null)h.sprite.drop();}
  return true;
 }
 public static boolean pillar(int p){if(!place(Dungeon.level,p,Kind.PILLAR,true))return false;GameScene.add(Blob.seed(p,5,PillarTimer.class));return true;}
 public static class PillarTimer extends Blob {@Override protected void evolve(){for(int p=0;p<cur.length;p++){off[p]=Math.max(0,cur[p]-1);volume+=off[p];if(cur[p]>0&&off[p]==0){DinosaurTerrain t=at(Dungeon.level,p);if(t!=null&&t.kind==Kind.PILLAR)t.remove(Dungeon.level,p);}}}}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("kind",kind);b.put("original",original);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);kind=b.getEnum("kind",Kind.class);original=b.getInt("original");textureFor();}
 @Override public String name(int x,int y){return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(DinosaurTerrain.class,kind.name().toLowerCase(java.util.Locale.ROOT));}
}
