/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * Flute: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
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

public class Flute extends PackWeapon {

	{
		image = MeleeSheet.FLUTE;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.3f;

		tier = 2;
		RCH = 2;    //extra reach
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		resonate(attacker, defender, 2);
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	//a lullaby: every enemy within 3 tiles in view is slowed and grows drowsy; no damage is done
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		java.util.ArrayList<Char> near = enemiesNear(hero, 3);
		if (near.isEmpty()){
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_target"));
			return;
		}
		beforeAbilityUsed(hero, null);
		int turns = 3 + buffedLvl();
		for (Char ch : near){
			Buff.prolong(ch, Slow.class, turns);
			Buff.affect(ch, Drowsy.class);
			if (ch.sprite != null) ch.sprite.emitter().burst(Speck.factory(Speck.NOTE), 3);
		}
		hero.sprite.operate(hero.pos);
		hero.sprite.emitter().start(Speck.factory(Speck.NOTE), 0.3f, 5);
		SpatialSound.play(Assets.Sounds.CHARMS, hero, 0.8f, 1.4f);
		Invisibility.dispel();
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc", 3 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return Integer.toString(3 + level);
	}
}
