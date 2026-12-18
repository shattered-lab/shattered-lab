// From Warped Pixel Dungeon by GabriWar (GPLv3), based on Remixed Dungeon by NYRDS.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.spider;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarpedSpider extends ContentPack {

	@Override
	public String id() {
		return "warped_spider";
	}

	@Override
	public Image icon() {
		return new Image(DIR + "rm_spider_queen.png", 0, 0, 16, 16);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_spider").rowOf(SpiderCharm.class));
		return out;
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs() {
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add(SpiderQueen.class);
		return out;
	}

	@Override
	public ArrayList<Branch> branches() {
		ArrayList<Branch> out = new ArrayList<>();
		out.add(new SpiderBranch());
		return out;
	}

	public static final String DIR = "sprites/packs/warped_spider/";
	static final PackSheet SHEET = PackSheet.register(37, "sprites/packs/warped_spider.png", 256, 16);
	static { SHEET.size(SHEET.base, 10, 13); }

	public ArrayList<ModRule> rules(){
		ArrayList<ModRule> rules = new ArrayList<>();
		rules.add(new NestEntrance());
		rules.add(new NestLoop());
		return rules;
	}

	public static class NestEntrance extends ModRule {
		public String id(){ return "spider_nest"; }
	}

	public static class NestLoop extends ModRule {
		public String id(){ return "spider_loop"; }
	}
}
