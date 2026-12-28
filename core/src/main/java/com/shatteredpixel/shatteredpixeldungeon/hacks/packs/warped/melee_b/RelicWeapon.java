/*
 * Shattered Lab, content pack "Warped: weapons II".
 * RelicWeapon: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Sprouted Pixel Dungeon (dachhack).
 * Base of the unique tier-6 relic weapons (Warped's RelicMeleeWeapon): they charge up while wielded and then give an active power.
 * Changes: charge rate is 1 + level (the fork's level only, which left an unupgraded relic dead); the fork's boss bonus and reinforcement are left out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class RelicWeapon extends WeaponB {

	{
		tier = 6;
		bones = false;
		unique = true;
	}

	public int charge = 0;
	public int chargeCap = 1000;

	@Override
	public void activate(Char ch) {
		super.activate(ch);
		if (ch instanceof Hero) {
			Buff.affect(ch, RelicCharge.class);
		}
	}

	protected int power() {
		return 1 + Math.max(0, level());
	}

	@Override
	public String status() {
		if (charge >= chargeCap) {
			return Messages.get(this, "status_ready");
		} else {
			return charge + "/" + chargeCap;
		}
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (charge >= chargeCap) {
			desc += "\n\n" + Messages.get(this, "desc_charged");
		} else {
			desc += "\n\n" + Messages.get(this, "desc_charging", charge, chargeCap);
		}
		return desc;
	}

	//called once a turn while the relic is in hand
	void tick() {
		if (charge < chargeCap) {
			charge = Math.min(chargeCap, charge + power());
			if (charge >= chargeCap) {
				GLog.w(Messages.get(this, "charged"));
			}
			updateQuickslot();
		}
	}

	private static final String CHARGE = "charge";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CHARGE, charge);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		charge = bundle.getInt(CHARGE);
	}

	//charges the relic in the hero's hands; it goes when no relic is wielded
	public static class RelicCharge extends Buff {

		@Override
		public boolean act() {
			Hero hero = Party.of(this);
			boolean any = false;
			if (hero != null) {
				if (hero.belongings.weapon instanceof RelicWeapon) {
					((RelicWeapon) hero.belongings.weapon).tick();
					any = true;
				}
				if (hero.belongings.secondWep instanceof RelicWeapon) {
					((RelicWeapon) hero.belongings.secondWep).tick();
					any = true;
				}
			}
			if (!any) {
				detach();
				return true;
			}
			spend(TICK);
			return true;
		}
	}
}

