/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import java.util.ArrayList;
import java.util.Arrays;

public class MagicLingDragon extends ContentPack {
	static final String DIR = "sprites/packs/magicling_dragon/";
	static final PackSheet SHEET = PackSheet.register(40,"sprites/packs/magicling_dragon.png",256,16);
	static {
		SHEET.size(SHEET.base,13,15);
		SHEET.size(SHEET.base+1,9,9);
		SHEET.size(SHEET.base+2,9,9);
		SHEET.size(SHEET.base+3,16,16);
		SHEET.size(SHEET.base+4,9,14);
	}

	public String id(){ return "magicling_dragon"; }
	public Image icon(){ return new ItemSprite(SHEET.base+3); }

	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_dragon").rowOf(DragonHeart.class,DragonWater.class,
				LingJing.class,ClearCryStal.class,ClearHStal.class));
		return out;
	}

	public ArrayList<Branch> branches(){
		return new ArrayList<>(Arrays.asList(new DragonBranch(),new FestivalBranch()));
	}

	public ArrayList<ModRule> rules(){
		return new ArrayList<>(Arrays.asList(new CaveEntrance()));
	}

	public static class CaveEntrance extends ModRule {
		public String id(){ return "dragon_cave_room"; }
	}

	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add(PiraLand.class);
		out.add(RiceRat.class);
		out.addAll(Arrays.asList(DiedClearElemet.COLORS));
		return out;
	}
}
