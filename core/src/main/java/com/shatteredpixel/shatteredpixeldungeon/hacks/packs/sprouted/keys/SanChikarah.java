/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F items/SanChikarah.java): the forged SanChikarah, made from the three pieces by an alchemy recipe (the
 * fork's Bop forged them). OPEN PORTAL on a floor of the main dungeon (or in the Library) takes the hero to
 * Shadow Yog's den, room 20 of the boss arenas (the lairs pack, sprouted_bosses, must be on). There, once every
 * Shadow Yog is dead, it takes the hero back to the same floor and cell and is used up. Elsewhere a strong aura
 * stops it, and the turn is lost.
 * Port notes:
 * - the fork allowed every floor of its main dungeon but the boss floors; Lab allows the floors the ancient
 *   keys allow (SproutedKey.usableHere);
 * - the fork's "Shadow Yog is dead" was one flag for the run; here it is the den's own (InfestBossLevel);
 * - the fork dropped the SanChikarah on the den, rebuilt on the next visit; here it is used up.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.lab.arenas.BossArenas;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedPortal;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.InfestBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses.SproutedBosses;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class SanChikarah extends Item {

	public static final String AC_PORT = "PORT";
	public static final float TIME_TO_USE = 1;

	{
		image = KeySheet.SANCHIKARAH;
		stackable = false;
		unique = true;
	}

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
		if (Dungeon.level instanceof InfestBossLevel) {
			((InfestBossLevel) Dungeon.level).leave( hero );
		} else if (usableHere()) {
			hero.busy();
			SproutedPortal.go( hero, BossArenas.ID, InfestBossLevel.ROOM, true );
		} else {
			GLog.w( Messages.get( SanChikarah.class, "preventing" ) );
		}
	}

	//where the den can be opened: where the ancient keys work, while the lairs pack is on
	public static boolean usableHere() {
		return SproutedKey.usableHere() && Packs.enabled( Packs.byId( SproutedBosses.ID ) );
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
		return new ItemSprite.Glowing( 0xFFFFCC );
	}
}
