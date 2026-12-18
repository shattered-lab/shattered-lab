/*
 * Shattered Lab. Adapted from Sprouted Pixel Dungeon by dachhack, GPL-3.0-or-later.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedPortal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class Palantir extends Item {
	public static final String AC_PORT = "PORT";
	private boolean used;

	{
		image = BossSheet.PALANTIR;
		unique = true;
	}

	private boolean inArena() { return Dungeon.level instanceof ZotBossLevel; }

	private boolean canEnter() {
		return !used && Dungeon.level != null && !Dungeon.level.locked && !Dungeon.bossLevel()
				&& Dungeon.branch == 0 && Packs.enabled(Packs.byId(SproutedBosses.ID));
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (canEnter() || inArena()) actions.add(AC_PORT);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		if (!AC_PORT.equals(action)) {
			super.execute(hero, action);
			return;
		}
		if (inArena()) {
			((ZotBossLevel) Dungeon.level).leave(hero);
		} else if (canEnter()) {
			used = true;
			hero.spend(1);
			hero.busy();
			SproutedPortal.go(hero, BossArenas.ID, ZotBossLevel.ROOM, true);
		} else {
			GLog.w(Messages.get(this, "preventing"));
		}
	}

	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("palantir_used", used); }
	@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); used = b.getBoolean("palantir_used"); }
}
