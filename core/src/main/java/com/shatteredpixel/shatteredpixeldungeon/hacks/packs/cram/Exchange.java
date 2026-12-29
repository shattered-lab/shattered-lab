/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.KitsuneHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.OniHooks;
import com.watabou.utils.Random;

/**
 * An attack of an Oni or a Kitsune, or on one of them, while it is being resolved. In the original each of
 * these asks a flashcard, and what the two can do depends on the answer. It can also be played without
 * cards, and that is what this is: the answer is right three times out of four.
 */
public final class Exchange {

	private static final class Round {
		final Hero hero;
		final Char attacker;
		final Char defender;
		final boolean right;

		Round(Hero hero, Char attacker, Char defender) {
			this.hero = hero;
			this.attacker = attacker;
			this.defender = defender;
			right = luck();
		}
	}

	private static Round now;

	private Exchange() {
	}

	/** Instead of a card. */
	public static boolean luck() {
		return Random.Int(4) != 0;
	}

	private static boolean plays(Char ch) {
		return OniHooks.is(ch) || KitsuneHooks.is(ch);
	}

	/** Whose exchange this is, null if neither of them is one of the two. */
	private static Hero whose(Char attacker, Char defender) {
		if (attacker == null || defender == null || attacker == defender) return null;
		if (plays(attacker) && defender.alignment != Char.Alignment.ALLY) return (Hero) attacker;
		if (plays(defender) && attacker.alignment == Char.Alignment.ENEMY) return (Hero) defender;
		return null;
	}

	/** Whether this still has to become an exchange. */
	public static boolean starts(Char attacker, Char defender) {
		return whose(attacker, defender) != null
				&& (now == null || now.attacker != attacker || now.defender != defender);
	}

	public static void exchange(Char attacker, Char defender, Runnable resolve) {
		final Hero hero = whose(attacker, defender);
		if (hero == null) {
			resolve.run();
			return;
		}
		Party.about(hero, () -> {
			final Round outer = now;
			now = new Round(hero, attacker, defender);
			try {
				OniHooks.answered(hero, now.right);
				KitsuneHooks.answered(hero, now.right);
				final boolean lit = KitsuneHooks.lit(defender);
				resolve.run();
				KitsuneHooks.resolved(attacker, defender, lit);
			} finally {
				now = outer;
			}
		});
	}

	/** Char.attack */
	public static boolean attack(Char attacker, Char defender, float multi, float bonus, float accuracy) {
		final boolean[] hit = new boolean[1];
		exchange(attacker, defender, () -> hit[0] = attacker.attack(defender, multi, bonus, accuracy));
		return hit[0];
	}

	/** The zap of a monster: true if it has been done here, with {@code zap}. */
	public static boolean ranged(Char attacker, Char defender, Runnable zap) {
		if (!starts(attacker, defender)) return false;
		exchange(attacker, defender, zap);
		return true;
	}

	/** Whether the exchange being resolved went right, or {@code otherwise} outside of one. */
	public static boolean right(boolean otherwise) {
		return now != null ? now.right : otherwise;
	}

	/** Who is attacking {@code defender} right now, or null. */
	public static Char attackerOf(Char defender) {
		return now != null && now.defender == defender ? now.attacker : null;
	}
}
