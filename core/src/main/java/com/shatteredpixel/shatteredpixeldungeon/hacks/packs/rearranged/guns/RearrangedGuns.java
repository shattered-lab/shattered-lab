/*
 * Shattered Lab
 * Content pack "Re-ARranged: firearms": the guns of Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), on
 * the talent-free Gun of Warped Pixel Dungeon by GabriWar (GPLv3), with their ammunition. Any hero can
 * use them; there is no Gunner class here. The gun smithing tool changes a gun's modifications.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;

public class RearrangedGuns extends ContentPack {

	public static void shopStock(ArrayList<Item> stock){
		if (Dungeon.branch == 0 && Dungeon.depth >= 5 && Packs.enabled(Packs.byId("rearranged_guns"))){
			stock.add(new BulletBelt().quantity(Dungeon.depth/5));
		}
	}

	@Override
	public String id(){
		return "rearranged_guns";
	}

	@Override
	public Image icon(){
		return new ItemSprite(GunSheet.AR_T3);
	}

	static boolean alchemyOn(){
		ContentPack p = Packs.byId("rearranged_alchemy");
		return p != null && Packs.enabled(p);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_t1")
				.rowOf(AR_T1.class));
		out.add(new LibraryCatalog.Section("sec_t2")
				.rowOf(AR_T2.class, HG_T2.class, SMG_T2.class));
		out.add(new LibraryCatalog.Section("sec_t3")
				.rowOf(AR_T3.class, MG_T3.class, SG_T3.class, SR_T3.class, GL_T3.class));
		out.add(new LibraryCatalog.Section("sec_t4")
				.rowOf(AR_T4.class, SMG_T4.class, RL_T4.class));
		out.add(new LibraryCatalog.Section("sec_t5")
				.rowOf(AR_T5.class, HG_T5.class, SMG_T5.class, MG_T5.class)
				.rowOf(SG_T5.class, SR_T5.class, GL_T5.class, RL_T5.class)
				.rowOf(FT_T5.class, LG_T5.class));
		//the alchemy pack's guns are made in the alchemy pot from blueprints; they stand with the other guns
		if (alchemyOn()){
			out.add(new LibraryCatalog.Section("sec_t6")
					.rowOf(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy.AR_T6.class,
							com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy.SR_T6.class,
							com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy.HG_T6.class,
							com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy.GL_T6.class,
							com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy.RL_T6.class));
			out.add(new LibraryCatalog.Section("sec_t7")
					.rowOf(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.alchemy.TacticalShield.class));
		} else if (LibraryCatalog.packOn("rearranged_labs")){
			//without the alchemy pack, the Labs' own tier 6 guns (SWAT drops) stand here (RearrangedLabs)
			out.add(new LibraryCatalog.Section("sec_t6_labs")
					.rowOf(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.HG_T6.class,
							com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.SR_T6.class));
		}
		out.add(new LibraryCatalog.Section("sec_ammo")
				.rowOf(BulletItem.class, BulletBelt.class));
		//the tool, and an assault rifle with each modification (its description names it)
		LibraryCatalog.Section mods = new LibraryCatalog.Section("sec_mods");
		ArrayList<LibraryCatalog.Maker> row = new ArrayList<>();
		row.add(LibraryCatalog.of(GunSmithingTool.class));
		for (String kind : GunSmithingTool.KINDS){
			for (Enum<?> mod : GunSmithingTool.values(kind)){
				if (mod.ordinal() == 0) continue;
				row.add(modded(mod));
				if (row.size() == 7){
					mods.row(row.toArray(new LibraryCatalog.Maker[0]));
					row.clear();
				}
			}
		}
		if (!row.isEmpty()) mods.row(row.toArray(new LibraryCatalog.Maker[0]));
		out.add(mods);
		return out;
	}

	public static LibraryCatalog.Maker modded(final Enum<?> mod){
		return () -> {
			Gun gun = new AR_T3();
			GunSmithingTool.set(gun, mod);
			return LibraryCatalog.prepare(gun);
		};
	}

	//each gun in the weapon category of its tier. The fork gave its guns half the weight of a regular
	//weapon (1 against 2), except the tier 1 rifle
	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		gun(out, AR_T1.class, 1, 1f);
		gun(out, AR_T2.class, 2, 0.5f);
		gun(out, HG_T2.class, 2, 0.5f);
		gun(out, SMG_T2.class, 2, 0.5f);
		gun(out, AR_T3.class, 3, 0.5f);
		gun(out, MG_T3.class, 3, 0.5f);
		gun(out, SG_T3.class, 3, 0.5f);
		gun(out, SR_T3.class, 3, 0.5f);
		gun(out, GL_T3.class, 3, 0.5f);
		gun(out, AR_T4.class, 4, 0.5f);
		gun(out, SMG_T4.class, 4, 0.5f);
		gun(out, RL_T4.class, 4, 0.5f);
		gun(out, AR_T5.class, 5, 0.5f);
		gun(out, HG_T5.class, 5, 0.5f);
		gun(out, SMG_T5.class, 5, 0.5f);
		gun(out, MG_T5.class, 5, 0.5f);
		gun(out, SG_T5.class, 5, 0.5f);
		gun(out, SR_T5.class, 5, 0.5f);
		gun(out, GL_T5.class, 5, 0.5f);
		gun(out, RL_T5.class, 5, 0.5f);
		gun(out, FT_T5.class, 5, 0.5f);
		gun(out, LG_T5.class, 5, 0.5f);
		//ammunition lies on floors among the regular items
		out.add(Loot.anywhere(BulletBelt.class, 1.5f));
		out.add(Loot.anywhere(BulletItem.class, 1f));
		out.add(Loot.anywhere(GunSmithingTool.class, 0.5f));
		return out;
	}

	private static final Generator.Category[] WEP = {null, Generator.Category.WEP_T1, Generator.Category.WEP_T2,
			Generator.Category.WEP_T3, Generator.Category.WEP_T4, Generator.Category.WEP_T5};

	private static void gun(ArrayList<Loot> out, Class<? extends Gun> cls, int tier, float weight){
		out.add(new Loot(WEP[tier], cls, weight, tier));
	}
}
