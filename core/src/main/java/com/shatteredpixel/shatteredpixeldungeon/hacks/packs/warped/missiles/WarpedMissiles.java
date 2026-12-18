/*
 * Shattered Lab
 * Content pack "Warped: thrown weapons": thrown weapons from Warped Pixel Dungeon by GabriWar (GPLv3),
 * which gathers them from Sprouted Pixel Dungeon and other mods.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarpedMissiles extends ContentPack {

	@Override
	public String id(){
		return "warped_missiles";
	}

	@Override
	public Image icon(){
		return new ItemSprite(MissileSheet.HUGE_SHURIKEN);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_t1")
				.rowOf(Brick.class, Skull.class, Wave.class, BottleFire.class,
						ThrowingSkull.class, ThrowingWave.class, HoneyArrow.class, RiceBall.class));
		//the thrown weapons of the weapons II pack stand here among their tiers while that pack is on (WarpedMeleeB)
		boolean meleeB = LibraryCatalog.packOn("warped_melee_b");
		LibraryCatalog.Section t2 = new LibraryCatalog.Section("sec_t2");
		if (meleeB) t2.rowOf(CurareShuriken.class, IncendiaryShuriken.class, ForestDart.class,
						EmpBola.class, MindArrow.class, HolyWater.class,
						com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.Boomerang.class);
		else t2.rowOf(CurareShuriken.class, IncendiaryShuriken.class, ForestDart.class,
						EmpBola.class, MindArrow.class, HolyWater.class);
		out.add(t2);
		out.add(new LibraryCatalog.Section("sec_t3")
				.rowOf(SmallChakram.class));
		out.add(new LibraryCatalog.Section("sec_t4")
				.rowOf(JupitersWraith.class));
		LibraryCatalog.Section t5 = new LibraryCatalog.Section("sec_t5");
		if (meleeB) t5.rowOf(HugeShuriken.class,
						com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.Cross.class,
						com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b.PotOThunder.class);
		else t5.rowOf(HugeShuriken.class);
		out.add(t5);
		return out;
	}

	//Jupiter's Wraith is a unique relic and never drops at random
	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		for (Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item> c : new Class[]{
				Brick.class, Skull.class, Wave.class, BottleFire.class, ThrowingSkull.class,
				ThrowingWave.class, HoneyArrow.class, RiceBall.class}){
			out.add(new Loot(Generator.Category.MIS_T1, c));
		}
		for (Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item> c : new Class[]{
				CurareShuriken.class, IncendiaryShuriken.class, ForestDart.class,
				EmpBola.class, MindArrow.class, HolyWater.class}){
			out.add(new Loot(Generator.Category.MIS_T2, c));
		}
		out.add(new Loot(Generator.Category.MIS_T3, SmallChakram.class));
		out.add(new Loot(Generator.Category.MIS_T5, HugeShuriken.class));
		return out;
	}
}
