/*
 * Shattered Lab, content pack "Re-ARranged: Archer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The juggler's juggling: his thrown weapons (the JUGGLE action of every missile weapon, for a juggler
 * strong enough to wield it) are kept in the air instead of being thrown, up to 3 at a time. The action
 * button then throws them all at one target. Juggling makes him less accurate.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Queue;

public class Juggling extends Buff implements ActionIndicator.Action {

	{
		type = buffType.NEUTRAL;
	}

	Queue<MissileWeapon> weapons = new LinkedList<>();

	@Override
	public int icon() {
		return BuffIndicator.THROWN_WEP;
	}

	private int maxWeapons(Hero hero) {
		return 3 + hero.pointsInTalent(Talent.SKILLFUL_JUGGLING);
	}

	public int count() {
		return weapons.size();
	}

	public void juggle(Hero hero, MissileWeapon wep, boolean useTurn) {
		weapons.offer(wep);
		if (weapons.size() > (maxWeapons(hero))) {
			MissileWeapon polled = weapons.poll();
			if (polled != null) {
				if (polled instanceof BowWeapon.Arrow) {
					ArrowItem.give(hero, 1);
				} else {
					polled.doPickUp(hero, hero.pos);
				}
				GLog.i(Messages.get(hero, "you_now_have", polled.name()));
			}
			hero.spend(-1);
		}
		hero.sprite.zap(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.MISS);
		if (useTurn) {
			hero.spendAndNext(Math.max(0, 1f - hero.pointsInTalent(Talent.SWIFT_JUGGLING) / 3f));
		}

		ActionIndicator.setAction(this);
	}

	@Override
	public void detach() {
		for (MissileWeapon weapon : weapons) {
			if (weapon != null) Dungeon.level.drop(weapon, target.pos);
		}
		weapons.clear();
		ActionIndicator.clearAction(this);

		super.detach();
	}

	@Override
	public boolean act() {

		if (weapons.isEmpty()) {
			detach();
		}

		spend(TICK);

		return true;
	}

	@Override
	public String desc() {
		StringBuilder sb = new StringBuilder();
		Iterator<MissileWeapon> iterator = weapons.iterator();
		while (iterator.hasNext()) {
			MissileWeapon weapon = iterator.next();

			sb.append(weapon.name());
			if (iterator.hasNext()) {
				sb.append(", ");
			}
		}
		return Messages.get(this, "desc", sb.toString());
	}

	@Override
	public String actionName() {
		return Messages.get(this, "action_name");
	}

	@Override
	public int actionIcon() {
		return ArcherClass.ICONS + ArcherSheet.ICON_JUGGLING;
	}

	@Override
	public int indicatorColor() {
		return 0xB3B3B3;
	}

	@Override
	public void doAction() {
		GameScene.selectCell(listener);
	}

	private static final String WEAPONS = "weapons";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);

		bundle.put(WEAPONS, weapons);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);

		for (Bundlable item : bundle.getCollection(WEAPONS)) {
			if (item != null) {
				weapons.add((MissileWeapon) item);
			}
		}
		ActionIndicator.setAction(this);
	}

	private final CellSelector.Listener listener = new CellSelector.Listener() {

		@Override
		public void onSelect(Integer cell) {
			if (cell != null) {
				Ballistica aim = new Ballistica(Dungeon.hero().pos, cell, Ballistica.PROJECTILE);
				final int destination = aim.collisionPos;
				while (!weapons.isEmpty()) {
					MissileWeapon weapon = weapons.poll();
					if (weapon != null) {
						if (weapon.STRReq() <= Dungeon.hero().STR()) {
							//every weapon but the last takes no time of its own; the last takes a turn
							ArcherMissile.launch(weapon, Dungeon.hero(), destination, false, weapons.isEmpty() ? 1 : 0, new Callback() {
								@Override
								public void call() {
									if (Dungeon.hero().hasTalent(Talent.FANCY_PERFORMANCE)) {
										Char ch = Actor.findChar(destination);
										if (ch != null && ch.alignment == Char.Alignment.ENEMY) {
											Dungeon.level.drop(new Gold(5 * Dungeon.hero().pointsInTalent(Talent.FANCY_PERFORMANCE)), destination).sprite.drop();
										}
									}
								}
							});
						} else {
							Dungeon.level.drop(weapon, Dungeon.hero().pos);
							if (weapons.isEmpty()) { //a heavy last weapon takes the turn the earlier throws did not
								Dungeon.hero().spendAndNext(1);
							}
						}
					}
				}

				detach();
			}
		}

		@Override
		public String prompt() {
			return Messages.get(SpiritBow.class, "prompt");
		}
	};

	//the bow an arrow of a juggled shot comes from: the wielded one, or one of the dungeon's depth
	public static BowWeapon getBow() {
		BowWeapon bow;
		if (!(Dungeon.hero().belongings.weapon instanceof BowWeapon)) {
			switch (Dungeon.scalingDepth() / 5 + 1) {
				case 1: default:
					bow = new WornShortBow();
					break;
				case 2:
					bow = new ShortBow();
					break;
				case 3:
					bow = new Bow();
					break;
				case 4:
					bow = new LongBow();
					break;
				case 5:
				case 6:
					bow = new GreatBow();
					break;
			}
		} else {
			bow = (BowWeapon) Dungeon.hero().belongings.weapon;
		}
		return bow;
	}

	//Mob.die: habitual hand adds arrows to the juggle after a kill
	public static void kill() {
		if (Dungeon.hero().subClass == HeroSubClass.JUGGLER && ArrowItem.count(Dungeon.hero()) > 1 && Dungeon.hero().hasTalent(Talent.HABITUAL_HAND)) {
			for (int i = 0; i < Dungeon.hero().pointsInTalent(Talent.HABITUAL_HAND); i++) {
				if (ArrowItem.count(Dungeon.hero()) <= 0) break;
				BowWeapon.Arrow arrow = getBow().knockArrow();
				arrow.useArrow = false;
				Buff.affect(Dungeon.hero(), Juggling.class).juggle(Dungeon.hero(), arrow, false);
				ArrowItem.spend(Dungeon.hero(), 1);
			}
			Item.updateQuickslot();
		}
	}

	public static float accuracyFactor(Hero hero) {
		if (hero.buff(Juggling.class) != null) {
			return 0.5f + 0.2f * hero.pointsInTalent(Talent.FOCUS_MAINTAIN);
		} else {
			return 1;
		}
	}

	//the hero took a step
	public static void move() {
		if (Dungeon.hero().subClass == HeroSubClass.JUGGLER
				&& ArrowItem.count(Dungeon.hero()) > 1
				&& Dungeon.hero().hasTalent(Talent.TOUR_PERFORMANCE)
				&& Random.Float() < 0.01f * Dungeon.hero().pointsInTalent(Talent.TOUR_PERFORMANCE)) {

			BowWeapon.Arrow arrow = getBow().knockArrow();
			arrow.useArrow = false;
			Buff.affect(Dungeon.hero(), Juggling.class).juggle(Dungeon.hero(), arrow, false);
			ArrowItem.spend(Dungeon.hero(), 1);
			Item.updateQuickslot();
		}
	}
}
