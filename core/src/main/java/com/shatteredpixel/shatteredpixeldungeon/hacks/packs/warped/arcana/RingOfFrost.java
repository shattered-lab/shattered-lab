/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * RingOfFrost: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;

public class RingOfFrost extends Artifact {

	{
		image = ArcanaSheet.RING_FROST;

		levelCap = 10;

		charge = 0;
		partialCharge = 0;
		chargeCap = 100;

		defaultAction = AC_BLAST;
	}

	private int consumedpts = 0;

	public static final String AC_BLAST = "BLAST";
	public static final String AC_ADD = "ADD";

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && charge == chargeCap && !cursed)
			actions.add(AC_BLAST);
		if (isEquipped(hero) && level() < levelCap && !cursed)
			actions.add(AC_ADD);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_BLAST)) {

			if (!isEquipped(hero))
				GLog.i(Messages.get(this, "not_equipped"));
			else if (charge != chargeCap)
				GLog.i(Messages.get(this, "not_charged"));
			else {
				blast(hero.pos);
				charge = 0;
				updateQuickslot();
				GLog.p(Messages.get(this, "blast"));
				CellEmitter.get(hero.pos).start(SnowParticle.FACTORY, 0.2f, 6);
			}

		} else if (action.equals(AC_ADD)) {
			GameScene.selectItem(itemSelector);
		}
	}

	private int distance() {
		return (level() * 2) + 1;
	}

	public void blast(int cell) {
		int lvl = Math.max(1, level());
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			int dist = Dungeon.level.distance(cell, mob.pos);
			if (dist <= distance() && mob.alignment != Char.Alignment.ALLY) {
				mob.damage(Random.Int(lvl, lvl * lvl + 1), this);
				if (mob.isAlive()) {
					Buff.affect(mob, Frost.class, Frost.DURATION * Random.Float(1f * lvl, 1.5f * lvl));
				}
				CellEmitter.get(mob.pos).start(SnowParticle.FACTORY, 0.2f, 6);
			}
		}
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Recharge();
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isEquipped(Dungeon.hero())) {
			desc += "\n\n";
			if (charge < chargeCap)
				desc += Messages.get(this, "desc_restrained");
			else
				desc += Messages.get(this, "desc_ready");
		}
		return desc;
	}

	@Override
	public void charge(Hero target, float amount) {
		if (cursed || target.buff(MagicImmune.class) != null || charge >= chargeCap) return;
		partialCharge += 2 * amount;
		while (partialCharge >= 1f && charge < chargeCap) {
			charge++;
			partialCharge--;
		}
		if (charge >= chargeCap) partialCharge = 0;
		updateQuickslot();
	}

	public class Recharge extends ArtifactBuff {
		@Override
		public boolean act() {
			if (charge < chargeCap && !cursed) {
				partialCharge += (1 + (level() * level())) * RingOfEnergy.artifactChargeMultiplier(target);
				if (partialCharge >= 10) {
					charge++;
					partialCharge -= 10;
					if (charge >= chargeCap) {
						charge = chargeCap;
						partialCharge = 0;
					}
				}
			} else if (charge >= chargeCap) {
				partialCharge = 0;
			}

			updateQuickslot();
			spend(TICK);
			return true;
		}
	}

	private static final String CONSUMED = "consumedpts";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CONSUMED, consumedpts);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		consumedpts = bundle.getInt(CONSUMED);
	}

	private final WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(RingOfFrost.class, "prompt");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item instanceof Scroll && item.isIdentified();
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				Hero hero = Dungeon.hero();
				consumedpts += 10;

				hero.sprite.operate(hero.pos);
				hero.busy();
				hero.spend(2f);
				SpatialSound.play(Assets.Sounds.BURNING, hero);
				hero.sprite.emitter().burst(ElmoParticle.FACTORY, 12);

				item.detach(hero.belongings.backpack);
				GLog.h(Messages.get(RingOfFrost.class, "consumed", consumedpts));

				int levelChk = ((level() * level() / 2) + 1) * 10;

				if (consumedpts > levelChk && level() < levelCap) {
					upgrade();
					GLog.p(Messages.get(RingOfFrost.class, "looks_better"));
				}
			}
		}
	};
}
