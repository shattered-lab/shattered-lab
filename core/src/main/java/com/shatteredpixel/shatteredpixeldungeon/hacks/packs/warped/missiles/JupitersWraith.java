/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * JupitersWraith: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Sprouted Pixel Dungeon (dachhack).
 * Tier 4 relic, unique and unbreakable; returns like a boomerang and charges up for a shock-wave around the hero.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class JupitersWraith extends MissileWeapon {

	{
		image = MissileSheet.JUPITERS_WRAITH;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.8f;

		tier = 4;
		sticky = false;
		baseUses = Integer.MAX_VALUE; //never wears out
		bones = false;
		unique = true;
		stackable = false;
	}

	public int charge = 0;
	public int chargeCap = 1000;

	public static final String AC_EXPLODE = "EXPLODE";

	@Override
	public int defaultQuantity() {
		return 1;
	}

	@Override
	public int min(int lvl) { return 4 + lvl * 2; }

	@Override
	public int max(int lvl) { return 8 + lvl * 4; }

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (charge >= chargeCap) {
			actions.add(AC_EXPLODE);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_EXPLODE)) return Messages.get(this, "ac_explode");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_EXPLODE)) {
			GLog.w(Messages.get(this, "activate"));
			explode(hero);
		}
	}

	private void explode(Hero hero) {
		charge = 0;
		int distance = Math.max(2, Math.round(buffedLvl() / 3f) + 1);
		int length = Dungeon.level.length();
		int width = Dungeon.level.width();
		for (int i = width; i < length - width; i++) {
			int dist = Dungeon.level.distance(hero.pos, i);
			if (dist < distance) {
				if (Dungeon.level.heroFOV[i] && Dungeon.level.passable[i]) {
					CellEmitter.center(i).start(Speck.factory(Speck.ROCK), 0.07f, 10);
				}
				Char ch = Actor.findChar(i);
				if (ch != null && ch != hero) {
					int dmg = Random.NormalIntRange(min() * 2, max() * 4);
					if (dmg > 0) {
						ch.damage(dmg, this);
						if (Random.Int(3) == 0 && ch.isAlive()) {
							Buff.prolong(ch, Paralysis.class, 1);
						}
					}
				}
			}
		}
		PixelScene.shake(3, 0.7f);
		updateQuickslot();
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

	//it comes back to whoever threw it, like a heavy boomerang
	boolean circlingBack = false;

	@Override
	protected float adjacentAccFactor(Char owner, Char target) {
		if (circlingBack) return 1.5f;
		return super.adjacentAccFactor(owner, target);
	}

	@Override
	public float pickupDelay() {
		return circlingBack ? 0f : super.pickupDelay();
	}

	@Override
	protected void rangedHit(Char enemy, int cell) {
		//infinite uses: no durability is spent
		Buff.append(Dungeon.hero(), CircleBack.class).setup(this, cell, Dungeon.hero().pos, Dungeon.depth, Dungeon.branch);
	}

	@Override
	protected void rangedMiss(int cell) {
		parent = null;
		Buff.append(Dungeon.hero(), CircleBack.class).setup(this, cell, Dungeon.hero().pos, Dungeon.depth, Dungeon.branch);
	}

	//the charge ticks while the wraith is in the pack
	@Override
	public boolean collect(Bag container) {
		if (super.collect(container)) {
			Hero owner = container.owner instanceof Hero ? (Hero) container.owner : null;
			if (owner != null && owner.belongings != null && container == owner.belongings.backpack) {
				Buff.affect(owner, ExplodeCharge.class);
			}
			return true;
		}
		return false;
	}

	//a plain buff on the hero that looks the wraith up in the backpack each turn, so it survives saves
	public static class ExplodeCharge extends Buff {

		@Override
		public boolean act() {
			JupitersWraith wraith = (target instanceof Hero)
					? ((Hero) target).belongings.getItem(JupitersWraith.class)
					: null;
			if (wraith == null) {
				detach();
				return true;
			}
			if (wraith.charge < wraith.chargeCap) {
				wraith.charge += Math.max(1, wraith.buffedLvl());
				if (wraith.charge >= wraith.chargeCap) {
					wraith.charge = wraith.chargeCap;
					GLog.w(Messages.get(JupitersWraith.class, "charged"));
				}
				Item.updateQuickslot();
			}
			spend(TICK);
			return true;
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

	//adapted from HeavyBoomerang.CircleBack; it returns after 3 turns instead of 5
	public static class CircleBack extends Buff {

		{
			revivePersists = true;
		}

		private JupitersWraith wraith;
		private int thrownPos;
		private int returnPos;
		private int returnDepth;
		private int returnBranch;

		private int left;

		public void setup(JupitersWraith wraith, int thrownPos, int returnPos, int returnDepth, int returnBranch) {
			this.wraith = wraith;
			this.thrownPos = thrownPos;
			this.returnPos = returnPos;
			this.returnDepth = returnDepth;
			this.returnBranch = returnBranch;
			left = 3;
		}

		@Override
		public boolean act() {
			if (returnDepth == Dungeon.depth && returnBranch == Dungeon.branch) {
				left--;
				if (left <= 0) {
					final Char returnTarget = Actor.findChar(returnPos);
					final Char target = this.target;
					MissileSprite visual = ((MissileSprite) Party.of(this).sprite.parent.recycle(MissileSprite.class));
					visual.reset(thrownPos, returnPos, wraith, new Callback() {
						@Override
						public void call() {
							detach();
							wraith.circlingBack = true;
							if (returnTarget == target) {
								if (!wraith.spawnedForEffect) {
									if (!(target instanceof Hero) || !wraith.doPickUp((Hero) target)) {
										Dungeon.level.drop(wraith, returnPos).sprite.drop();
									}
								}
							} else if (returnTarget != null) {
								((Hero) target).shoot(returnTarget, wraith);
								if (!wraith.spawnedForEffect) {
									Dungeon.level.drop(wraith, returnPos).sprite.drop();
								}
							} else if (!wraith.spawnedForEffect) {
								Dungeon.level.drop(wraith, returnPos).sprite.drop();
							}
							wraith.circlingBack = false;
							CircleBack.this.next();
						}
					});
					visual.alpha(0f);
					float duration = Dungeon.level.trueDistance(thrownPos, returnPos) / 20f;
					target.sprite.parent.add(new AlphaTweener(visual, 1f, duration));
					return false;
				}
			}
			spend(TICK);
			return true;
		}

		private static final String WRAITH = "wraith";
		private static final String THROWN_POS = "thrown_pos";
		private static final String RETURN_POS = "return_pos";
		private static final String RETURN_DEPTH = "return_depth";
		private static final String RETURN_BRANCH = "return_branch";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(WRAITH, wraith);
			bundle.put(THROWN_POS, thrownPos);
			bundle.put(RETURN_POS, returnPos);
			bundle.put(RETURN_DEPTH, returnDepth);
			bundle.put(RETURN_BRANCH, returnBranch);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			wraith = (JupitersWraith) bundle.get(WRAITH);
			thrownPos = bundle.getInt(THROWN_POS);
			returnPos = bundle.getInt(RETURN_POS);
			returnDepth = bundle.getInt(RETURN_DEPTH);
			returnBranch = bundle.contains(RETURN_BRANCH) ? bundle.getInt(RETURN_BRANCH) : 0;
		}
	}
}
