/* Shattered Lab. Adapted from Antiworld Pixel Dungeon by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
public class ClothArmorPlus extends ClothArmor {
    {image=RogueArt.CLOTH;}
    @Override public int DRMax(int lvl){int base=2+lvl+augment.defenseFactor(lvl);return (lvl>base?(lvl-base+1)/2:base)+2;}
    @Override public int DRMin(int lvl){return 2+Math.max(0,lvl-(DRMax(lvl)-2));}
}
