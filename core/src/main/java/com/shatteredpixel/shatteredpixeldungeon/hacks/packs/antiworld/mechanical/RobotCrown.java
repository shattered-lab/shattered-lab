package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mechanical;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.crown.CrownAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import java.util.ArrayList;
public abstract class RobotCrown extends CrownAbility {
    protected RobotCrown(int cost,int icon,boolean aimed){super(cost,icon,aimed);}
    protected boolean pay(Hero h){
        if(!MechanicalHunterAPI.robot(h)||h.armorAbility!=this)return false;
        MechanicalHunterAPI.State s=MechanicalHunterAPI.state(h);
        if(s.crownCharge<chargeUse(h)){invalid();return false;}
        s.crownCharge-=chargeUse(h);Item.updateQuickslot();return true;
    }
    private static void fx(int pos,String asset){
        if(com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero().sprite!=null)
            com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero().sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.CROWN),6);
    }
    public static class SpringCharge extends RobotCrown {
        public SpringCharge(){super(59,12002,true);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            Mechaspring spring=Mechaspring.find(h);
            if(target==null)return;if(spring==null||!spring.crownLanding(h,target)){invalid();return;}
            if(!pay(h))return;fx(h.pos,"spring_recharge_fx");spring.crownJump(h,target);
        }
    }
    public static class InfernalHeat extends RobotCrown {
        public InfernalHeat(){super(100,12003,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            ArrayList<Item> items=new ArrayList<>();items.addAll(MechanicalHunterAPI.state(h).weapons);items.addAll(MechanicalHunterAPI.state(h).armor);items.addAll(MechanicalHunterAPI.state(h).rings);
            if(items.isEmpty()){invalid();return;}String[] labels=new String[items.size()];for(int i=0;i<labels.length;i++)labels[i]=items.get(i).name();
            GameScene.show(new WndOptions(name(),Messages.get(RobotCrown.class,"smelt_prompt"),labels){
                @Override protected void onSelect(int index){Item i=items.get(index);if(!h.isAlive()||!h.ready||h.armorAbility!=InfernalHeat.this||!(MechanicalHunterAPI.state(h).weapons.contains(i)||MechanicalHunterAPI.state(h).armor.contains(i)||MechanicalHunterAPI.state(h).rings.contains(i)))return;
                    if(pay(h)&&MechanicalHunterAPI.smelt(h,i)){fx(h.pos,"infernal_smelt_fx");finish(h);}
                }
            });
        }
    }
    public static class RapidModification extends RobotCrown {
        public RapidModification(){super(28,12004,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            GameScene.selectItem(new WndBag.ItemSelector(){
                public String textPrompt(){return Messages.get(RobotCrown.class,"weld_prompt");}
                public boolean itemSelectable(Item i){return i instanceof MeleeWeapon&&!(i instanceof WeldedWeapon)&&((MeleeWeapon)i).tier<=2&&!i.isEquipped(h);}
                public void onSelect(Item i){if(i==null||!h.isAlive()||!h.ready||h.armorAbility!=RapidModification.this||!itemSelectable(i)||!h.belongings.contains(i))return;
                    if(pay(h)&&MechanicalHunterAPI.fastWeld(h,(MeleeWeapon)i)){fx(h.pos,"infernal_smelt_fx");finish(h);}
                }
            });
        }
    }
}
