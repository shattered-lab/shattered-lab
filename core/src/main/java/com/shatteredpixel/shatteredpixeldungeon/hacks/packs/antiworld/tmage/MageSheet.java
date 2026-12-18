package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;

public final class MageSheet {
    public static final String DIR="sprites/packs/antiworld_tainted_mage/";
    public static final PackSheet SHEET=PackSheet.register(49,"sprites/packs/antiworld_tainted_mage.png",256,16);
    public static final int BREWER=cell(0),GUN=cell(1),BLOOD=cell(2),LUNCH=cell(3);
    private static int cell(int n){int i=SHEET.base+n;SHEET.size(i,16,16);return i;}
}
