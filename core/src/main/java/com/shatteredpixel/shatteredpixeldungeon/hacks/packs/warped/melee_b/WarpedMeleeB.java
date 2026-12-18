/*
 * Shattered Lab, content pack "Warped: weapons II".
 * Content pack "Warped: weapons II": the rest of the melee weapons of Warped Pixel Dungeon by GabriWar (GPLv3), which gathers them from Re-ARranged, Sprouted and other mods.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarpedMeleeB extends ContentPack {

	@Override
	public String id(){
		return "warped_melee_b";
	}

	@Override
	public Image icon(){
		return new ItemSprite(MeleeBSheet.HUGE_SWORD);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_t1")
				.rowOf(PocketKnife.class, Shovel.class));
		//its thrown weapons (the boomerang, the cross and the pot o' thunder) stand among the other Warped
		//thrown weapons while that pack is on (WarpedMissiles)
		boolean thrownThere = LibraryCatalog.packOn("warped_missiles");
		if (!thrownThere) out.add(new LibraryCatalog.Section("sec_t2")
				.rowOf(Boomerang.class));
		out.add(new LibraryCatalog.Section("sec_t3")
				.rowOf(Bible.class, SpearNShield.class));
		out.add(new LibraryCatalog.Section("sec_t4")
				.rowOf(UnholyBible.class, DeathSword.class));
		if (thrownThere) out.add(new LibraryCatalog.Section("sec_t5")
				.rowOf(ChainWhip.class, TrueRunicBlade.class, UnformedBlade.class, Chainsaw.class, Spade.class, MinersTool.class));
		else out.add(new LibraryCatalog.Section("sec_t5")
				.rowOf(ChainWhip.class, TrueRunicBlade.class, UnformedBlade.class, Chainsaw.class, Spade.class, MinersTool.class, Cross.class, PotOThunder.class));
		out.add(new LibraryCatalog.Section("sec_t6")
				.rowOf(AssassinsSpear.class, BeamSaber.class, ChainFlail.class, DualGreatSword.class, ForceGlove.class, HugeSword.class, Lance.class, MeisterHammer.class));
		out.add(new LibraryCatalog.Section("sec_t7")
				.rowOf(ObsidianShield.class, SharpKatana.class, HolySword.class, LanceNShield.class));
		out.add(new LibraryCatalog.Section("sec_relic")
				.rowOf(AresSword.class, CromCruachAxe.class, LokisFlail.class, NeptunusTrident.class));
		return out;
	}

	//crafted, unique and class-bound weapons stay in the library: tier 6 and 7 have no loot category, relics and the shovels are unique
	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.WEP_T1, PocketKnife.class));
		out.add(new Loot(Generator.Category.WEP_T3, Bible.class));
		out.add(new Loot(Generator.Category.WEP_T3, SpearNShield.class));
		out.add(new Loot(Generator.Category.WEP_T4, UnholyBible.class));
		out.add(new Loot(Generator.Category.WEP_T5, ChainWhip.class));
		out.add(new Loot(Generator.Category.WEP_T5, TrueRunicBlade.class));
		out.add(new Loot(Generator.Category.WEP_T5, UnformedBlade.class));
		out.add(new Loot(Generator.Category.MIS_T5, Cross.class));
		out.add(new Loot(Generator.Category.MIS_T5, PotOThunder.class));
		return out;
	}
}

