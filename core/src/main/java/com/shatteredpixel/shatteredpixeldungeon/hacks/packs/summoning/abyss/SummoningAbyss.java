/*
 * Shattered Lab, content pack "Summoning: Abyss".
 * Endless post-game Abyss floors, mobs, traps, blobs and the Chaosstone from
 * Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), based on Shattered Pixel Dungeon
 * by Evan Debenham. Excludes all Undertale content.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.abyss;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class SummoningAbyss extends ContentPack {

	public static final String ID = "summoning_abyss";
	public static final String SPRITE_DIR = "sprites/packs/summoning_abyss/";
	public static final String ENV_DIR = "environment/packs/summoning_abyss/";

	static {
		//ensure item sprite sheet slot 42 is registered on pack load
		int ignored = AbyssSheet.CHAOSSTONE;
	}

	@Override
	public String id() {
		return ID;
	}

	@Override
	public Image icon() {
		return new Image(SPRITE_DIR + "dragon.png", 0, 0, 16, 16);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_abyss").rowOf(Chaosstone.class));
		return out;
	}

	@Override
	public ArrayList<Branch> branches() {
		ArrayList<Branch> out = new ArrayList<>();
		out.add(new AbyssBranch());
		return out;
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs() {
		return new ArrayList<>(Arrays.asList(
				SpectreRat.class,
				DarkestElf.class,
				NecroSlime.class,
				GhostChicken.class,
				Phantom.class,
				BlinkingMan.class,
				Trappet.class,
				AbyssalNightmare.class,
				Dragon.class,
				Dragon.SmallDragon.class,
				LostSpirit.class,
				AbyssalSpawner.class
		));
	}
}
