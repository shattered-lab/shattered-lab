/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * Four ancient keys, each opening a side level of branch 20 (SproutedBranch): the Field (gnoll archers), the
 * Battle level (mossy skeletons), the fishing cave (albino piranhas) and the gold vault (gold thieves), each
 * with its protectors. The same key brings the hero back; big kill counts earn rewards (SproutedKey). The
 * Library shelf has the keys and the fishing bomb; with the rule "Key carriers" the keys drop in runs as in
 * the fork (KeyCarriers, KeyHooks). Kill counters are kept whenever the pack is on.
 *
 * The three books open the book levels of the same branch (SproutedBook): the Catacomb, the Fortress and the
 * Chasm, each with a piece of the SanChikarah on its far pedestal. An alchemy pot forges the three pieces into
 * the SanChikarah, which opens Shadow Yog's den (room 20 of the boss arenas, from the lairs pack). The Library
 * shelf has the books, the pieces and the SanChikarah.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class SproutedKeys extends ContentPack {

	public static final String ID = "sprouted_keys";

	@Override
	public String id() {
		return ID;
	}

	@Override
	public Image icon() {
		return new ItemSprite( new CityKey() );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_keys" )
				.rowOf( SewersKey.class, PrisonKey.class, CavesKey.class, CityKey.class )
				.rowOf( FishingBomb.class ) );
		out.add( new LibraryCatalog.Section( "sec_books" )
				.rowOf( BookOfDead.class, BookOfLife.class, BookOfTranscendence.class )
				.rowOf( SanChikarahDeath.class, SanChikarahLife.class, SanChikarahTranscend.class, SanChikarah.class ) );
		return out;
	}

	private final java.util.List<Recipe> recipes = java.util.Collections.<Recipe>singletonList( new SanChikarahPiece.Forge() );

	@Override
	public java.util.List<Recipe> recipes() {
		return recipes;
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs() {
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( ForestProtector.class );
		out.add( GraveProtector.class );
		out.add( FishProtector.class );
		out.add( VaultProtector.class );
		out.add( FieldArcher.class );
		out.add( AlbinoPiranha.class );
		out.add( GoldThief.class );
		out.add( FlyingProtector.class );
		out.add( Sentinel.class );
		return out;
	}

	@Override
	public ArrayList<ModRule> rules() {
		ArrayList<ModRule> out = new ArrayList<>();
		out.add( new KeyCarriers() );
		return out;
	}

	@Override
	public ArrayList<Branch> branches() {
		ArrayList<Branch> out = new ArrayList<>();
		out.add( new SproutedBranch() );
		return out;
	}

	@Override
	public ArrayList<Item> kit() {
		ArrayList<Item> k = new ArrayList<>();
		k.add( new SewersKey() );
		k.add( new PrisonKey() );
		k.add( new CavesKey() );
		k.add( new CityKey() );
		k.add( new FishingBomb().quantity( 10 ) );
		k.add( new BookOfDead() );
		k.add( new BookOfLife() );
		k.add( new BookOfTranscendence() );
		return k;
	}
}
