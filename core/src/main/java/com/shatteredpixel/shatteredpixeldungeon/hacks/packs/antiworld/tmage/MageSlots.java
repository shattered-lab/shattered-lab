package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
import java.util.Arrays;

public final class MageSlots extends Buff {
    {revivePersists=true;}
    private Ring ring;
    private Artifact artifact, third;
    private SuperBrewer brewer;
    private float elapsed;

    static MageSlots state(Hero h){return MageHooks.isMage(h) ? h.buff(MageSlots.class) : null;}
    static void initialize(Hero h, SuperBrewer brewer){MageSlots s=Buff.affect(h,MageSlots.class);s.brewer=brewer;brewer.activate(h);}
    public static void restoreEquipment(Hero h){MageSlots s=state(h);if(s!=null)for(Item i:s.contents())if(i!=null&&usable(h,i))((KindofMisc)i).activate(h);}
    static boolean usable(Hero h,Item i){return !h.belongings.lostInventory()||i.keptThroughLostInventory();}
    static boolean brewer(Hero h, SuperBrewer item){MageSlots s=state(h);return s!=null&&s.brewer==item;}
    public static boolean equipped(Hero h, Item i){MageSlots s=state(h);return s!=null&&usable(h,i)&&Arrays.asList(s.contents()).contains(i);}
    private Item[] contents(){return new Item[]{ring,artifact,third,brewer};}
    public static Item[] extend(Hero h,Item[] vanilla){
        MageSlots s=state(h);if(s==null)return vanilla;
        Item[] items=Arrays.copyOf(vanilla,vanilla.length+4);
        System.arraycopy(s.contents(),0,items,vanilla.length,4);return items;
    }
    public static void removed(Hero h,Item i){MageSlots s=state(h);if(s==null)return;if(s.ring==i)s.ring=null;if(s.artifact==i)s.artifact=null;if(s.third==i)s.third=null;}
    public static boolean usingExtraEquipment(Hero h){return state(h)!=null;}
    public static boolean equip(Hero h,KindofMisc i){
        MageSlots s=state(h);
        if(s==null||i instanceof SuperBrewer||!h.belongings.backpack.contains(i))return false;
        ArrayList<KindofMisc> choices=new ArrayList<>();
        if(i instanceof Artifact){for(Artifact worn:h.belongings.getAllItems(Artifact.class))if(worn!=i&&worn.isEquipped(h)&&worn.getClass()==i.getClass()){GLog.w(Messages.get(Artifact.class,"cannot_wear_two"));return false;}}
        if(i instanceof Ring){
            if(h.belongings.ring==null){h.belongings.ring=(Ring)i;}
            else if(s.ring==null){s.ring=(Ring)i;}
            else {choices.add(h.belongings.ring);choices.add(s.ring);}
        }else if(i instanceof Artifact){
            if(h.belongings.artifact==null){h.belongings.artifact=(Artifact)i;}
            else if(s.artifact==null){s.artifact=(Artifact)i;}
            else if(MageHooks.jeweler(h)&&s.third==null){s.third=(Artifact)i;}
            else {choices.add(h.belongings.artifact);choices.add(s.artifact);if(s.third!=null)choices.add(s.third);}
        }else return false;
        if(!choices.isEmpty()){
            String[] labels=choices.stream().map(Item::title).toArray(String[]::new);
            GameScene.show(new WndOptions(i.name(), Messages.get(KindofMisc.class,"unequip_message"), labels){
                @Override protected void onSelect(int n){if(choices.get(n).doUnequip(h,true,false))equip(h,i);}
            });return false;
        }
        int quick=com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero().quickslot.getSlot(i);
        i.detach(h.belongings.backpack);
        if(quick>=0)com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero().quickslot.setSlot(quick,i);
        Talent.onItemEquipped(h,i);i.activate(h);i.cursedKnown=true;
        if(i.cursed){EquipableItem.equipCursed(h);GLog.n(Messages.get(KindofMisc.class,"equip_cursed",i));}
        h.spendAndNext(1f);return true;
    }

    void turn(float time){
        if(!Float.isFinite(time)||time<=0)return;
        elapsed+=time;
        int energy=(int)(elapsed/TaintedMageRules.ENERGY_PERIOD);
        elapsed%=TaintedMageRules.ENERGY_PERIOD;
        com.shatteredpixel.shatteredpixeldungeon.Dungeon.energy+=energy;
    }
    @Override public boolean act(){spend(TICK);return true;}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("ring",ring);b.put("artifact",artifact);b.put("third",third);b.put("brewer",brewer);b.put("elapsed",elapsed);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);ring=(Ring)b.get("ring");artifact=(Artifact)b.get("artifact");third=(Artifact)b.get("third");brewer=(SuperBrewer)b.get("brewer");elapsed=b.getFloat("elapsed");}
}
