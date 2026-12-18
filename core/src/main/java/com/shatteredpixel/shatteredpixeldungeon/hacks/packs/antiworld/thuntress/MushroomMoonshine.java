/* Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.util.ArrayList;
public class MushroomMoonshine extends Food {{image=HuntressSheet.MOONSHINE;energy=0;}@Override protected void satisfy(Hero h){for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m.alignment==Char.Alignment.ENEMY&&Dungeon.level.heroFOV[m.pos]&&!(m instanceof HostileNPC)&&!Char.hasProp(m,Char.Property.BOSS)&&!Char.hasProp(m,Char.Property.MINIBOSS)){int cell=m.pos;if(!Colony.growthCell(Dungeon.level,cell)||!Colony.room(Dungeon.level))continue;m.destroy();if(m.sprite!=null)m.sprite.die();if(Colony.huntress(h)) Colony.spawnNear(cell,0,null); else { Fungus f=new Fungus(); f.pos=cell; com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(f); }}}}
