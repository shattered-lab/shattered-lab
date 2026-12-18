// SPDX-License-Identifier: GPL-3.0-or-later
// Ported from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.jasg;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class AntiworldJasg extends ContentPack {

	public static final String ID = "antiworld_jasg";
	public static final String SPRITES = "sprites/packs/antiworld_jasg/";
	public static final String ENV = "environment/packs/antiworld_jasg/";
	private static final PackSheet SHEET = PackSheet.register(65, SPRITES + "items.png", 256, 16);
	public static final int JACKET = SHEET.image(0,0), MAKER = SHEET.image(1,0), SNOWBALL = SHEET.image(2,0);

	@Override public String id(){ return ID; }
	@Override public Image icon(){ return playerIcon(); }
	public static Image playerIcon(){ return new Image(SPRITES + "jasg_jasg_player.png",0,0,18,18); }

	@Override public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>(Arrays.asList(new LibraryCatalog.Section("sec_equipment")
				.rowOf(WinterJacket.class, SnowballMaker.class)));
	}
	@Override public ArrayList<Class<? extends Mob>> mobs(){
		return new ArrayList<>(Arrays.asList(JasgMobs.Strongman.class,JasgMobs.Thrower.class,
				JasgMobs.AdvancedThrower.class,JasgMobs.Fort.class,JasgMobs.WoodFort.class,JasgMobs.Player.class));
	}
	@Override public ArrayList<Branch> branches(){ return new ArrayList<>(Arrays.asList(new JasgBranch())); }
}
