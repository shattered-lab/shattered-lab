/*
 * Shattered Lab
 * Content pack "Magic Ling: weapons I": melee weapons from Magic Ling Pixel Dungeon by LingASDJ (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class MagicLingWeaponsA extends ContentPack {

	@Override
	public String id(){
		return "magicling_weapons_a";
	}

	@Override
	public Image icon(){
		return new ItemSprite(MLSheet.KING);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_t1")
				.rowOf(ImperialExorcism.class));
		out.add(new LibraryCatalog.Section("sec_t2")
				.rowOf(MerchantSword.class, Shovel.class));
		out.add(new LibraryCatalog.Section("sec_t3")
				.rowOf(Dairikyan.class, IceLingSword.class, JunglePoison.class, LifeTreeSword.class)
				.rowOf(MagicTorch.class, SkyShield.class));
		out.add(new LibraryCatalog.Section("sec_t4")
				.rowOf(KingSword.class, SDBSword.class, Seekingspear.class, VoidSword.class));
		out.add(new LibraryCatalog.Section("sec_t5")
				.rowOf(BoomSword.class, DragonShield.class, FiveRen.class, WashCrime.class)
				.rowOf(WhiteBlastSword.class, WitheWoodSword.class));
		out.add(new LibraryCatalog.Section("sec_unique")
				.rowOf(BloodthirstyThorn.class, FireFishSword.class, IceFishSword.class));
		return out;
	}

	//the three unique weapons (thorn and the fish swords) are library only
	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.WEP_T1, ImperialExorcism.class));
		out.add(new Loot(Generator.Category.WEP_T2, MerchantSword.class));
		out.add(new Loot(Generator.Category.WEP_T2, Shovel.class));
		out.add(new Loot(Generator.Category.WEP_T3, Dairikyan.class));
		out.add(new Loot(Generator.Category.WEP_T3, IceLingSword.class));
		out.add(new Loot(Generator.Category.WEP_T3, JunglePoison.class));
		out.add(new Loot(Generator.Category.WEP_T3, LifeTreeSword.class));
		out.add(new Loot(Generator.Category.WEP_T3, MagicTorch.class));
		out.add(new Loot(Generator.Category.WEP_T3, SkyShield.class));
		out.add(new Loot(Generator.Category.WEP_T4, KingSword.class));
		out.add(new Loot(Generator.Category.WEP_T4, SDBSword.class));
		out.add(new Loot(Generator.Category.WEP_T4, Seekingspear.class));
		out.add(new Loot(Generator.Category.WEP_T4, VoidSword.class));
		out.add(new Loot(Generator.Category.WEP_T5, BoomSword.class));
		out.add(new Loot(Generator.Category.WEP_T5, DragonShield.class));
		out.add(new Loot(Generator.Category.WEP_T5, FiveRen.class));
		out.add(new Loot(Generator.Category.WEP_T5, WashCrime.class));
		out.add(new Loot(Generator.Category.WEP_T5, WhiteBlastSword.class));
		out.add(new Loot(Generator.Category.WEP_T5, WitheWoodSword.class));
		return out;
	}
}
