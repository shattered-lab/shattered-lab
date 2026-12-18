/*
 * Shattered Lab, content pack "Sandbox: ring of time".
 * The ring of time from Sandbox Pixel Dungeon by AlphaDraxonis (GPLv3), concept by Arachnentoma, based on
 * Shattered Pixel Dungeon by Evan Debenham. In the fork it only comes from the level editor (drop chance 0);
 * here it drops like the other pack rings when the run has the "Pack loot" rule.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sandbox.items;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class SandboxItems extends ContentPack {

	public static final String ID = "sandbox_items";

	@Override
	public String id() {
		return ID;
	}

	@Override
	public Image icon() {
		return new ItemSprite(SandboxSheet.RING_TIME);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_rings").rowOf(RingOfTime.class));
		return out;
	}

	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.RING, RingOfTime.class));
		return out;
	}
}
