/*
 * Shattered Lab
 * Content pack "Warped: SPS guns": the minigun, the technology shotgun and the arm cannon that Warped Pixel
 * Dungeon by GabriWar (GPLv3) ported from SPS-PD by hmdzl001. They are guns of the Re-ARranged firearms
 * pack (rearranged.guns.Gun): same bullets, reload, modifications and Duelist ability.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.guns;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.BulletBelt;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns.BulletItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarpedGuns extends ContentPack {

	@Override
	public String id(){
		return "warped_guns";
	}

	@Override
	public Image icon(){
		return new ItemSprite(WarpedGunSheet.MINI_GUN);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_guns")
				.rowOf(MiniGun.class, ShootGun.class, MegaCannon.class));
		//their ammunition is the firearms pack's, shown here too for when that pack is off
		out.add(new LibraryCatalog.Section("sec_ammo")
				.rowOf(BulletItem.class, BulletBelt.class));
		return out;
	}

	//Warped sold them, one of each, in its town shop. Here they are rare tier 3 weapon drops: they need
	//only the strength of tier 1, but their shots hit like a tier 2-3 gun's
	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		out.add(new Loot(Generator.Category.WEP_T3, MiniGun.class, 0.3f, 3));
		out.add(new Loot(Generator.Category.WEP_T3, ShootGun.class, 0.3f, 3));
		out.add(new Loot(Generator.Category.WEP_T3, MegaCannon.class, 0.3f, 3));
		//their bullets drop with the firearms pack; with that pack off, this one drops a few itself
		ContentPack firearms = Packs.byId("rearranged_guns");
		if (firearms == null || !Packs.enabled(firearms)) {
			out.add(Loot.anywhere(BulletBelt.class, 0.5f));
			out.add(Loot.anywhere(BulletItem.class, 0.3f));
		}
		return out;
	}
}
