// SPDX-License-Identifier: GPL-3.0-or-later
// Ported from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
/** Pure visual status for the hero; damaging exposure for enemies. */
public class Cosmolite extends FlavourBuff {
    {type=buffType.NEGATIVE;}
    @Override public int icon(){return BuffIndicator.MIND_VISION;}
    public static void expose(Char ch,float duration){if(ch instanceof Hero)Buff.prolong(ch,Cosmolite.class,duration);else ch.damage(8,new Cosmolite());}
}
