/*
 * Shattered Lab, content pack "Experienced: fishing & smithing".
 * FantasmalStabber: from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon.
  * A very fast dagger: five stabs a turn, ignoring armor, stronger on unaware enemies; each stab slightly charges artifacts and wands.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;

public class FantasmalStabber extends BlacksmithWeapon {

	{
		image = FishingSheet.FANTASMAL_STABBER;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 0.9f;

		DLY = 1/5f;
	}

	@Override
	public int min(int lvl) {
		return super.min(lvl)/4;
	}

	@Override
	public int max(int lvl) {
		return super.max(lvl)/4;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		int dmg = super.proc(attacker, defender, damage);
		//the blade slips through armor
		dmg += defender.drRoll();
		if (attacker instanceof Hero){
			for (Buff b : attacker.buffs()) {
				if (b instanceof Artifact.ArtifactBuff && !((Artifact.ArtifactBuff) b).isCursed()) {
					((Artifact.ArtifactBuff) b).charge((Hero) attacker, 0.3f);
				}
			}
			for (Wand.Charger c : attacker.buffs(Wand.Charger.class)){
				c.gainCharge(0.15f);
			}
		}
		return dmg;
	}

	@Override
	public int damageRoll(Char owner) {
		if (owner instanceof Hero) {
			Hero hero = (Hero)owner;
			Char enemy = hero.attackTarget();
			if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) {
				//deals 50% toward max to max on surprise, instead of min to max.
				int diff = max() - min();
				int damage = augment.damageFactor(Hero.heroDamageIntRange(
						min() + Math.round(diff*0.50f),
						max()));
				int exStr = hero.STR() - STRReq();
				if (exStr > 0) {
					damage += Hero.heroDamageIntRange(0, exStr);
				}
				return damage;
			}
		}
		return super.damageRoll(owner);
	}

	@Override
	public String targetingPrompt() {
		return prompt();
	}

	@Override
	public boolean useTargeting(){
		return false;
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		Dagger.sneakAbility(hero, target, 10, 2, this);
	}
}
