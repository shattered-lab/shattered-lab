// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.BreedingMachine;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.DinosaurMob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.RedLightBulb;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server.DwarvenHardReset;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server.DwarvenServer;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.server.ServerMobs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.shadow.ShadowMobs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class AntiworldRegions extends ContentPack {
	public static final String ID = "antiworld_regions";

	@Override public String id() { return ID; }
	@Override public Image icon() { return new ItemSprite(new IceShards()); }

	@Override
	public ArrayList<ModRule> rules() {
		return new ArrayList<>(Arrays.asList(new RegionRule()));
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		return new ArrayList<>(Arrays.asList(new LibraryCatalog.Section("sec_frozen").rowOf(IceShards.class),
				new LibraryCatalog.Section("sec_dinosaur").rowOf(RedLightBulb.class,com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.AmberMosquito.class,com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.FocusedFireWand.class,com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.dinosaur.Mutagen.class),
				new LibraryCatalog.Section("sec_gehenna").rowOf(GehennaItems.DemonMask.class),
				new LibraryCatalog.Section("sec_server").rowOf(DwarvenHardReset.class)));
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs() {
		return new ArrayList<>(Arrays.asList(ColdMobs.StiffGnoll.class, ColdMobs.FrozenSlime.class,
				ColdMobs.FrozenRat.class, ColdMobs.PetrifiedTrickster.class, ColdMobs.SteelCrab.class, IceGolem.class,
				DinosaurMob.Stegosaurus.class, DinosaurMob.Incubator.class, DinosaurMob.Hatchling.class,
				DinosaurMob.Tyrannosaurus.class, DinosaurMob.FossilTyrannosaurus.class,
				DinosaurMob.Egg.class, DinosaurMob.FreshEgg.class, BreedingMachine.class,
				BurntSkeleton.class, DM50.class, AngryThief.class, DevilberryMob.class, Harikoto.class,
				ShadowMobs.Incubus.class, ShadowMobs.ShadowScorpio.class, ShadowMobs.Ripper.class, ShadowMobs.Spawner.class,
				ServerMobs.Junior.class, ServerMobs.Robot.class, ServerMobs.Sysadmin.class,
				ServerMobs.BlueMonk.class, ServerMobs.BlueSenior.class, ServerMobs.Marvel.class,
				DwarvenServer.class, ServerMobs.TeamLead.class));
	}
}
