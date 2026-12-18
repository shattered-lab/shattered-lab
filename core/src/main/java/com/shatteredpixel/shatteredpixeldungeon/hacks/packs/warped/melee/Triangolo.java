/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * Triangolo: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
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

public class Triangolo extends PackWeapon {

	{
		image = MeleeSheet.TRIANGOLO;
		hitSound = Assets.Sounds.HIT_PARRY;
		hitSoundPitch = 1.3f;

		tier = 1;
	}

	//reach grows by 1 per upgrade, to a max of 4
	@Override
	public int reachFactor(Char owner) {
		int reach = super.reachFactor(owner);
		if (!(owner instanceof Hero && RingOfForce.fightingUnarmed((Hero) owner))){
			reach += Math.min(3, Math.max(0, buffedLvl()));
		}
		return reach;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		resonate(attacker, defender, 1);
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	private int turns(int level){
		return 2 + level / 2;
	}

	//one clear chime: every enemy within 2 tiles in view reels with vertigo and takes a quarter of a strike
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		java.util.ArrayList<Char> near = enemiesNear(hero, 2);
		if (near.isEmpty()){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
			return;
		}
		beforeAbilityUsed(hero, null);
		for (Char ch : near){
			Buff.prolong(ch, Vertigo.class, turns(buffedLvl()));
			ch.damage(Math.max(1, damageRoll(hero) / 4), this);
			if (ch.sprite != null) ch.sprite.emitter().burst(Speck.factory(Speck.NOTE), 3);
		}
		hero.sprite.operate(hero.pos);
		new Flare(6, 18).color(0xFFE080, true).show(hero.sprite, 0.6f).angularSpeed = 180;
		SpatialSound.play(Assets.Sounds.HIT_PARRY, hero, 1f, 1.6f);
		SpatialSound.playDelayed(Assets.Sounds.HIT_PARRY, 0.15f, hero, 0.8f, 1.9f);
		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", turns(levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(turns(level));
	}
}
