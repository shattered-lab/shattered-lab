/*
 * Shattered Lab, content pack "Magic Ling: Christmas".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * MagicLingChristmas: the pack. Choco's clearing with the Christmas tree (ChocoInnBranch, a Library gate), her runaway
 * gift, and the rule that gives the Huntress the winter clothes, snowy arrows and a festive burst for a kill.
 * Changes from the fork: it happened on certain days of the year and only for the Huntress; here it's there while the
 * pack is on, for every hero. The clothes were the prize and could later be bought in a shop, here they are a rule.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class MagicLingChristmas extends ContentPack {

	public static final String ID = "magicling_christmas", DIR = "sprites/packs/magicling_christmas/";
	private static final PackSheet SHEET = PackSheet.register( 75, "sprites/packs/magicling_christmas.png", 256, 16 );
	public static final int GIFT = SHEET.base;
	static { SHEET.size( GIFT, 13, 14 ); }

	@Override
	public String id(){ return ID; }

	@Override
	public Image icon(){ return new ItemSprite( GIFT ); }

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){ return new ArrayList<>(); }

	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( ChrisGift.class );
		return out;
	}

	@Override
	public ArrayList<Branch> branches(){
		ArrayList<Branch> out = new ArrayList<>();
		out.add( new ChocoInnBranch() );
		return out;
	}

	@Override
	public ArrayList<ModRule> rules(){
		ArrayList<ModRule> out = new ArrayList<>();
		out.add( new WinterHuntress() );
		return out;
	}

	/** See XmasLook. */
	public static class WinterHuntress extends ModRule {
		public static final String ID = "magicling_winter_huntress";
		@Override public String id(){ return ID; }
	}
}
