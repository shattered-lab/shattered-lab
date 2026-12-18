// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's SteelBody buff (tcpd/actors/buffs/SteelBody.kt), Certainty of Steel: HP stays at 1 and every healed point
// becomes shield, 1:1 up to max HP of shield, then less and less, nothing at twice max HP. The hero starts with max
// HP of shield. Magical sleep (which ends at full HP) is ended by an electric spark, or by a 10% chance each turn.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

public class SteelBody extends NoDetachShieldBuff {

	public static final float REDUCTION_THRESHOLD = 1f;
	public static final float MAX_SHIELD = 2f;

	private static final String PARTIAL_SHIELDING = "partialShielding";

	{
		//act after the hero and other healing effects
		actPriority = HERO_PRIO - 2;
		revivePersists = true;
	}

	private float partialShielding = 0f;

	//the fork tested HP == HP here (always true), so a hero loaded with no shield left got max HP of shield again;
	//only a hero at full health (the new hero) is set to 1 HP with a full shield
	@Override
	public boolean attachTo(Char target){
		if (super.attachTo(target)){
			if (target.HP == target.HT && shielding() == 0){
				target.HP = 1;
				incShield(target.HT);
			}
			return true;
		}
		return false;
	}

	@Override
	public boolean act(){
		//the Library pauses the run's modifiers
		if (TooCruel.paused()){
			spend(TICK);
			return true;
		}
		if (target.HP > 1){
			float addShield = target.HP - 1;
			float reductionThreshold = target.HT * REDUCTION_THRESHOLD;
			float maxShield = target.HT * MAX_SHIELD;
			if (shielding() > reductionThreshold){
				float ratio = GameMath.gate(0f, (maxShield - shielding()) / reductionThreshold, 1f);
				addShield *= ratio;
			}

			addShield += partialShielding;

			if (addShield > 0){
				int intAdd = (int) addShield;
				partialShielding = addShield - intAdd;
				incShield(intAdd);
			}

			if (shielding() > maxShield){
				decShield(shielding() - (int) maxShield);
			}

			target.HP = 1;
		}

		wakeUp(target);

		spend(TICK);
		return true;
	}

	//magical sleep ends at full HP, which this body never has: an electric spark wakes the hero, or a 10% chance
	//in case the hero is immune to it
	public static void wakeUp(Char target){
		MagicalSleep sleep = target.buff(MagicalSleep.class);
		if (sleep != null){
			GameScene.add(Blob.seed(target.pos, 1, Electricity.class));
			if (Random.Float() < 0.1f){
				sleep.detach();
			}
		}
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(PARTIAL_SHIELDING, partialShielding);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		partialShielding = bundle.getFloat(PARTIAL_SHIELDING);
	}
}
