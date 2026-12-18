// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.DiamondGooRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.GooBossRoom;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import java.util.ArrayList;

public class MagicLingBosses extends ContentPack {
	public static void restoreAliases() {
		String old = MagicLingBosses.class.getPackage().getName() + ".";
		Bundle.addAlias(Goo.class, old + "SlimeKing");
		Bundle.addAlias(SewerBossLevel.class, old + "SLMKingLevel");
		Bundle.addAlias(DiamondGooRoom.class, old + "SLMBossRoom");
		Bundle.addAlias(GooBossRoom.GooNest.class, old + "SlimeKingBossRoom$GooNest");
	}

	static final PackSheet SHEET = PackSheet.register(36, "sprites/packs/magicling_bosses.png", 256, 16);
	static {
		SHEET.size(SHEET.base, 13, 13);
		SHEET.size(SHEET.base + 1, 12, 15);
		SHEET.size(SHEET.base + 2, 16, 16);
		SHEET.size(SHEET.base + 3, 15, 16);
		SHEET.size(SHEET.base + 4, 16, 16);
		SHEET.size(SHEET.base + 5, 11, 14);
		SHEET.size(SHEET.base + 6, 15, 16);
		SHEET.size(SHEET.base + 7, 16, 16);
		SHEET.size(SHEET.base + 8, 16, 16);
		SHEET.size(SHEET.base + 9, 16, 12);
	}

	public String id() { return "magicling_bosses"; }
	public Image icon() { return new ItemSprite(SHEET.base); }

	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//with the items pack on, the potion stands there among the other potions (MagicLingItems)
		if (LibraryCatalog.packOn("magicling_items")) out.add(
		    new LibraryCatalog.Section("sec_fruit").rowOf(CrivusFruitsFlake.class, StormRation.class));
		else out.add(
		    new LibraryCatalog.Section("sec_fruit").rowOf(CrivusFruitsFlake.class, Purity.class, StormRation.class));
		out.add(new LibraryCatalog.Section("sec_treasure")
		        .rowOf(MazeTreasure.Moon.class, MazeTreasure.Emerald.class, MazeTreasure.Dust.class,
		            MazeTreasure.Seal.class, MazeTreasure.Heart.class));
		return out;
	}

	public ArrayList<com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch> branches() {
		return new ArrayList<>(java.util.Collections.singletonList(new MiniChestMazeLevel.Gate()));
	}

	public ArrayList<ModRule> rules() {
		ArrayList<ModRule> out = new ArrayList<>();
		out.add(new AltBosses());
		out.add(new BossRush());
		return out;
	}

	public ArrayList<Class<? extends Mob>> mobs() {
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add(Qliphoth.class);
		out.add(QliphothLasher.class);
		out.add(DiamondKnight.class);
		out.add(NewDM720.class);
		out.add(CrivusStarFruits.class);
		out.add(SkyGoo.class);
		out.add(CrivusStarFruitsLasher.class);
		out.add(MoloHR.class);
		out.add(DCrystal.class);
		out.add(DimandMimic.class);
		return out;
	}
}
