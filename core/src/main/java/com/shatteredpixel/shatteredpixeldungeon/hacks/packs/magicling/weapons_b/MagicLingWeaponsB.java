/*
 * Shattered Lab
 * Content pack "Magic Ling: weapons II": melee weapons and a weapon enchantment from Magic Ling Pixel Dungeon
 * by LingASDJ (GPLv3), from its fiveend, spdtomlpd and legend folders.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b.enchants.ExplosionX;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class MagicLingWeaponsB extends ContentPack {

	private static final Class<?>[] T2 = { BloodDagger.class, TwoStick.class, KillKing.class, SpikedChakram.class,
			RitualSword.class, TreeList.class };
	private static final Class<?>[] T3 = { ElectrifiedFlail.class, MagneticHammer.class, CursedBlade.class,
			QuickSword.class, ReedPipe.class, TheDrip.class, TragicCode.class };
	private static final Class<?>[] T4 = { Lance.class, SerratedRuneSword.class, DenorScythe.class, ExorcistMaul.class,
			LifeCutter.class, MorningStar.class, SouthPointSword.class, StaffofMyriadThings.class };
	private static final Class<?>[] T5 = { Break.class, DeepseaKnightAnchor.class, DoomsdayScepter.class,
			DoorPlank.class, NailingSpear.class };
	//unique legendary weapons: in the library only, never dropped
	private static final Class<?>[] LEGEND = { ClearSword.class, KingAxe.class, MoonDao.class, RiceSword.class,
			SaiPlus.class };

	@Override
	public String id(){
		return "magicling_weapons_b";
	}

	@Override
	public Image icon(){
		return new ItemSprite(WeaponsBSheet.LANCE);
	}

	private static void row(LibraryCatalog.Section s, Class<?>[] classes){
		for (int i = 0; i < classes.length; i += 4){
			s.rowArr(java.util.Arrays.copyOfRange(classes, i, Math.min(classes.length, i + 4)));
		}
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		String[] keys = { "sec_t2", "sec_t3", "sec_t4", "sec_t5", "sec_legend" };
		Class<?>[][] all = { T2, T3, T4, T5, LEGEND };
		for (int i = 0; i < keys.length; i++){
			LibraryCatalog.Section s = new LibraryCatalog.Section(keys[i]);
			row(s, all[i]);
			out.add(s);
		}
		out.add(new LibraryCatalog.Section("sec_enchants")
				.row(LibraryCatalog.enchanted(ExplosionX.class, false)));
		return out;
	}

	@SuppressWarnings("unchecked")
	private static void loot(ArrayList<Loot> out, Generator.Category cat, Class<?>[] classes){
		for (Class<?> c : classes){
			out.add(new Loot(cat, (Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>) c));
		}
	}

	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		loot(out, Generator.Category.WEP_T2, T2);
		loot(out, Generator.Category.WEP_T3, T3);
		loot(out, Generator.Category.WEP_T4, T4);
		loot(out, Generator.Category.WEP_T5, T5);
		return out;
	}

	@Override
	public ArrayList<Magic> magic(){
		ArrayList<Magic> out = new ArrayList<>();
		out.add(new Magic(ExplosionX.class, Magic.UNCOMMON));
		return out;
	}
}
