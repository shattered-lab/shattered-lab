/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * TrickSand: from Warped Pixel Dungeon (GabriWar, GPLv3), via Re-ARranged Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class TrickSand extends PackWeapon {

	{
		image = MeleeSheet.TRICK_SAND;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.3f;

		tier = 1;
		RCH = 2;    //extra reach
	}

	@Override
	public int max(int lvl) {
		return  5*(tier) +      //5 base, down from 10
				lvl*(tier);     //+1 per level, down from +2
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//deals its damage a second time against magically shielded targets
		if (defender.shielding() > 0){
			defender.damage(damage, this);
		}
		//blinds on hit, or deals 50% bonus damage to already blinded targets
		if (defender.buff(Blindness.class) != null) {
			defender.damage(Math.round(damage * 0.5f), this);
		} else {
			Buff.prolong(defender, Blindness.class, 6f);
		}
		return super.proc(attacker, defender, damage);
	}

	//a cloud on a tile within reach: every enemy in it and beside it is blinded, no damage
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;
		if (!Dungeon.level.heroFOV[target] || Dungeon.level.distance(hero.pos, target) > reachFactor(hero)){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_target_range"));
			return;
		}
		beforeAbilityUsed(hero, null);
		int turns = 4 + buffedLvl();
		hero.sprite.zap(target);
		for (int n : PathFinder.NEIGHBOURS9){
			int c = target + n;
			if (c < 0 || c >= Dungeon.level.length() || Dungeon.level.solid[c]) continue;
			if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.DUST), 6);
			Char ch = Actor.findChar(c);
			if (ch != null && ch != hero && ch.alignment == Char.Alignment.ENEMY){
				Buff.prolong(ch, Blindness.class, turns);
			}
		}
		SpatialSound.play(Assets.Sounds.PUFF, target, 1f, 0.8f);
		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", 4 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(4 + level);
	}
}
