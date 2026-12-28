/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * Sprouted's dew: the dew vial (100 drops, actions that heal, speed up and bless), yellow, red and violet
 * dewdrops worth 2, 5 and 50 drops in the vial, the three upgrade goos, and three plants: the dewcatcher,
 * which sheds coloured dew, the phase pitcher, which grows on a pool of transmutation water, and the upgrade
 * eater (Flytrap), which eats an item thrown at it and gives goo for it. The Library garden has a well of
 * upgrade eating. The seeds drop with the "pack loot" rule.
 *
 * Dewdrop.doPickUp gives the dew vial priority over the waterskin
 * while the pack is on and the vial has room.
 *
 * Dew Draw adds the vial on floor 1, the tinkerers and the toadstool they need.
 * HighGrass.trample calls grass and MobSpawner.act calls holdRespawn.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedHooks;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SproutedDew extends ContentPack {

	public static final String ID = "sprouted_dew";

	@Override
	public String id() {
		return ID;
	}

	public static boolean on() {
		return SproutedHooks.on( ID );
	}

	// Dew collection

	//Dewdrop.doPickUp, before the waterskin: true when the drop went into the hero's dew vial (fork Dewdrop and
	//its coloured copies .doPickUp: a vial that is not full takes every drop). Returns false at once, drawing no
	//random numbers, while the pack is off or without a vial.
	public static boolean pickUp( Dewdrop dew, Hero hero, int pos ) {
		if (!on()) return false;
		DewVial vial = hero.belongings.getItem( DewVial.class );
		if (vial == null || vial.isFull()) return false;

		vial.collectDew( units( dew ) * dew.quantity() );
		GameScene.pickUp( dew, pos );

		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer.ArcherClass.dewdrop( hero ); //as the game's own dew pick-up
		Sample.INSTANCE.play( Assets.Sounds.DEWDROP );
		hero.spendAndNext( dew.pickupDelay() );
		return true;
	}

	//the Library's x10 and x100 of a dewdrop (WndLibraryItem.take): into the dew vial while it has room
	public static boolean takeMany( Dewdrop dew, int n ) {
		if (!on() || Dungeon.hero() == null) return false;
		DewVial vial = Dungeon.hero().belongings.getItem( DewVial.class );
		if (vial == null || vial.isFull()) return false;
		vial.collectDew( units( dew ) * n );
		return true;
	}

	//how many drops a dewdrop is worth in the vial: 1, yellow 2, red 5, violet 50
	public static int units( Dewdrop dew ) {
		return dew instanceof ColouredDewdrop ? ((ColouredDewdrop) dew).vialUnits() : 1;
	}

	// Dew Draw

	//HighGrass.trample, after the game's dew chance: with the rule, the fork's grass dew (DewDraw.grass); while the
	//rule is off it returns the game's chance at once and draws no random numbers
	public static float grass( Level level, int pos, int naturalism, float lootChance ) {
		return DewDraw.grass( level, pos, naturalism, lootChance );
	}

	//MobSpawner.act: true while Dew Draw holds this floor's new monsters back until it is cleared
	public static boolean holdRespawn() {
		return DewDraw.holdRespawn();
	}

	// ===== the pack =====

	@Override
	public Image icon() {
		return new ItemSprite( DewSheet.DEW_VIAL );
	}

	//a vial filled to the brim
	static LibraryCatalog.Maker fullVial() {
		return new LibraryCatalog.Maker() {
			@Override
			public Item make() {
				DewVial v = new DewVial();
				v.setVolume( DewVial.MAX_VOLUME );
				return v;
			}
		};
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_dew" )
				.row( fullVial(), LibraryCatalog.of( YellowDewdrop.class ), LibraryCatalog.of( RedDewdrop.class ),
						LibraryCatalog.of( VioletDewdrop.class ) )
				.rowOf( UpgradeBlobYellow.class, UpgradeBlobRed.class, UpgradeBlobViolet.class )
				.rowOf( Toadstool.class ) );
		out.add( new LibraryCatalog.Section( "sec_seeds" )
				.rowOf( DewcatcherPlant.Seed.class, PhaseshiftPlant.Seed.class, Flytrap.Seed.class ) );
		return out;
	}

	//the fork's high grass seed table (F Generator.java:271-279, category SEED): a regular seed has weight 12,
	//the dewcatcher 8, the upgrade eater 4 and the phase pitcher 1. A Loot weight of 1 is one regular seed.
	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		out.add( new Loot( Generator.Category.SEED, DewcatcherPlant.Seed.class, 8 / 12f, 0 ) );
		out.add( new Loot( Generator.Category.SEED, Flytrap.Seed.class, 4 / 12f, 0 ) );
		out.add( new Loot( Generator.Category.SEED, PhaseshiftPlant.Seed.class, 1 / 12f, 0 ) );
		return out;
	}

	@Override
	public ArrayList<ModRule> rules() {
		ArrayList<ModRule> out = new ArrayList<>();
		out.add( new DewDraw() );
		return out;
	}

	@Override
	public List<Class<? extends WellWater>> libraryWells() {
		return Collections.<Class<? extends WellWater>>singletonList( WaterOfUpgradeEating.class );
	}

	@Override
	public ArrayList<Item> kit() {
		ArrayList<Item> k = new ArrayList<>();
		DewVial v = new DewVial();
		v.setVolume( DewVial.MAX_VOLUME );
		k.add( v );
		k.add( new YellowDewdrop() );
		k.add( new RedDewdrop() );
		k.add( new VioletDewdrop() );
		k.add( new UpgradeBlobYellow() );
		k.add( new UpgradeBlobRed() );
		k.add( new UpgradeBlobViolet() );
		k.add( new DewcatcherPlant.Seed().quantity( 3 ) );
		k.add( new PhaseshiftPlant.Seed() );
		k.add( new Flytrap.Seed() );
		return k;
	}
}
