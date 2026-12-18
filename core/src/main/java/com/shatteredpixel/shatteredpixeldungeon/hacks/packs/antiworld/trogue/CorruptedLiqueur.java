/* Shattered Lab. Adapted from Antiworld Pixel Dungeon by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
public class CorruptedLiqueur extends Food {
    {image=RogueArt.LIQUEUR;energy=0;}
    @Override public void execute(Hero h,String action){if(AC_EAT.equals(action)&&RogueForm.negative(h))return;super.execute(h,action);}
    @Override protected void satisfy(Hero h){RogueForm.enter(h,30+eatingTime(),false);}
}
