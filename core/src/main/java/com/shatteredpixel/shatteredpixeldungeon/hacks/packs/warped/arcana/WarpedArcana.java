/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * WarpedArcana: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarpedArcana extends ContentPack {

	@Override public ArrayList<com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule> rules(){
		ArrayList<com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule> out=new ArrayList<>();
		out.add(new Rituals());
		return out;
	}

	private static final Class<? extends Item>[] WANDS = new Class[]{
			WandOfAmok.class, WandOfAvalanche.class, WandOfBlink.class, WandOfFirebolt.class,
			WandOfFlock.class, WandOfPoison.class, WandOfSlowness.class, WandOfTelekinesis.class,
			WandOfTeleportation.class};

	@Override
	public String id(){
		return "warped_arcana";
	}

	@Override
	public Image icon(){
		return new ItemSprite(ArcanaSheet.WAND_FIREBOLT);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_wands")
				.rowOf(WandOfAmok.class, WandOfAvalanche.class, WandOfBlink.class, WandOfFirebolt.class,
						WandOfFlock.class)
				.rowOf(WandOfPoison.class, WandOfSlowness.class, WandOfTelekinesis.class,
						WandOfTeleportation.class));
		out.add(new LibraryCatalog.Section("sec_rings").rowOf(RingOfSating.class));
		out.add(new LibraryCatalog.Section("sec_artifacts")
				.rowOf(RingOfDisintegration.class, RingOfFrost.class, CandleOfMindVision.class, MagicQuiver.class));
		out.add(new LibraryCatalog.Section("sec_bombs")
				.rowOf(ClusterBomb.class, DizzyBomb.class, SmartBomb.class, DumplingBomb.class,
						HolyHandGrenade.class));
		return out;
	}

	//Generator has no bomb category in 4.0.2, so the bombs lie on floors among the regular items
	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		for (Class<? extends Item> c : WANDS) out.add(new Loot(Generator.Category.WAND, c));
		out.add(new Loot(Generator.Category.RING, RingOfSating.class));
		out.add(new Loot(Generator.Category.ARTIFACT, RingOfDisintegration.class));
		out.add(new Loot(Generator.Category.ARTIFACT, RingOfFrost.class));
		out.add(new Loot(Generator.Category.ARTIFACT, CandleOfMindVision.class));
		out.add(new Loot(Generator.Category.ARTIFACT, MagicQuiver.class));
		for (Class<? extends Item> c : new Class[]{ClusterBomb.class, DizzyBomb.class, SmartBomb.class,
				DumplingBomb.class, HolyHandGrenade.class}){
			out.add(Loot.anywhere(c, 0.3f));
		}
		return out;
	}
}
