/*
 * Shattered Lab, content pack "Experienced: arena": the grinding arena from Experienced Pixel Dungeon by
 * TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham.
 *
 * The arena is a branch (hacks/branches): an extra floor off the dungeon, reached through its gate in the
 * Library or with a ticket. Monsters of every region keep coming in waves and drop gold and items; a shop
 * of treasure bags (from the "Experienced: treasure & curiosities" pack) never runs out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.arena;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class ExperiencedArena extends ContentPack {

	@Override
	public String id() {
		return "experienced_arena";
	}

	@Override
	public Image icon() {
		return new ItemSprite(ArenaSheet.TICKET);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_arena").rowOf(TicketToArena.class));
		return out;
	}

	//the fork sells a ticket in every shop; here it lies on floors now and then (pack loot rule)
	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		out.add(Loot.anywhere(TicketToArena.class, 0.2f));
		return out;
	}

	@Override
	public ArrayList<Branch> branches() {
		ArrayList<Branch> out = new ArrayList<>();
		out.add(new ArenaBranch());
		return out;
	}
}
