/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * RatKingCourtPack: the Rat King as a boss, his court, his rats and the threadripper,
 * from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import java.util.ArrayList;
import java.util.Arrays;

public class RatKingCourtPack extends ContentPack {

	public static final String ID = "warped_rat_king";
	public static final String DIR = "sprites/packs/warped_rat_king/";

	@Override
	public String id() {
		return ID;
	}

	@Override
	public Image icon() {
		Image i = new Image( DIR + "ratkingboss.png" );
		i.frame( new TextureFilm( i.texture, 16, 17 ).get( 0 ) );
		return i;
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		return new ArrayList<>();
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs() {
		return new ArrayList<>( Arrays.<Class<? extends Mob>>asList(
				RatKingBoss.class, ThreadRipper.class, EmperorRat.class, EmperorAlbino.class ) );
	}

	@Override
	public ArrayList<Branch> branches() {
		return new ArrayList<>( Arrays.<Branch>asList( new CourtBranch() ) );
	}
}
