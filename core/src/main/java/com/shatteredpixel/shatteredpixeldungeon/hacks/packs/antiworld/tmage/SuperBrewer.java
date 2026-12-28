package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import java.util.ArrayList;

public class SuperBrewer extends AlchemistsToolkit {
    public static final String AC_SLOTS="SLOTS", AC_CROWN="CROWN_ABILITY";
    {image=MageSheet.BREWER;unique=true; bones=false;}
    @Override public ArrayList<String> actions(Hero hero){
        ArrayList<String> result=super.actions(hero);
        result.remove(AC_EQUIP);result.remove(AC_UNEQUIP);
        if(isEquipped(hero)){result.add(AC_SLOTS);if(MageCrown.chosen(hero))result.add(AC_CROWN);}
        return result;
    }
    @Override public boolean keptThroughLostInventory(){return true;}
    @Override public boolean doEquip(Hero h){return false;}
    @Override public boolean doUnequip(Hero h,boolean collect,boolean single){return false;}
    @Override public boolean isEquipped(Hero h){return MageSlots.brewer(h,this)&&MageSlots.usable(h,this);}
    @Override public String desc(){Hero h=com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero();return super.desc()+(MageCrown.chosen(h)?"\n\n"+Messages.get(this,"crown_charge",h.armorAbility.name(),MageCrown.amount(h)):"");}
    @Override public String actionName(String action,Hero h){return AC_CROWN.equals(action)&&MageCrown.chosen(h)?h.armorAbility.name()+" ("+MageCrown.amount(h)+"%)":super.actionName(action,h);}
    @Override public void execute(Hero h,String action){
        if(!isEquipped(h))return;
        if(AC_CROWN.equals(action)){MageCrown.use(h);return;}
        if(AC_SLOTS.equals(action)){
            ArrayList<Item> items=new ArrayList<>();
            for(Item i:MageSlots.extend(h,new Item[]{h.belongings.artifact(),h.belongings.ring()}))if(i!=null)items.add(i);
            String[] labels=items.stream().map(Item::title).toArray(String[]::new);
            GameScene.show(new WndOptions(name(),Messages.get(this,"slots_desc",MageHooks.jeweler(h)?3:2),labels){
                @Override protected void onSelect(int n){GameScene.show(new WndUseItem(null,items.get(n)));}
            });return;
        }
        if(!AC_EQUIP.equals(action)&&!AC_UNEQUIP.equals(action))super.execute(h,action);
    }
}
