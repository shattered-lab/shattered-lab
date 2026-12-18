/*
 * Shattered Lab, content pack "Experienced: Black Mimic".
 * Ported from Experienced Pixel Dungeon Redone by TrashboxBobylev (GPLv3),
 * based on Shattered Pixel Dungeon by Evan Debenham (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.mimic;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class ExperiencedBlackMimic extends ContentPack {

	public static final String ID = "experienced_black_mimic";

	@Override
	public String id() {
		return ID;
	}

	@Override
	public Image icon() {
		//16x16 crop of the boss's idle frame (frame 3)
		return new Image(BlackMimicSprite.TEXTURE, 48, 0, 16, 16);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		return new ArrayList<>();
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs() {
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add(BlackMimic.class);
		return out;
	}

	@Override
	public ArrayList<Branch> branches() {
		ArrayList<Branch> out = new ArrayList<>();
		out.add(new MimicBranch());
		return out;
	}
}
