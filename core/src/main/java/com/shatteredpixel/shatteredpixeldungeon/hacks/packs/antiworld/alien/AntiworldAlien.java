// SPDX-License-Identifier: GPL-3.0-or-later
// Adapted from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class AntiworldAlien extends ContentPack {

	public static final String ID="antiworld_alien";
	public static final String SPRITES="sprites/packs/antiworld_alien/";
	public static final String ENV="environment/packs/antiworld_alien/";
	public static final int SHELF=Terrain.ALIEN_SHELF;
	@Override public String id(){return ID;}
	@Override public Image icon(){return new Image(SPRITES+"alien_rolling.png",0,0,16,16);}
	@Override public ArrayList<LibraryCatalog.Section> sections(){return new ArrayList<>(Arrays.asList(new LibraryCatalog.Section("sec_saucer").rowOf(SaucerPlants.Cosmo.Seed.class,SaucerPlants.Light.Seed.class)));}
	@Override public ArrayList<Class<? extends Mob>> mobs(){
		return new ArrayList<>(Arrays.asList(AlienMobs.Rolling.class, AlienMobs.Linear.class,
				AlienMobs.Aimed.class, AlienMobs.Scatter.class, AlienMobs.Guardian.class, SaucerMobs.Crawler.class, SaucerMobs.Jumper.class,
				SaucerMobs.Spitter.class,SaucerMobs.Builder.class,SaucerMobs.Vendor.class,SaucerMobs.Commander.class,
				com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor.ReactorMobs.ThirdArm.class,com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor.ReactorMobs.Atomic.class,com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor.ReactorMobs.Temporal.class,com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor.ReactorMobs.SlimedSkeleton.class,com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor.ReactorMobs.Survivor.class));
	}
	@Override public ArrayList<Branch> branches(){return new ArrayList<>(Arrays.asList(new AlienBranch(),new SaucerBranch(),new com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor.ReactorBranch()));}
}
