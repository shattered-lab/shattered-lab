/*
 * Shattered Lab
 * Content pack "Warped: armor, magic & bags": armor, a weapon enchantment, bags and scrolls from
 * Warped Pixel Dungeon by GabriWar (GPLv3).
 *
 * Not ported: Afterimage (it works through hooks inside the fork's Armor class), Mirroring (the same
 * as the Mirrorimage glyph of Warped: enchantments & glyphs, and it needs the fork's effects),
 * Poison (the game's Venomous is the same), Osmose (needs the fork's mana), BuzzSaw, AresLeech,
 * NeptuneShock (need the chainsaw's fuel or relic charge), JupitersHorror (Horror again), CromLuck
 * (Luck again), LokisPoison (needs the fork's buff), KeyRing (keys are journal items here),
 * BuildersSatchel (the fork's crafting materials), ScrollOfMagicalInfusion (the game has this spell).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.armory.enchants.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarpedArmory extends ContentPack {

	@Override
	public String id(){
		return "warped_armory";
	}

	@Override
	public Image icon(){
		return new ItemSprite( ArmorySheet.MACHINE_ARMOR );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_armor" )
				.rowOf( LifeArmor.class, PerformerArmor.class, AsceticArmor.class, CeramicsArmor.class,
						FollowerArmor.class, SoldierArmor.class, BulletArmor.class, MachineArmor.class ) );
		//with the enchantments pack on, these stand in its room among the other Warped enchantments (WarpedMagic)
		if (!LibraryCatalog.packOn( "warped_magic" )){
			LibraryCatalog.Section e = new LibraryCatalog.Section( "sec_enchants" );
			e.row( LibraryCatalog.enchanted( Horror.class, false ), LibraryCatalog.enchanted( Slashing.class, false ),
					LibraryCatalog.enchanted( Nomnom.class, false ) );
			out.add( e );
		}
		out.add( new LibraryCatalog.Section( "sec_bags" ).rowOf( AnkhChain.class, FoodPouch.class ) );
		out.add( new LibraryCatalog.Section( "sec_scrolls" ).rowOf( ScrollOfMultiUpgrade.class, ScrollOfRegrowth.class ) );
		return out;
	}

	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		out.add( new Loot( Generator.Category.ARMOR, LifeArmor.class, 1f, 1 ) );
		out.add( new Loot( Generator.Category.ARMOR, PerformerArmor.class, 1f, 2 ) );
		out.add( new Loot( Generator.Category.ARMOR, AsceticArmor.class, 1f, 3 ) );
		out.add( new Loot( Generator.Category.ARMOR, CeramicsArmor.class, 1f, 3 ) );
		out.add( new Loot( Generator.Category.ARMOR, FollowerArmor.class, 1f, 3 ) );
		out.add( new Loot( Generator.Category.ARMOR, SoldierArmor.class, 1f, 4 ) );
		out.add( new Loot( Generator.Category.ARMOR, BulletArmor.class, 1f, 5 ) );
		out.add( new Loot( Generator.Category.ARMOR, MachineArmor.class, 1f, 5 ) );
		//bags and scrolls have no drop category here: they lie on floors, rarely
		out.add( Loot.anywhere( AnkhChain.class, 0.1f ) );
		out.add( Loot.anywhere( FoodPouch.class, 0.1f ) );
		out.add( Loot.anywhere( ScrollOfMultiUpgrade.class, 0.1f ) );
		out.add( Loot.anywhere( ScrollOfRegrowth.class, 0.2f ) );
		return out;
	}

	@Override
	public ArrayList<Magic> magic(){
		ArrayList<Magic> out = new ArrayList<>();
		out.add( new Magic( Horror.class, Magic.UNCOMMON ) );
		out.add( new Magic( Slashing.class, Magic.UNCOMMON ) );
		out.add( new Magic( Nomnom.class, Magic.RARE ) );
		return out;
	}
}
