/*
 * Shattered Lab, content pack "Warped: Frozen Caves": the Frozen Caves branch of Warped Pixel Dungeon by
 * GabriWar (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham. Warped ported the branch from
 * Unleashed Pixel Dungeon (FthrNature); the ice guardians, the caged kobold and the ice key come from
 * Remixed Dungeon (NYRDS).
 *
 * The branch (FrozenBranch, branch 2) has four ice cave floors, depths 21 to 24, and the demon lord's
 * hall at depth 25. Ways in: the gate in the Library, and an icy opening on Halls floor 22.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.frozen;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarpedFrozen extends ContentPack {

	@Override
	public String id() {
		return "warped_frozen";
	}

	@Override
	public Image icon() {
		return new Image(FrozenSprites.DIR + "ice_demon_lord.png", 0, 0, 20, 20);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_frozen").rowOf(IceKey.class));
		return out;
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs() {
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add(BrownWolf.class);
		out.add(GrayWolf.class);
		out.add(IceGuardian.class);
		//a miniboss and a boss: summoned only, they live in the branch
		out.add(IceGuardianCore.class);
		out.add(DemonLord.class);
		return out;
	}

	@Override
	public ArrayList<Branch> branches() {
		ArrayList<Branch> out = new ArrayList<>();
		out.add(new FrozenBranch());
		return out;
	}
}
