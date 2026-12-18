package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.CrownAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

public abstract class MageCrown extends CrownAbility {
    MageCrown(int cost,int icon, boolean aimed){super(cost,icon,aimed);}
    public static boolean chosen(Hero h){return MageHooks.isMage(h)&&h.armorAbility instanceof MageCrown;}
    public static void installed(Hero h){if(chosen(h))Buff.affect(h,Charge.class).amount=50;}
    static int amount(Hero h){Charge c=h.buff(Charge.class);return c==null?0:(int)c.amount;}
    static void use(Hero h){
        if(!chosen(h))return;
        if(amount(h)<h.armorAbility.chargeUse(h)){GLog.w(Messages.get(ClassArmor.class,"low_charge"));return;}
        h.armorAbility.use(null,h);
    }
    protected final boolean payOwn(Hero h){
        Charge c=h.buff(Charge.class);
        if(c==null||c.amount<chargeUse(h))return false;
        c.amount-=chargeUse(h);Item.updateQuickslot();return true;
    }
    public static class Charge extends Buff {
        {revivePersists=true;}
        float amount;
        @Override public boolean act(){
            Hero h=(Hero)target;
            if(!chosen(h)){detach();return true;}
            if(Regeneration.regenOn())amount=Math.min(100f,amount+.2f*RingOfEnergy.artifactChargeMultiplier(h));
            spend(TICK);return true;
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("amount",amount);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);amount=b.getFloat("amount");}
    }
    public abstract static class Surface extends MageCrown{
        private final int kind;
        Surface(int cost,int icon,int kind){super(cost,icon,true);this.kind=kind;}
        @Override public int targetedPos(Char user,int dst){return dst;}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(target==null)return;
            if(!visible(h,target)||!MageSurface.canPlace(Dungeon.level,target,kind)){invalid();return;}
            if(super.payOwn(h)){MageSurface.place(target,kind);finish(h);}
        }
    }
    public static class VespeneSource extends Surface{public VespeneSource(){super(43,9002,MageSurface.VENT);}}
    public static class ShadowTablet extends Surface{public ShadowTablet(){super(73,9004,MageSurface.TABLET);}}
    public static class DemonSlaying extends MageCrown{
        public DemonSlaying(){super(65,9003,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(super.payOwn(h)){Buff.prolong(h,ShadowBlade.class,20);finish(h);}
        }
    }
    public static class ShadowBlade extends FlavourBuff{
        {type=buffType.POSITIVE;announced=true;}
    }
}
