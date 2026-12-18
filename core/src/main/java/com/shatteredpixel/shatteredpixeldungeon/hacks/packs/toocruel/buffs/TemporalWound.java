// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's TemporalWound (tcpd/actors/buffs/TemporalWound.kt): with Timeless Body every hit lands as one of these
// and deals its damage 5 turns later.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class TemporalWound extends FlavourBuff implements Buff.DOTbuff, Hero.Doom {

	{
		type = buffType.NEGATIVE;
	}

	private static final float DELAY = 5f;
	private static final String DAMAGE = "damage";
	private static final int DAMAGE_COLOR = 0x79e3d2;

	public int damage = 0;

	public void setAndDelay(int damage){
		this.damage = Math.max(damage, this.damage);
		if (target != null) target.needsIncomingDOTUpdate = true;
		postpone(DELAY);
	}

	@Override
	public boolean act(){
		//the Library pauses the run's modifiers
		if (TooCruel.paused()){
			spend(TICK);
			return true;
		}
		target.damage(damage, this);
		return super.act();
	}

	@Override
	public int totalIncomingDMG(){
		return damage;
	}

	@Override
	public int icon(){
		return BuffIndicator.PREPARATION;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(DAMAGE_COLOR);
	}

	@Override
	public float iconFadePercent(){
		return Math.max(0f, (DELAY - visualcooldown()) / DELAY);
	}

	@Override
	public String iconTextDisplay(){
		return Integer.toString(damage);
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", damage, dispTurns());
	}

	@Override
	public void detach(){
		if (target != null) target.needsIncomingDOTUpdate = true;
		super.detach();
	}

	@Override
	public void onDeath(){
		Dungeon.fail(getClass());
		GLog.n(Messages.get(this, "ondeath"));
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(DAMAGE, damage);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		damage = bundle.getInt(DAMAGE);
	}
}
