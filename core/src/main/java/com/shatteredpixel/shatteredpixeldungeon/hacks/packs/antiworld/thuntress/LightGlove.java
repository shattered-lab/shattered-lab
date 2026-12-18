package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class LightGlove extends Gloves {{image=HuntressSheet.LIGHT_GLOVE;DLY=1f;}@Override public int min(int lvl){return Math.max(0,1+lvl);}@Override public int max(int lvl){return Math.max(min(lvl),3+lvl);}@Override public int STRReq(int lvl){return Math.max(1,super.STRReq(lvl)-2);}}
