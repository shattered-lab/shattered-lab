// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Scaled buff (tcpd/actors/buffs/Resizing.kt), for Crowd Diversity: a monster of another size. Its size
// scales its attack, health, damage reduction, speed and evasion and its sprite. Bosses and minibosses can't have it.
// The fork recomputed the monster's max HP from its first max HP whenever its shield was updated; here the max HP is
// changed when the size changes (the game saves max HP), from the max HP it had before its first change.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

public class Resizing extends Buff implements TcBuffs.AttackAmplification, TcBuffs.Timescale, TcBuffs.DrRoll,
		TcBuffs.DefSkillChange, TcBuffs.PersistHeapNesting {

	public static final float MIN_THRESHOLD = 0.5f;
	public static final float MAX_THRESHOLD = 1.75f;

	private static final String FACTOR = "factor";
	private static final String BASE_HT = "base_ht";

	private float factor = 1f;
	//the max HP before the first change (the fork's ExtraCharData.originalHT)
	private int baseHT = -1;

	@Override
	public boolean attachTo(Char target){
		if (target.properties().contains(Char.Property.BOSS) || target.properties().contains(Char.Property.MINIBOSS)){
			return false;
		}
		if (super.attachTo(target)){
			target.needsShieldUpdate = true;
			return true;
		}
		return false;
	}

	@Override
	public void detach(){
		target.needsShieldUpdate = true;
		super.detach();
	}

	public float factor(){
		return factor;
	}

	public Resizing multiply(float factor){
		this.factor *= factor;
		if (this.factor < MIN_THRESHOLD) this.factor = MIN_THRESHOLD;
		if (target != null){
			recalculateHT();
			if (target.sprite != null) fx(true);
		}
		return this;
	}

	public void multiplyRandom(){
		multiply(Random.NormalFloat(MIN_THRESHOLD, MAX_THRESHOLD));
	}

	//the fork's Char.recalculateHT for monsters: max HP from the first max HP, health kept in proportion
	private void recalculateHT(){
		if (!(target instanceof Mob) || target instanceof NPC || target.properties().contains(Char.Property.BOSS)) return;
		if (baseHT < 0) baseHT = target.HT;
		float curHPPercentage = target.HP / (float) target.HT;
		target.HT = (int) (baseHT * htMultiplier());
		target.HP = (int) (target.HT * curHPPercentage);
	}

	@Override
	public float attackMultiplier(){
		return forwardBuff();
	}

	@Override
	public float speedFactor(){
		return backwardAsimptBuff();
	}

	public float htMultiplier(){
		float b = forwardBuff();
		if (factor > 1.25f) b *= 1.25f;
		return b;
	}

	@Override
	public int drRollBonus(){
		return 0;
	}

	@Override
	public float verySketchyDrMultBonus(){
		return forwardBuff();
	}

	@Override
	public float defRollMultiplier(Char attacker){
		return backwardsToZeroBuff();
	}

	@Override
	public void applyNestingEffect(Char target){
		Buff.affect(target, Resizing.class).multiply(factor);
	}

	//for what grows with size
	private float forwardBuff(){
		float f = Math.max(factor, MIN_THRESHOLD);
		if (f < MAX_THRESHOLD){
			return 0.333777f * (float) Math.pow(f, 3) + 0.66622293f;
		} else {
			//straight out after 1.75
			return f * 1.4f + 0.00506f;
		}
	}

	//for what shrinks with size, flattening out at 0.5
	private float backwardAsimptBuff(){
		float f = Math.max(factor, MIN_THRESHOLD);
		return 0.491147f * (float) Math.pow(f, -2) + 0.5088528f;
	}

	//for what shrinks with size, down to 0 at size 3
	private float backwardsToZeroBuff(){
		if (factor < 1f) return backwardAsimptBuff();
		return Math.max(1.5f - factor / 2, 0f);
	}

	@Override
	public int icon(){
		return BuffIndicator.UPGRADE;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(0x00FFFF);
	}

	private static String two(float v){
		return Messages.decimalFormat("##.##", Math.round(v * 100) / 100.0);
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", Math.round(factor * 100f), two(attackMultiplier()), two(verySketchyDrMultBonus()),
				two(backwardsToZeroBuff()), two(htMultiplier()), two(speedFactor()));
	}

	@Override
	public void fx(boolean on){
		if (target.sprite == null) return;
		if (on){
			target.sprite.scale.set(GameMath.gate(MIN_THRESHOLD, factor, MAX_THRESHOLD));
			if (target.sprite.parent != null) target.sprite.place(target.pos);
		} else {
			target.sprite.scale.set(1f);
		}
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(FACTOR, factor);
		bundle.put(BASE_HT, baseHT);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		factor = bundle.getFloat(FACTOR);
		baseHT = bundle.contains(BASE_HT) ? bundle.getInt(BASE_HT) : -1;
	}
}
