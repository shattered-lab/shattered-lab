/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * TheDrip: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 3; floods the ground it stands on, and its ability makes a pool that paralyses.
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
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;

import java.util.ArrayList;

public class TheDrip extends PackWeapon {

	{
		image = WeaponsBSheet.THE_DRIP;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;

		tier = 3;
	}

	@Override
	public int min(int lvl) {
		return 5 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 20 + lvl*4;
	}

	@Override
	public void activate(Char ch) {
		super.activate(ch);
		Buff.affect(ch, HolderTracker.class);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Buff.affect(attacker, HolderTracker.class);
		return super.proc(attacker, defender, damage);
	}

	public static boolean createWater(int cell) {
		if (!Dungeon.level.insideMap(cell)) return false;
		if (Dungeon.level.solid[cell] || Dungeon.level.pit[cell] || Dungeon.level.water[cell]) return false;
		if (Dungeon.level.map[cell] == Terrain.CHASM) return false;
		if (Dungeon.level.exit() == cell || Dungeon.level.entrance() == cell) return false;
		Level.set(cell, Terrain.WATER);
		GameScene.updateMap(cell);
		Dungeon.observe();
		return true;
	}

	//3 charges, one less for each consecutive cast
	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		ConsecutiveCastTracker tracker = hero.buff(ConsecutiveCastTracker.class);
		return tracker == null ? 3 : Math.max(1, 3 - tracker.stack);
	}

	//a pool within 5 tiles: the 3x3 around the target turns to water and everyone standing there is paralysed
	//for 3 turns; each tile that was water already lets the pool spread one more tile
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;
		if (Dungeon.level.distance(hero.pos, target) > 5) {
			GLog.w(Messages.get(this, "ability_target_range"));
			return;
		}
		beforeAbilityUsed(hero, null);
		ConsecutiveCastTracker tracker = Buff.affect(hero, ConsecutiveCastTracker.class);
		tracker.stack++;

		int existing = 0;
		for (int off : PathFinder.NEIGHBOURS9) {
			int c = target + off;
			if (Dungeon.level.insideMap(c) && Dungeon.level.water[c]) existing++;
		}
		ArrayList<Integer> waterCells = new ArrayList<>();
		for (int off : PathFinder.NEIGHBOURS9) {
			int c = target + off;
			if (!Dungeon.level.insideMap(c)) continue;
			if (createWater(c)) waterCells.add(c);
			Char ch = Actor.findChar(c);
			if (ch != null && ch.isAlive() && ch != hero) Buff.prolong(ch, Paralysis.class, 3f);
		}
		for (int i = 0; i < existing && !waterCells.isEmpty(); i++) {
			int src = Random.element(waterCells);
			ArrayList<Integer> dirs = new ArrayList<>();
			for (int d : PathFinder.NEIGHBOURS8) dirs.add(d);
			Random.shuffle(dirs);
			for (int d : dirs) {
				if (createWater(src + d)) {
					waterCells.add(src + d);
					break;
				}
			}
		}
		Splash.at(DungeonTilemap.tileCenterToWorld(target), -PointF.PI / 2, PointF.PI / 2, 0x5bc1e3, 100, 0.01f);
		Sample.INSTANCE.play(Assets.Sounds.GAS, 1f, 0.75f);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(hero.attackDelay());
		afterAbilityUsed(hero);
	}

	public static class ConsecutiveCastTracker extends Buff {

		public int stack = 0;

		@Override
		public boolean act() {
			stack = 0;
			detach();
			return true;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("stack", stack);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			stack = bundle.getInt("stack");
		}
	}

	//standing still for two turns floods the spot; works for its wielder only
	public static class HolderTracker extends Buff {

		private int lastCell = -1;
		private int turns = 0;

		@Override
		public boolean act() {
			boolean holds = target instanceof Hero && ((Hero) target).belongings.weapon() instanceof TheDrip;
			if (!target.isAlive() || !holds) {
				detach();
				return true;
			}
			int cell = target.pos;
			if (cell == lastCell) {
				turns++;
				if (turns >= 2 && createWater(cell)) turns = 0;
			} else {
				lastCell = cell;
				turns = 0;
			}
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("last", lastCell);
			bundle.put("turns", turns);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			lastCell = bundle.getInt("last");
			turns = bundle.getInt("turns");
		}
	}
}
