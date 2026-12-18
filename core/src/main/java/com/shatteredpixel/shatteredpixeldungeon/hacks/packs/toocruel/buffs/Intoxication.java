// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Intoxication buff (tcpd/actors/buffs/Intoxication.kt): potions (Intoxication), damage taken (Plague)
// and water (Bad Plumbing, ToxicWaterTracker) raise its level. From 100 on it brings minor ailments, from 150 on
// major ones too; it wears off a few points at a time.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Intoxication extends Buff {

	public static final float POTION_INTOXICATION = 55f;
	public static final float EXOTIC_INTOXICATION = 80f;

	private static final float BASE = 50f;
	public static final float DANGER_1 = BASE * 2f;
	public static final float DANGER_2 = BASE * 3f;
	public static final float DANGER_3 = BASE * 4f;
	public static final float DANGER_4 = BASE * 5f;

	private static final String LEVEL = "level";

	{
		type = buffType.NEGATIVE;
	}

	protected float level = 0f;

	@Override
	public boolean act(){
		//the Library pauses the run's modifiers
		if (TooCruel.paused()){
			spend(TICK);
			return true;
		}
		//from 150 on a major ailment and a second minor one grow from 0 to sure at 200 (the fork wrote DANGER_3 in the
		//numerator here, a slip that kept the chance below zero until 200)
		if (level >= DANGER_1){
			if (level > DANGER_2 || Random.Float() < (level - DANGER_1) / (DANGER_2 - DANGER_1)){
				applyMinor(target);
			}

			if (level >= DANGER_2){
				if (level > DANGER_3 || Random.Float() < (level - DANGER_2) / (DANGER_3 - DANGER_2)){
					applyMajor(target);
				}
				if (level > DANGER_3 || Random.Float() < (level - DANGER_2) / (DANGER_3 - DANGER_2)){
					applyMinor(target);
				}

				if (level >= DANGER_3){
					if (level > DANGER_4 || Random.Float() < (level - DANGER_3) / (DANGER_4 - DANGER_3)){
						applyMajor(target);
					}
				}
			}
		}
		int rnd = Random.Int(4, 6);

		if (level <= DANGER_2){
			rnd = (int) (rnd * 1.6f);
		} else if (level <= DANGER_3){
			rnd = (int) (rnd * 1.2f);
		}

		level -= rnd;
		if (level <= 0) detach();
		spend(rnd);
		return true;
	}

	public float level(){
		return level;
	}

	public String toxicLevel(){
		String l;
		if (level > DANGER_4) l = "t_deadly";
		else if (level > DANGER_3) l = "t_heavy";
		else if (level > DANGER_2) l = "t_medium";
		else if (level > DANGER_1) l = "t_light";
		else l = "t_none";
		return Messages.get(this, l);
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", (int) level, toxicLevel());
	}

	@Override
	public String iconTextDisplay(){
		return Integer.toString((int) level);
	}

	@Override
	public int icon(){
		return BuffIndicator.POISON;
	}

	@Override
	public void tintIcon(Image icon){
		if (level > DANGER_4) icon.hardlight(0x8000ff);
		else if (level > DANGER_3) icon.hardlight(0xff0000);
		else if (level > DANGER_2) icon.hardlight(0xffaa00);
		else if (level > DANGER_1) icon.hardlight(0xffee00);
		else icon.hardlight(0x00ff00);
	}

	public void set(float level){
		this.level = Math.max(this.level, level);
	}

	public void extend(float duration){
		float previous = level;
		level += duration;
		notifyLevelChange(previous);
	}

	//damage that doesn't intoxicate (Plague)
	public static boolean ignored(Object source){
		return source instanceof Hunger || source instanceof Viscosity.DeferedDamage || source instanceof Burning
				|| source instanceof Blob || source instanceof RacingTheDeath;
	}

	public void processHit(int damage, Object source){
		if (damage <= 0 || ignored(source)) return;

		float power = 1f * damage / target.HT;

		//losing 25% hp equal to 1 base toxic level
		power *= 4 * BASE;

		power /= 1.5f;

		//extra intoxication equal to received damage
		power += damage;

		extend(power);
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(LEVEL, level);
	}

	//the fork read the level back as a whole number
	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		level = bundle.getFloat(LEVEL);
	}

	private void notifyLevelChange(float previous){
		if (previous < DANGER_1 && level >= DANGER_1){
			GLog.w(Messages.get(this, "notify_light"));
		} else if (previous < DANGER_2 && level >= DANGER_2){
			GLog.n(Messages.get(this, "notify_medium"));
		} else if (previous < DANGER_3 && level >= DANGER_3){
			GLog.n(Messages.get(this, "notify_heavy"));
			Sample.INSTANCE.play(Assets.Sounds.HEALTH_WARN, 1f, 1.5f);
		} else if (previous < DANGER_4 && level >= DANGER_4){
			GLog.n(Messages.get(this, "notify_deadly"));
			Sample.INSTANCE.play(Assets.Sounds.HEALTH_CRITICAL, 1f, 1.5f);
		}
	}

	public static void applyMajor(Char targ){
		switch (Random.Int(6)){
			case 0:
				Buff.affect(targ, Corrosion.class).set(Random.NormalFloat(3f, 5f), targ.HT / 20);
				break;
			case 1:
				Buff.prolong(targ, Paralysis.class, Random.NormalFloat(7f, 13f));
				break;
			case 2:
				Buff.prolong(targ, Weakness.class, Random.NormalFloat(15f, 25f));
				break;
			case 3:
				Buff.prolong(targ, Frost.class, Random.NormalFloat(15f, 25f));
				break;
			case 4:
				Buff.prolong(targ, Slow.class, Random.NormalFloat(20f, 35f));
				break;
			case 5:
				Buff.prolong(targ, Degrade.class, Random.NormalFloat(15f, 25f));
				break;
		}
	}

	public static void applyMinor(Char targ){
		switch (Random.Int(6)){
			case 0:
				Buff.affect(targ, Vulnerable.class, Random.Float(9f, 15f));
				break;
			case 1:
				Buff.prolong(targ, Blindness.class, Random.Float(9f, 15f));
				break;
			case 2:
				Buff.affect(targ, Chill.class, Random.NormalFloat(7f, 13f));
				break;
			case 3:
				//Racing the Death has no room for vertigo
				if (TooCruel.on(Tc.RACING_THE_DEATH)){
					applyMinor(targ);
				} else {
					Buff.prolong(targ, Vertigo.class, Random.NormalFloat(7f, 13f));
				}
				break;
			case 4:
				Buff.prolong(targ, Cripple.class, Random.NormalFloat(7f, 13f));
				break;
			case 5:
				Buff.prolong(targ, Roots.class, Random.NormalFloat(7f, 13f));
				break;
		}
	}

	//Bad Plumbing: every turn in water adds 5 to 10
	public static class ToxicWaterTracker extends Buff {

		{
			//kept through the Imp's vault (Hero.live), as the other hero buffs of the run
			revivePersists = true;
		}

		@Override
		public boolean act(){
			if (!TooCruel.paused() && Dungeon.level.map[target.pos] == Terrain.WATER){
				Buff.affect(target, Intoxication.class).extend(Random.NormalIntRange(5, 10));
			}
			spend(TICK);
			return true;
		}
	}
}
