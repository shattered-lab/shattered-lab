// SPDX-License-Identifier: GPL-3.0-or-later
// Ported from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import java.util.ArrayList;
/** Conventional equipped artifact; gains experience only on hostile hits. */
public class SnowballMaker extends Artifact {
    private static final String THROW="THROW";
    {image=AntiworldJasg.MAKER;unique=true;levelCap=10;chargeCap=3;charge=3;defaultAction=THROW;levelKnown=true;cursedKnown=true;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(isEquipped(h))a.add(THROW);return a;}
    @Override public void execute(Hero h,String action){super.execute(h,action);if(!THROW.equals(action))return;if(!isEquipped(h)||cursed||charge<=0){GLog.w(Messages.get(this,"unready"));return;}
        GameScene.selectCell(new CellSelector.Listener(){@Override public String prompt(){return Messages.get(SnowballMaker.this,"prompt");}@Override public void onSelect(Integer c){if(c!=null)throwAt(h,c);}});
    }
    public boolean throwAt(Hero h,int c){
            if(!h.isAlive()||!isEquipped(h)||cursed||charge<=0||!Dungeon.level.insideMap(c)||!Dungeon.level.heroFOV[c]||c==h.pos)return false;
            Char target=Actor.findChar(c);if(target==null)target=JasgMobs.targetAt(c);if(target==null||target.alignment!=Char.Alignment.ENEMY)return false;
            charge--;Char hit=JasgMobs.snowball(h.pos,c,h,2+level()/3,JasgRules.chill(level()),level()>=9);
            if(hit!=null&&hit.alignment==Char.Alignment.ENEMY&&level()<levelCap&&++exp>=JasgRules.hits(level())){exp=0;upgrade();}updateQuickslot();h.spendAndNext(1f);
        return true;
    }
    @Override protected ArtifactBuff passiveBuff(){return new Recharger();}
    public class Recharger extends ArtifactBuff {@Override public boolean act(){if(!isCursed()&&charge<chargeCap){partialCharge+=RingOfEnergy.artifactChargeMultiplier(target)/10f;if(partialCharge>=1){partialCharge-=1;charge++;updateQuickslot();}}else if(charge>=chargeCap)partialCharge=0;spend(TICK);return true;}}
}
