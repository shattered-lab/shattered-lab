// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's PerfectInformation buff (tcpd/actors/buffs/PerfectInformation.kt): lasting Mind Vision and Awareness,
// and every floor is magic-mapped when the hero arrives.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.watabou.utils.Bundle;

public class PerfectInformation extends Buff implements TcBuffs.SwitchLevel {

	private static final String WANT_MM = "want_magic_mapping";
	//Scroll.TIME_TO_READ
	private static final float TIME_TO_READ = 1f;

	{
		//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
		revivePersists = true;
	}

	private boolean wantMM = true;

	@Override
	public boolean act(){
		//the Library pauses the run's modifiers
		if (TooCruel.paused()){
			spend(TICK);
			return true;
		}
		Buff.prolong(target, MindVision.class, MindVision.DURATION);
		Buff.prolong(target, Awareness.class, Awareness.DURATION);
		if (wantMM && target instanceof Hero){
			Hero hero = (Hero) target;
			//the fork made this anonymous scroll, then read a new one: that identified the scroll of magic mapping
			//and counted a use in the catalog on every floor
			ScrollOfMagicMapping s = new ScrollOfMagicMapping();
			s.anonymize();
			s.setCurrent(hero);
			s.doRead();
			hero.spend(-TIME_TO_READ);
			wantMM = false;
		}
		spend(TICK);
		return true;
	}

	//act before the hero's first turn on the floor
	public void pushBackInTime(){
		clearTime();
		spend(-TICK);
	}

	@Override
	public void onSwitchLevel(){
		pushBackInTime();
		wantMM = true;
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(WANT_MM, wantMM);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		wantMM = bundle.getBoolean(WANT_MM);
	}
}
