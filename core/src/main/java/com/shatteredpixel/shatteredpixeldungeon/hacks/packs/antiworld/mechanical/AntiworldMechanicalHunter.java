package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mechanical;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import java.util.ArrayList;
public final class AntiworldMechanicalHunter extends ContentPack {
    public static final String ID="antiworld_mechanical_hunter";
    @Override public String id(){return ID;}
    @Override public Image icon(){return new ItemSprite(new SolderingIron());}
    @Override public ArrayList<PackClass> heroClasses(){ArrayList<PackClass> a=new ArrayList<>();a.add(new MechanicalClass(this));return a;}
    @Override public ArrayList<LibraryCatalog.Section> sections(){
        ArrayList<LibraryCatalog.Section> a=new ArrayList<>();
        a.add(new LibraryCatalog.Section("sec_items").rowOf(SolderingIron.class,Mechaspring.class,Cannon.class,WeldingBadge.class)
            .rowOf(RobotPart.Screws.class,RobotPart.Stones.class,RobotPart.Gears.class,RobotPart.Metal.class)
            .rowOf(PureOil.class,MiniCan.class,SteamShard.class));
        return a;
    }
}
