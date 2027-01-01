/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * RingOfDisintegration: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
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
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.utils.PathFinder;

public class RingOfDisintegration extends Artifact {

	{
		image = ArcanaSheet.RING_DISINTEGRATION;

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

			}

		} else if (action.equals(AC_ADD)) {
			GameScene.selectItem(itemSelector);
		}
	}

	private int distance() {
		return level() + 2;
	}

	public void blast(int cell) {
		int[] neighbours;
		if (level() < 5) {
			neighbours = PathFinder.NEIGHBOURS4;
		} else if (level() < 10) {
			neighbours = PathFinder.NEIGHBOURS8;
		} else {
			//the top tier fires at the whole 5x5 ring
			int w = Dungeon.level.width();
			neighbours = new int[]{
					-2*w-2, -2*w-1, -2*w, -2*w+1, -2*w+2,
					  -w-2,   -w-1,   -w,   -w+1,   -w+2,
					    -2,     -1,           1,       2,
					   w-2,    w-1,    w,    w+1,    w+2,
					 2*w-2,  2*w-1,  2*w,  2*w+1,  2*w+2 };
		}

		for (int n : neighbours) {
			int c = cell + n;
			if (c < 0 || c >= Dungeon.level.length()) continue;
			discharge(c);
		}
	}

	private void discharge(int cell) {
		Hero hero = Dungeon.hero();
		Ballistica bolt = new Ballistica(hero.pos, cell, Ballistica.MAGIC_BOLT);
		int hitcell = bolt.collisionPos;

		hero.sprite.parent.add(new Beam.DeathRay(
				hero.sprite.center(),
				DungeonTilemap.raisedTileCenterToWorld(hitcell)));

		zap(bolt);
	}

	private void zap(Ballistica bolt) {
		boolean terrainAffected = false;

		int maxDistance = distance();
		int dist = Math.min(bolt.dist, maxDistance);

		ArrayList<Char> chars = new ArrayList<>();

		for (int i = 1; i <= dist; i++) {
			if (i >= bolt.path.size()) break;

			int c = bolt.path.get(i);

			Char ch;
			if ((ch = Actor.findChar(c)) != null) {
				chars.add(ch);
			}

			int terr = Dungeon.level.map[c];
			if (terr == Terrain.DOOR || terr == Terrain.BARRICADE) {
				Dungeon.level.set(c, Terrain.EMBERS);
				GameScene.updateMap(c);
				terrainAffected = true;
			} else if (terr == Terrain.HIGH_GRASS) {
				Dungeon.level.set(c, Terrain.GRASS);
				GameScene.updateMap(c);
				terrainAffected = true;
			}

			CellEmitter.center(c).burst(PurpleParticle.BURST, Random.IntRange(1, 2));
		}

		if (terrainAffected) {
			Dungeon.observe();
		}

		int lvl = level() + chars.size();
		int dmgMin = lvl * lvl;
		int dmgMax = 10 + lvl * lvl * 3;
		for (Char ch : chars) {
			if (Party.isHero(ch) || !ch.isAlive()) continue;
			ch.damage(Random.NormalIntRange(dmgMin, dmgMax), this);
			ch.sprite.centerEmitter().burst(PurpleParticle.BURST, Random.IntRange(1, 2));
			ch.sprite.flash();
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
			return Messages.get(RingOfDisintegration.class, "prompt");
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
				GLog.h(Messages.get(RingOfDisintegration.class, "consumed", consumedpts));

				int levelChk = ((level() * level() / 2) + 1) * 10;

				if (consumedpts > levelChk && level() < levelCap) {
					upgrade();
					GLog.p(Messages.get(RingOfDisintegration.class, "looks_better"));
				}
			}
		}
	};
}
