/* Shattered Lab. Adapted from Antiworld Pixel Dungeon by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
public class GlassShard extends Food {
    {image=RogueArt.SHARD;energy=0;}
    @Override protected void satisfy(Hero h){h.damage(3,this);if(h.isAlive())Buff.affect(h,Bleeding.class).set(5);}
}
