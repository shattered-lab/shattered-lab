package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mechanical;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class RobotPart extends Item {
    {stackable=true;bones=false;}
    public int kind(){return 0;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public int value(){return quantity();}
    public static RobotPart make(int kind,int n){RobotPart p=kind==0?new Screws():kind==1?new Stones():kind==2?new Gears():new Metal();p.quantity(n);return p;}
    public static class Screws extends RobotPart {{image=MechanicalSheet.item(2);}}
    public static class Stones extends RobotPart {{image=MechanicalSheet.item(3);}public int kind(){return 1;}}
    public static class Gears extends RobotPart {{image=MechanicalSheet.item(4);}public int kind(){return 2;}}
    public static class Metal extends RobotPart {{image=MechanicalSheet.item(5);}public int kind(){return 3;}}
}
