/* Adapted from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.items;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mechanical.MechanicalClass;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
public class RingOfInformation extends AntiRing {
    {buffClass=Information.class;}
    @Override protected int sprite(){return AntiSheet.RING_INFORMATION;}
    @Override protected RingBuff buff(){return new Information();}
    public class Information extends RingBuff {}
    public static int interval(int bonus){return Math.max(1,Math.round(150/(1+.2f*Math.max(0,bonus-1))));}
    public static void onSpend(Hero h,float time){
        if(time<=0)return;
        int n=bonus(h,Information.class);
        if(n<=0)return;
        Memory memory=Buff.affect(h,Memory.class);
        memory.turns+=time;
        int period=interval(n);
        if(memory.turns<period)return;
        memory.turns%=period;
        int i=new java.util.Random(Dungeon.seed ^ 0x52494e47L ^ memory.count++).nextInt(18);
        Notes.add(new Notes.CustomRecord(Dungeon.depth,Messages.get(RingOfInformation.class,"note"),Messages.get(MechanicalClass.class,"lore"+i)));
    }
    public static class Memory extends Buff {
        {revivePersists=true;}
        float turns;int count;
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("t",turns);b.put("n",count);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);turns=b.getFloat("t");count=b.getInt("n");}
    }
}
