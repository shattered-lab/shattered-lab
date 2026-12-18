package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mechanical;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** One free weapon weld through the existing soldering ledger. */
public class WeldingBadge extends Item {
    {image=MechanicalSheet.item(10);stackable=true;bones=false;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
}
