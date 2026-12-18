/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/TenguKey.java): the hideout key, Tengu's trophy. OPEN PORTAL takes the hero to the Tengu den
 * (TenguDenLevel), built anew; there, once Tengu is dead, it takes the hero back where it was used, and is used
 * up. The fork's sprite is the ancient key's, with a black glow.
 * With the rule "pack loot" a gnoll archer drops it once per run (LairHooks): past 50 archer kills one time in
 * ten, past 100 always. The fork only dropped it once the prison's Tengu was dead; Lab asks for the deepest floor
 * to be past 10 instead.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class TenguKey extends LairTrophy {

	public static final String DROP = "tengu_key";

	{
		image = BossSheet.TENGU_KEY;
	}

	@Override
	public int room() {
		return TenguDenLevel.ROOM;
	}

	@Override
	public String dropName() {
		return DROP;
	}

	@Override
	public boolean onOwnLair() {
		return Dungeon.branch == BossArenas.ID && Dungeon.depth == room() && Dungeon.level instanceof TenguDenLevel;
	}

	@Override
	protected void leaveLair( Hero hero ) {
		((TenguDenLevel) Dungeon.level).leave( hero );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc" ) + "\n\n" + Messages.get( this, "use" );
	}
}
