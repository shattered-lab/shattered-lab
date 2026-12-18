// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's GoldenBody buff (tcpd/actors/buffs/GoldenBody.kt), Golden Colossus: as Certainty of Steel, but the shield
// is the gold. The shield follows a sigmoid of the gold that nears twice max HP; losing shield loses gold, and each
// healed point becomes scalingDepth/5+1 gold while the shield is below max HP.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.GameMath;

public class GoldenBody extends NoDetachShieldBuff {

	private static final int ASIMPT_LIMIT = 2;
	//picked by tweaking the curve by hand
	private static final float CURVE = 4.57f;

	{
		//act after the hero and other healing effects
		actPriority = HERO_PRIO - 2;
		revivePersists = true;
	}

	//as SteelBody: the fork's HP == HP test gave a loaded hero with no gold left a full shield's worth of gold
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

	//nears twice max HP of shield, never reaches it. The early curve stays about the same, so a high level hero has
	//about the same shield at low gold as a low level hero, but a higher max shield
	public int goldToShield(int gold){
		if (gold == 0) return 0;
		int upperLimit = target.HT * ASIMPT_LIMIT - 1;
		double s = ASIMPT_LIMIT * target.HT;
		return Math.min((int) (2.0 * s / (1.0 + Math.pow(Math.E, -gold / (dungeonScaling() * s))) - s), upperLimit);
	}

	public int shieldToGold(int shield){
		if (shield == 0) return 0;
		int max = target.HT * ASIMPT_LIMIT - 1;
		if (shield > max) return shieldToGold(max);
		double s = ASIMPT_LIMIT * target.HT;
		return (int) (-dungeonScaling() * s * Math.log(2.0 * s / (shield + s) - 1.0));
	}

	private int healingToGoldRatio(){
		return Dungeon.scalingDepth() / 5 + 1;
	}

	private double dungeonScaling(){
		return CURVE * (1.0 + Dungeon.scalingDepth() / 50.0);
	}

	private void recalculate(){
		int goldShield = shielding();
		int shielding = super.shielding();
		if (goldShield > shielding){
			super.incShield(goldShield - shielding);
		} else if (goldShield < shielding){
			super.decShield(shielding - goldShield);
		}
	}

	@Override
	public boolean act(){
		//the Library pauses the run's modifiers
		if (TooCruel.paused()){
			spend(TICK);
			return true;
		}
		recalculate();
		if (target.HP > 1){
			int addGold = (target.HP - 1) * healingToGoldRatio();
			target.HP = 1;
			//gold only while the shield is below max HP
			if (shielding() < target.HT){
				Dungeon.gold += addGold;
				if (target.sprite != null){
					target.sprite.showStatusWithIcon(CharSprite.NEUTRAL, Integer.toString(addGold), FloatingText.GOLD);
				}
			}
		}
		SteelBody.wakeUp(target);
		spend(TICK);
		return true;
	}

	@Override
	public void incShield(int amt){
		int shield = shielding();
		int max = target.HT * ASIMPT_LIMIT - 1;
		if (shield >= max){
			return;
		}
		int newShielding = (int) GameMath.gate(shield, shield + amt, max);
		Dungeon.gold = shieldToGold(newShielding);
		recalculate();
	}

	@Override
	public void decShield(int amt){
		if (amt == 0) return;
		int shield = shielding();
		if (amt >= shield){
			Dungeon.gold = 0;
			super.decShield(super.shielding());
			return;
		}
		int gold = shieldToGold(shield);
		int newGold = shieldToGold(shield - amt);
		Dungeon.gold -= gold - newGold;
		if (Dungeon.gold < 0){
			Dungeon.gold = 0;
		}
		recalculate();
	}

	@Override
	public int shielding(){
		return target == null ? 0 : goldToShield(Dungeon.gold);
	}
}
