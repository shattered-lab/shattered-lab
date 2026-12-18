package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class LightFungalGrowths extends ClothArmor {{image=HuntressSheet.FUNGAL_GROWTHS;}@Override public int STRReq(int lvl){return Math.max(1,super.STRReq(lvl)-2);}@Override public int DRMin(int lvl){return Math.max(0,lvl);}@Override public int DRMax(int lvl){return Math.max(DRMin(lvl),1+2*lvl);}}
