package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mechanical;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;
final class MechanicalSheet {
    static final String DIR="sprites/packs/antiworld_mechanical_hunter/";
    static final PackSheet SHEET=PackSheet.register(52,DIR+"items.png",256,16);
    static int item(int n){int i=SHEET.base+n;SHEET.size(i,16,16);return i;}
}
