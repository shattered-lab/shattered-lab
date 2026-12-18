/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * MagneticHammer: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder fiveend. Tier 3; hits make the target's burning, poison, bleeding and similar effects tick extra times. The fork's DotBuff interface is replaced by advancing those buffs directly.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

import java.util.ArrayList;

public class MagneticHammer extends PackWeapon {

	{
		image = WeaponsBSheet.MAGNETIC_HAMMER;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.9f;

		tier = 3;
	}

	@Override
	public int min(int lvl) {
		return 3 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 20 + lvl*4;
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc", 2 + (isIdentified() ? buffedLvl() : 0) / 3);
	}

	//the damaging afflictions that can be sped up
	private static final Class<?>[] DOTS = { Burning.class, Poison.class, Bleeding.class, Ooze.class, Corrosion.class };

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		int extra = 2 + buffedLvl() / 3;
		ArrayList<Buff> dots = new ArrayList<>();
		for (Buff b : defender.buffs()) {
			for (Class<?> c : DOTS) {
				if (c.isInstance(b)) dots.add(b);
			}
		}
		for (Buff b : dots) {
			for (int i = 0; i < extra && defender.isAlive() && defender.buff(b.getClass()) == b; i++) {
				b.act();
			}
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 3;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	//resonance: a shockwave around the hero hits every enemy within 2 tiles and pushes it back one tile
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		float multi = 1f + 0.2f * buffedLvl();
		for (Char ch : enemiesNear(hero, 2)) {
			int dmg = Math.round(damageRoll(hero) * multi);
			ch.damage(dmg, this);
			if (ch.sprite != null) ch.sprite.flash();
			if (ch.isAlive()) {
				Ballistica trajectory = new Ballistica(hero.pos, ch.pos, Ballistica.STOP_TARGET);
				trajectory = new Ballistica(trajectory.collisionPos, trajectory.path.get(trajectory.path.size() - 1), Ballistica.PROJECTILE);
				WandOfBlastWave.throwChar(ch, trajectory, 1, true, false, this);
			}
		}
		CellEmitter.get(hero.pos).burst(Speck.factory(Speck.STAR), 12);
		Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
		hero.sprite.operate(hero.pos);
		GLog.p(Messages.get(this, "ability_used"));
		hero.spendAndNext(hero.attackDelay());
		Invisibility.dispel();
		afterAbilityUsed(hero);
	}

	@Override
	public String abilityInfo() {
		return Messages.get(this, "ability_desc", 100 + 20 * (levelKnown ? buffedLvl() : 0));
	}
}
