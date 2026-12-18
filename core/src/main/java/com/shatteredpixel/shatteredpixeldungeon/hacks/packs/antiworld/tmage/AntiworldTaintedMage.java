package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import java.util.ArrayList;

public final class AntiworldTaintedMage extends ContentPack {
    public static final String ID="antiworld_tainted_mage";
    @Override public String id(){return ID;}
    @Override public Image icon(){return new ItemSprite(MageSheet.BREWER,null);}
    @Override public ArrayList<PackClass> heroClasses(){ArrayList<PackClass> classes=new ArrayList<>();classes.add(new MageClass(this));return classes;}
    @Override public ArrayList<LibraryCatalog.Section> sections(){
        ArrayList<LibraryCatalog.Section> out=new ArrayList<>();
        out.add(new LibraryCatalog.Section("sec_items").rowOf(SuperBrewer.class,AlchemistGun.class,MagicBlood.class,MagicLunch.class));
        return out;
    }
}
