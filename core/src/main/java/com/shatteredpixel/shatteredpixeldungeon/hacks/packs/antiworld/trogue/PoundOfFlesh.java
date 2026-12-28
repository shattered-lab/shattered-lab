/* Shattered Lab. Adapted from Antiworld Pixel Dungeon by artstrnv-code
 * (GPL-3.0-or-later), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

public class PoundOfFlesh extends Artifact {
	public static final String AC_FORM="FORM", AC_DASH="DASH";
	private int remaining;
	private boolean dashReady, unbounded;
	{image=RogueArt.FLESH;levelCap=10;charge=chargeCap=6;defaultAction=AC_FORM;unique=true;bones=false;}
	@Override public ArrayList<String> actions(Hero h){
		ArrayList<String> a=new ArrayList<>();
		if (isEquipped(h) && RogueForm.rogue(h)){a.add(AC_FORM);if (dashReady && !RogueForm.ghost(h)) a.add(AC_DASH);}
		return a;
	}
	@Override public boolean doUnequip(Hero h,boolean collect,boolean single){return false;}
	@Override public int value(){return 0;}
	@Override public int visiblyUpgraded(){return levelKnown?level():0;}
	@Override public int buffedVisiblyUpgraded(){return visiblyUpgraded();}
	@Override public Item upgrade(){super.upgrade();chargeCap=capacity();return this;}
	public int capacity(){return unbounded ? level()+6 : Math.min(level()+6,10);}
	public int remaining(){return remaining;}
	public void clearMaterialTimer(){remaining=0;dashReady=false;}
	public int charges(){return charge;}
	@Override public void execute(Hero h,String action){
		if (!isEquipped(h) || !RogueForm.rogue(h) || h.buff(RogueCrown.MeatForm.class)!=null) return;
		if (AC_DASH.equals(action)){dash(h);return;}
		if (!AC_FORM.equals(action)) return;
		if (RogueForm.ghost(h)){
			if (charge<=0 || !RogueForm.leave(h)){GLog.w(Messages.get(this,"unavailable"));return;}
			h.HP=Math.max(1,h.HP);
			consume(h);RogueForm.materialized(h);
		} else {
			if (RogueForm.negative(h)){GLog.w(Messages.get(this,"negative"));return;}
			RogueForm.enter(h,0,false);remaining=0;dashReady=false;
		}
		h.spendAndNext(1f);updateQuickslot();
	}
	private void consume(Hero h){
		if (charge<=0) return;
		charge--;remaining=8;
		dashReady=charge==0 && h.hasTalent(Talent.DIVE_SHADOWS);
		int diff=h.lvl-(1+level()*2)-Math.max(0,level()-6);
		exp+=Math.max(1,Math.round(10f*(float)Math.pow(diff>=0?1.1:.75,Math.abs(diff))));
		if ((unbounded || level()<levelCap) && exp>=50+50*level()){exp-=50+50*level();upgrade();}
	}
	public void directCharge(int n){charge=Math.min(chargeCap,charge+n);updateQuickslot();}
	@Override public void charge(Hero h,float amount){
		if (!RogueForm.ghost(h)) return;
		partialCharge+=.5f*amount;
		while(partialCharge>=1 && charge<chargeCap){partialCharge--;directCharge(1);}
		if(charge>=chargeCap) partialCharge=0;
	}
	private void dash(Hero h){
		if (!dashReady || RogueForm.ghost(h)) return;
		GameScene.selectCell(new CellSelector.Listener(){
			@Override public String prompt(){return Messages.get(PoundOfFlesh.this,"dash_prompt");}
			@Override public void onSelect(Integer cell){
				if (cell==null || !dashReady || RogueForm.ghost(h) || !Dungeon.level.insideMap(cell)
						|| Dungeon.level.distance(h.pos,cell)>5 || !Dungeon.level.passable[cell] || Actor.findChar(cell)!=null) return;
				if (h.pointsInTalent(Talent.DIVE_SHADOWS)==1
						&& new Ballistica(h.pos,cell,Ballistica.PROJECTILE).collisionPos!=cell) return;
				dashReady=false;remaining=2;
				ScrollOfTeleportation.appear(h,cell);Dungeon.observe();h.spendAndNext(1f);
			}
		});
	}
	@Override protected ArtifactBuff passiveBuff(){return new FleshCycle();}
	public class FleshCycle extends ArtifactBuff {
		@Override public boolean act(){
			if (!(target instanceof Hero) || !RogueForm.rogue((Hero)target)){spend(TICK);return true;}
			Hero h=(Hero)target;
			//coop: the form doesn't change while the hero lies on the ground
			if (h.isDowned()){spend(TICK);return true;}
			if (h.buff(RogueCrown.MeatForm.class)!=null){spend(TICK);return true;}
			boolean next=RogueForm.bloodied(h);
			if (next!=unbounded){unbounded=next;chargeCap=capacity();charge=Math.min(charge,chargeCap);}
			if (RogueForm.ghost(h)){
				remaining=0;dashReady=false;
				if (charge<chargeCap){
					float delay=Math.max(5,45-(chargeCap-charge)-5*Math.max(0,level()-7)/3f);
					partialCharge+=2f*com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy.artifactChargeMultiplier(h)/delay;
					while(partialCharge>=1 && charge<chargeCap){partialCharge--;directCharge(1);}
					if (charge==chargeCap) partialCharge=0;
				}
			} else if (--remaining<=0){
				if (charge>0) consume(h);
				else if (!RogueForm.negative(h)){RogueForm.enter(h,0,false);dashReady=false;}
			}
			updateQuickslot();spend(TICK);return true;
		}
	}
	@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("remaining",remaining);b.put("dashReady",dashReady);b.put("unbounded",unbounded);}
	@Override public void restoreFromBundle(Bundle b){unbounded=b.getBoolean("unbounded");super.restoreFromBundle(b);chargeCap=capacity();charge=Math.min(chargeCap,b.getInt("charge"));remaining=b.getInt("remaining");dashReady=b.getBoolean("dashReady");}
}
