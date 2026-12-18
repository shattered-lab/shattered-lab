/*
 * Shattered Lab, content pack "Summoning: items".
 * WandOfStars: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Wand: zapping a cell leaves a star there; zapping a star (or the UNLEASH action) bursts every star in sight and hurts what stands around them. The fork kept stars in a level list; here they are plain items on the floor. Its level modes and the winter-flame proc are replaced by the game's own levels and a chill.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class WandOfStars extends DamageWand {

	public static final String AC_UNLEASH = "UNLEASH";

	{
		image = SummonSheet.WAND_STARS;
		collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
	}

	//set while a zap only sets off stars: such a zap costs no charge
	private boolean detonation = false;

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_UNLEASH);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_UNLEASH)) {
			if (hero.buff(MagicImmune.class) != null) {
				GLog.w(Messages.get(this, "no_magic"));
				return;
			}
			curUser = hero;
			if (unleash()) {
				hero.spendAndNext(1f);
			} else {
				GLog.w(Messages.get(this, "no_stars"));
			}
		}
	}

	private static ArrayList<Heap> starHeaps() {
		ArrayList<Heap> out = new ArrayList<>();
		if (Dungeon.level == null) return out;
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			for (Item item : heap.items) {
				if (item instanceof Star) {
					out.add(heap);
					break;
				}
			}
		}
		return out;
	}

	//bursts every star the hero sees; false if there were none
	private boolean unleash() {
		ArrayList<Heap> heaps = new ArrayList<>();
		for (Heap heap : starHeaps()) {
			if (Dungeon.level.heroFOV[heap.pos]) heaps.add(heap);
		}
		if (heaps.isEmpty()) return false;

		//every star hits with the same strength, fixed before any of them goes
		int lo = min(), hi = max();
		for (Heap heap : heaps) {
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
			for (int i : PathFinder.NEIGHBOURS9) {
				int c = heap.pos + i;
				if (c < 0 || c >= Dungeon.level.length()) continue;
				CellEmitter.get(c).burst(SnowParticle.FACTORY, 8 + 4 * level());
				Char ch = Actor.findChar(c);
				if (ch != null && ch != curUser) {
					wandProc(ch, 1);
					ch.damage(Random.NormalIntRange(lo, hi), this);
				}
			}
			for (Item item : heap.items.toArray(new Item[0])) {
				if (item instanceof Star) heap.remove(item);
			}
		}
		return true;
	}

	@Override
	public boolean tryToZap(Hero owner, int target) {
		//a star can be set off even by an empty wand
		if (curCharges == 0 && owner.buff(MagicImmune.class) == null) {
			Heap heap = Dungeon.level.heaps.get(target);
			if (heap != null) {
				for (Item item : heap.items) {
					if (item instanceof Star) return true;
				}
			}
			GLog.w(Messages.get(this, "star_fizzles"));
			return false;
		}
		return super.tryToZap(owner, target);
	}

	@Override
	protected int chargesPerCast() {
		if (detonation) {
			return 0;
		}
		return super.chargesPerCast();
	}

	@Override
	public void wandUsed() {
		super.wandUsed();
		detonation = false;
	}

	private static int starCount() {
		int n = 0;
		for (Heap heap : starHeaps()) {
			for (Item item : heap.items) if (item instanceof Star) n++;
		}
		return n;
	}

	//each star hits a little softer the more of them lie around
	@Override
	public int min(int lvl) {
		return Math.round((2 + lvl) * falloff());
	}

	@Override
	public int max(int lvl) {
		return Math.round((9 + 2 * lvl) * falloff());
	}

	private static float falloff() {
		int num = starCount();
		return (float) Math.pow(0.93f, Math.max(0, num - 2));
	}

	@Override
	public void onZap(Ballistica bolt) {
		int cell = bolt.collisionPos;
		Heap heap = Dungeon.level.heaps.get(cell);
		if (heap != null) {
			for (Item item : heap.items) {
				if (item instanceof Star) {
					detonation = true;
					unleash();
					return;
				}
			}
		}

		if (canPlaceStar(cell)) {
			Dungeon.level.drop(new Star(), cell);
			Dungeon.level.pressCell(cell);
		} else {
			GLog.w(Messages.get(this, "bad_location"));
		}
	}

	public static boolean canPlaceStar(int pos) {
		if (Dungeon.level.solid[pos] || Dungeon.level.pit[pos]) return false;
		for (int i : PathFinder.NEIGHBOURS9) {
			int c = pos + i;
			if (c < 0 || c >= Dungeon.level.length()) continue;
			Heap heap = Dungeon.level.heaps.get(c);
			if (heap != null) {
				for (Item item : heap.items) {
					if (item instanceof Star) return false;
				}
			}
		}
		return true;
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.FROST, curUser.sprite,
				bolt.collisionPos, callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		if (Random.Int(buffedLvl() + 3) >= 2) {
			Buff.affect(defender, Chill.class, 3f + buffedLvl());
			defender.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 4);
		}
	}

	@Override
	public String statsDesc() {
		if (levelKnown)
			return Messages.get(this, "stats_desc", min(), max());
		else
			return Messages.get(this, "stats_desc", min(0), max(0));
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(0x6DE8E4);
		particle.am = 0.6f;
		particle.setLifespan(1.2f);
		float angle = Random.Float(PointF.PI2);
		particle.speed.polar(angle, 5f);
		particle.acc.set(0f, 2f);
		particle.setSize(0f, 3.2f);
		particle.sizeJitter = 1f;
		particle.radiateXY(Random.Float(1f));
		float dst = Random.Float(1f);
		particle.x -= dst;
		particle.y += dst;
	}

	//a star lying on the floor, set off by the wand
	public static class Star extends Item {

		{
			image = SummonSheet.STAR;
		}

		@Override
		public boolean doPickUp(Hero hero, int pos) {
			GLog.i(Messages.get(this, "not_pickable"));
			return false;
		}

		@Override
		public boolean isUpgradable() {
			return false;
		}
	}
}
