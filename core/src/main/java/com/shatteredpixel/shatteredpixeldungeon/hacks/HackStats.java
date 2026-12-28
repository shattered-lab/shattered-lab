/*
 * Shattered Lab
 * Anonymous play statistics: only after the player has agreed, can be turned off in settings.
 * Sent only by the Android build with Firebase, see CrashReports. The names of the events carry the most
 * important value, so they can be read in the standard event report.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetHost;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.watabou.utils.CrashReports;

import java.util.ArrayList;
import java.util.Locale;

public class HackStats {

	private static final String KEY_CONSENT = "shd_stats";
	public static final int UNKNOWN = 0, YES = 1, NO = 2;

	public static boolean available(){
		return CrashReports.available() && CrashReports.service.hasStats();
	}

	public static int consent(){
		return SPDSettings.getInt(KEY_CONSENT, UNKNOWN, UNKNOWN, NO);
	}

	public static void setConsent(boolean yes){
		SPDSettings.put(KEY_CONSENT, yes ? YES : NO);
		CrashReports.enableStats(yes);
	}

	public static void applyConsent(){
		if (available()) CrashReports.enableStats(consent() == YES);
	}

	private static void event(String name, Object... values){
		if (available() && consent() == YES) CrashReports.event(name, values);
	}

	private static String mode(){
		return Net.isOnline() && !NetHost.bot ? "online" : Party.size() > 1 ? "bots" : "solo";
	}

	private static String id(Hero h){
		return h == null ? "none" : h.heroClass.name().toLowerCase(Locale.ROOT);
	}

	private static String packs(){
		ArrayList<String> ids = new ArrayList<>();
		for (ContentPack p : Packs.active()) ids.add(p.id());
		return ids.isEmpty() ? "none" : String.join(",", ids);
	}

	//a statistic must never disturb the game
	public static void runStarted(){
		if (!available() || consent() != YES) return;
		try {
			event("start_" + mode(), "players", Party.size(), "packs", packs(), "rules", ModRules.active().size(),
					"challenges", Integer.bitCount(Dungeon.challenges));
			for (Hero h : Party.heroes) event("hero_" + id(h), "mode", mode());
		} catch (RuntimeException ignored){}
	}

	//this device joined a game of somebody else, the host counts the run
	public static void joined(){
		if (!available() || consent() != YES) return;
		try {
			event("start_joined", "players", Party.size(), "hero", id(Party.local()));
		} catch (RuntimeException ignored){}
	}

	public static void newFloor(int depth){
		if (!available() || consent() != YES) return;
		try {
			event(String.format(Locale.ROOT, "floor_%02d", depth), "hero", id(Party.first()), "mode", mode());
		} catch (RuntimeException ignored){}
	}

	public static void runEnded(boolean win, Object cause){
		if (!available() || consent() != YES) return;
		try {
			Class<?> c = cause instanceof Class ? (Class<?>) cause : cause == null ? null : cause.getClass();
			event(win ? "run_won" : "run_lost", "hero", id(Party.first()), "mode", mode(), "players", Party.size(),
					"depth", Dungeon.depth, "hero_lvl", Party.first().lvl, "cause", c == null ? "none" : c.getSimpleName(),
					"turns", (long) Statistics.duration, "packs", packs(), "cheats", HackCheats.used() ? 1 : 0);
		} catch (RuntimeException ignored){}
	}
}
