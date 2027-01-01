/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.KitsuneHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.Tail;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.CursedBall;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.OniHooks;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/** What the game's own files call, one line each. Without an Oni or a Kitsune in the party all of it does nothing. */
public final class CramHooks {

	private CramHooks() {
	}

	private static boolean on() {
		for (int i = 0; i < Party.heroes.size(); i++) {
			HeroClass cls = Party.heroes.get(i).heroClass;
			if (cls == HeroClass.ONI || cls == HeroClass.KITSUNE) return true;
		}
		return false;
	}

	// --- turns

	public static boolean stopped(Actor actor) {
		return on() && OniHooks.stopped(actor);
	}

	public static boolean tookTurn(Actor actor) {
		return on() && OniHooks.tookTurn(actor);
	}

	public static void skippedTurn(Actor actor) {
		OniHooks.skippedTurn(actor);
	}

	public static void moved(Level level, Char ch) {
		if (on() && Party.inRun() && level == com.shatteredpixel.shatteredpixeldungeon.Dungeon.level) OniHooks.moved(ch);
	}

	public static void arrived() {
		if (on()) Party.forEach(OniHooks::arrived);
	}

	public static void packed(Hero hero) {
		OniHooks.packed(hero);
		KitsuneHooks.packed(hero);
	}

	public static void choseSubclass(Hero hero) {
		OniHooks.choseSubclass(hero);
		KitsuneHooks.countTails(hero);
	}

	// --- fighting

	private static boolean watching;

	/** Char.hit: what comes of a hit or a miss is seen to here. */
	public static boolean watches(Char attacker, Char defender) {
		return !watching && on();
	}

	public static boolean hit(Char attacker, Char defender, float accuracy, boolean magic) {
		final boolean hit;
		watching = true;
		try {
			hit = Char.hit(attacker, defender, accuracy, magic);
		} finally {
			watching = false;
		}
		if (hit) {
			OniHooks.landed(attacker);
			KitsuneHooks.landed(attacker, defender);
		} else {
			KitsuneHooks.missed(attacker, defender);
		}
		return hit;
	}

	/** Whether nothing can hit {@code defender} this time. */
	public static boolean avoids(Char defender, boolean magic) {
		return on() && (KitsuneHooks.blocks(defender, magic) || KitsuneHooks.goesThrough(defender));
	}

	public static float accuracy(Char attacker) {
		return on() ? OniHooks.accuracy(attacker) * KitsuneHooks.accuracy(attacker) : 1f;
	}

	public static float evasion(Char defender) {
		return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items.Expose.defense(defender) * (on() ? OniHooks.evasion(defender) * KitsuneHooks.evasion(defender) : 1f);
	}

	public static float strength(Char attacker, Char defender) {
		return on() ? OniHooks.strength(attacker, defender) * KitsuneHooks.strength(attacker, defender) : 1f;
	}

	/** Damage of a hit once armor took its share. */
	public static int streak(Char attacker, int damage) {
		return on() ? OniHooks.streak(attacker, damage) : damage;
	}

	/** Multiplier for the armor of {@code defender}. */
	public static float armor(Char defender) {
		if (defender.buff(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword.ZeroDefense.class) != null) return 0f;
		return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items.Expose.defense(defender) * (on() ? OniHooks.armor(defender) : 1f);
	}

	public static float damageTaken(Char victim, Object source) {
		return on() ? OniHooks.damageTaken(victim, source) * KitsuneHooks.damageTaken(victim) : 1f;
	}

	public static float speed(Char ch) {
		return on() ? OniHooks.speed(ch) : 1f;
	}

	public static float attackDelay(Char attacker) {
		return on() ? OniHooks.attackDelay(attacker) : 1f;
	}

	public static int protect(Hero hero, int damage, Object source) {
		return KitsuneHooks.protect(hero, OniHooks.protect(hero, damage, source), source);
	}

	public static void hurt(Hero hero, int lost, Object source) {
		OniHooks.hurt(hero, lost, source);
		KitsuneHooks.hurt(hero, lost, source);
	}

	public static void died(Mob mob, Object cause) {
		if (!on()) return;
		OniHooks.died(mob);
		KitsuneHooks.died(mob, cause);
	}

	// --- equipment

	/** The curse of what {@code owner} wears leaves them alone. */
	public static boolean keepsCurse(boolean cursed, Char owner) {
		return cursed && on() && OniHooks.keepsCurses(owner);
	}

	/** A ring that is cursed, on someone who doesn't mind. */
	public static boolean keepsCurse(Item item) {
		return item.cursed && on() && OniHooks.keepsCurses(Party.holder(item));
	}

	public static int extraLevel(Item item) {
		return on() ? KitsuneHooks.extraLevel(item) : 0;
	}

	// --- the vault's mirror

	public static Item mirror(HeroClass cls, Item reward) {
		if (cls == HeroClass.ONI) return CursedBall.fromMirror();
		if (cls == HeroClass.KITSUNE) return Tail.fromMirror(Kitsune.tails(Party.current()));
		return reward;
	}

	public static String mirrorScene(HeroClass cls) {
		if (cls != HeroClass.ONI && cls != HeroClass.KITSUNE) return "";
		return Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.VaultMirror.class,
				cls == HeroClass.ONI ? "scene_oni" : "scene_kitsune");
	}
}
