/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/Bone.java, ConchShell.java, AncientCoin.java: three copies of one class): the lair trophies.
 * OPEN PORTAL takes the hero to the trophy's lair, built anew. In the lair it takes the hero back to the
 * floor and cell it was used at, once the king is dead, and is used up; the pedestal does the same.
 * Elsewhere a strong aura stops it, and the turn is lost.
 * Port notes:
 * - the fork allowed depths 2 to 24 of its dungeon; Lab allows the floors of the ancient keys (SproutedKey):
 *   the main dungeon from the Library to floor 25 except the boss floors and sealed levels;
 * - the fork stopped a trophy while the hero's pet did not follow; pets always follow in Lab.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedPortal;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys.SproutedKey;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public abstract class LairTrophy extends Item {

	public static final String AC_PORT = "PORT";
	public static final float TIME_TO_USE = 1;

	//the fork's black glow
	private static final ItemSprite.Glowing BLACK = new ItemSprite.Glowing( 0x000000 );

	{
		stackable = false;
		unique = true;
	}

	//the boss arenas room of the trophy's lair
	public abstract int room();

	//the name of the trophy in SproutedState.dropped: one drop per run
	public abstract String dropName();

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_PORT );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (!action.equals( AC_PORT )) {
			super.execute( hero, action );
			return;
		}
		hero.spend( TIME_TO_USE );
		if (onOwnLair()) {
			leaveLair( hero );
		} else if (usableHere()) {
			hero.busy();
			SproutedPortal.go( hero, BossArenas.ID, room(), true );
		} else {
			GLog.w( Messages.get( this, "preventing" ) );
		}
	}

	public boolean onOwnLair() {
		return Dungeon.branch == BossArenas.ID && Dungeon.depth == room() && Dungeon.level instanceof LairLevel;
	}

	//the way out of the trophy's own lair (the Tengu den is no LairLevel)
	protected void leaveLair( Hero hero ) {
		((LairLevel) Dungeon.level).leave( hero );
	}

	public static boolean usableHere() {
		return SproutedKey.usableHere();
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc" ) + "\n\n" + Messages.get( LairTrophy.class, "use" );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return BLACK;
	}
}
