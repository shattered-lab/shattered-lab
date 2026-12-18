// SPDX-License-Identifier: GPL-3.0-or-later
// Ported from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tainted.AlchemistEffects;
public class WinterJacket extends Armor {
    {image=AntiworldJasg.JACKET;}
    public WinterJacket(){super(4);}
    public static boolean protects(Class effect){return Chill.class.isAssignableFrom(effect)||Frost.class.isAssignableFrom(effect)||AlchemistEffects.BurningCold.class.isAssignableFrom(effect)||AlchemistEffects.ColdTicker.class.isAssignableFrom(effect);}
}
