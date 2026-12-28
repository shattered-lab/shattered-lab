// From Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged and Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.*;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
import java.util.Arrays;

public class RearrangedLabs extends ContentPack {
	static final String DIR = "sprites/packs/rearranged_labs/";
	static final PackSheet SHEET = PackSheet.register(38,"sprites/packs/rearranged_labs.png",256,16);
	static final int PAGE = SHEET.base+2;
	static {
		SHEET.size(PAGE,10,11);
		SHEET.size(SHEET.base,16,16);
		SHEET.size(SHEET.base+1,15,16);
	}

	public String id(){ return "rearranged_labs"; }
	public Image icon(){ return new Image(DIR+"rebel.png",0,0,16,16); }
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		//with the firearms pack on, these tier 6 guns stand in its room among the other guns (RearrangedGuns)
		if (!Packs.enabled(Packs.byId("rearranged_alchemy")) && !LibraryCatalog.packOn("rearranged_guns"))
			out.add(new LibraryCatalog.Section("sec_labs").rowOf(HG_T6.class,SR_T6.class));
		return out;
	}

	@Override
	public java.util.List<Class<? extends Trap>> libraryTraps(){
		return Arrays.asList(ParalysisTrap.class, InfernoTrap.class);
	}

	public ArrayList<Branch> branches(){
		ArrayList<Branch> out = new ArrayList<>();
		out.add(new LabsBranch());
		return out;
	}

	public ArrayList<Class<? extends Mob>> mobs(){
		return new ArrayList<>(Arrays.asList(Soldier.class,SWAT.class,Researcher.class,Medic.class,
				Suppression.class,Tank.class,Rebel.class));
	}

	public ArrayList<Spawn> spawns(){
		ArrayList<Spawn> out = new ArrayList<>();
		out.add(new Spawn(Soldier.class,24,24,0.025f));
		return out;
	}

	static Drops drops(){ return Buff.affect(Party.keeper(),Drops.class); }

	public static class Drops extends Buff {
		int weapons, potions;
		{ revivePersists = true; }
		public void storeInBundle(Bundle b){
			super.storeInBundle(b);
			b.put("weapons",weapons);
			b.put("potions",potions);
		}
		public void restoreFromBundle(Bundle b){
			super.restoreFromBundle(b);
			weapons = b.getInt("weapons");
			potions = b.getInt("potions");
		}
	}
}
