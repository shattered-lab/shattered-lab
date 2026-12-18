/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * LifeCutter: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 4, accurate; a struck enemy splits in two, each half with half the health.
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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

import java.util.ArrayList;

public class LifeCutter extends PackWeapon {

	{
		image = WeaponsBSheet.LIFE_CUTTER;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1f;

		tier = 4;
		ACC = 1.2f;
	}

	@Override
	public int STRReq(int lvl) {
		return super.STRReq(lvl) + 1;
	}

	@Override
	public int min(int lvl) {
		return 6 + lvl*2;
	}

	@Override
	public int max(int lvl) {
		return 24 + lvl*7;
	}

	private static boolean splittable(Char ch) {
		return ch instanceof Mob && !(ch instanceof NPC)
				&& ch.alignment == Char.Alignment.ENEMY
				&& !ch.properties().contains(Char.Property.BOSS)
				&& !ch.properties().contains(Char.Property.MINIBOSS)
				&& !ch.properties().contains(Char.Property.IMMOVABLE);
	}

	//the split happens once the blow's damage has been dealt
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (splittable(defender)) {
			final Char def = defender;
			final Char atk = attacker;
			Actor.add(new Actor() {
				{
					actPriority = VFX_PRIO;
				}

				@Override
				protected boolean act() {
					Actor.remove(this);
					trySplit(def, atk);
					return true;
				}
			});
		}
		return super.proc(attacker, defender, damage);
	}

	private static void trySplit(Char defender, Char source) {
		if (!defender.isAlive() || !splittable(defender) || defender.HP < 2) return;
		int cell = freeCellNear(defender);
		if (cell == -1) return;
		try {
			Mob copy = Reflection.newInstance(((Mob) defender).getClass());
			if (copy == null) return;
			int halfHP = defender.HP / 2;
			int halfHT = Math.max(1, defender.HT / 2);
			defender.HP = halfHP;
			defender.HT = halfHT;
			copy.HP = halfHP;
			copy.HT = halfHT;
			GameScene.add(copy);
			ScrollOfTeleportation.appear(copy, cell);
			copy.aggro(source);
		} catch (Exception ignored) {
			//a monster that cannot be copied just does not split
		}
	}

	private static int freeCellNear(Char ch) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = ch.pos + n;
			if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null
					&& (!ch.properties().contains(Char.Property.LARGE) || Dungeon.level.openSpace[cell])) {
				candidates.add(cell);
			}
		}
		return candidates.isEmpty() ? -1 : Random.element(candidates);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 2;
	}

	//bisect: a 1.3x blow that cannot miss, and 1x blows on everyone around the target; a kill refunds a charge
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		strike(hero, target, (h, enemy) -> {
			ArrayList<Char> linked = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar(enemy.pos + n);
				if (ch != null && ch != h && ch.isAlive() && ch.alignment != Char.Alignment.NEUTRAL
						&& ch.alignment != h.alignment && !h.isCharmedBy(ch)) linked.add(ch);
			}
			boolean killed = false;
			if (h.attack(enemy, 1.3f, 0f, Char.INFINITE_ACCURACY)) {
				Wound.hit(enemy);
				if (!enemy.isAlive()) {
					killed = true;
					onAbilityKill(h, enemy);
				}
			}
			for (Char ch : linked) {
				if (ch.isAlive() && h.attack(ch, 1f, 0f, Char.INFINITE_ACCURACY) && !ch.isAlive()) {
					killed = true;
					onAbilityKill(h, ch);
				}
			}
			if (killed) Buff.affect(h, Charger.class).gainCharge(1);
		});
	}
}
