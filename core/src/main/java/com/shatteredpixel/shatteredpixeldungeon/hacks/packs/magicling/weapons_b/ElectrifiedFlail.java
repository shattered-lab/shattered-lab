/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * ElectrifiedFlail: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder fiveend. Tier 3; can be switched to an electric mode. The fork's wand-cast lightning is replaced by a lightning strike ability.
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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;

import java.util.ArrayList;

public class ElectrifiedFlail extends PackWeapon {

	private static final String AC_TOGGLE = "TOGGLE_ENERGY";
	private static final String ENERGIZED = "energized";

	public boolean energized = false;

	{
		image = WeaponsBSheet.ELECT_FLAIL;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;

		tier = 3;
		ACC = 0.8f; //inaccurate
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 25 + lvl*5;
	}

	@Override
	public int image() {
		return energized ? WeaponsBSheet.ELECT_FLAIL_ON : WeaponsBSheet.ELECT_FLAIL;
	}

	//the fork's flail cannot ambush
	@Override
	public int damageRoll(Char owner) {
		if (energized) {
			return Random.NormalIntRange(min(), max());
		}
		return super.damageRoll(owner);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (energized) {
			//the blow turns into a shock of the same size and arcs to those standing next to the target
			int shock = Random.NormalIntRange(min(), max());
			shock(defender, shock);
			arc(attacker, defender, shock, false);
			return 0;
		}
		return super.proc(attacker, defender, damage);
	}

	private void shock(Char ch, int dmg) {
		ch.damage(dmg, new DM100.LightningBolt());
		if (ch.sprite != null) {
			ch.sprite.flash();
			ch.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
		}
	}

	//enemies within 1 tile of the centre (2 if it stands in water)
	private ArrayList<Char> arcTargets(Char attacker, Char center) {
		ArrayList<Char> targets = new ArrayList<>();
		int dist = Dungeon.level.water[center.pos] ? 2 : 1;
		for (Char ch : Actor.chars()) {
			if (ch == attacker || ch == center || !ch.isAlive()
					|| ch.alignment == attacker.alignment || ch.alignment == Char.Alignment.NEUTRAL
					|| Dungeon.level.distance(center.pos, ch.pos) > dist) {
				continue;
			}
			targets.add(ch);
		}
		return targets;
	}

	private void arc(Char attacker, Char center, int dmg, boolean fx) {
		ArrayList<Char> targets = arcTargets(attacker, center);
		for (Char ch : targets) {
			shock(ch, dmg);
		}
		if (fx && attacker.sprite != null && attacker.sprite.parent != null && center.sprite != null) {
			ArrayList<Lightning.Arc> arcs = new ArrayList<>();
			arcs.add(new Lightning.Arc(attacker.sprite.center(), center.sprite.center()));
			for (Char ch : targets) {
				if (ch.sprite != null) arcs.add(new Lightning.Arc(center.sprite.center(), ch.sprite.center()));
			}
			attacker.sprite.parent.addToFront(new Lightning(arcs, null));
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		}
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero)) actions.add(AC_TOGGLE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_TOGGLE)) {
			return Messages.get(this, energized ? "action_off" : "action_on");
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_TOGGLE) && isEquipped(hero)) {
			energized = !energized;
			updateQuickslot();
			GLog.i(Messages.get(this, energized ? "toggled_on" : "toggled_off"));
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ENERGIZED, energized);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		energized = bundle.getBoolean(ENERGIZED);
	}

	//a thunder strike: a blow that cannot miss, then lightning of weapon size arcs to the target's neighbours
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		strike(hero, target, (h, enemy) -> {
			if (h.attack(enemy, 1f, 0, Char.INFINITE_ACCURACY)) {
				Wound.hit(enemy);
			}
			int dmg = Random.NormalIntRange(min(), max());
			shock(enemy, dmg);
			arc(h, enemy, dmg, true);
			if (!enemy.isAlive()) onAbilityKill(h, enemy);
		});
	}
}
