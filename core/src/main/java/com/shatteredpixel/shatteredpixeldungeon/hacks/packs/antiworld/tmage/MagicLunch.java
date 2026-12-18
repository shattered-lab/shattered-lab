package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items.AstronomersSnack;

public class MagicLunch extends AstronomersSnack {
    {image=MageSheet.LUNCH;energy=Hunger.STARVING;}
    @Override protected int buffCount(){return 7;}
}
