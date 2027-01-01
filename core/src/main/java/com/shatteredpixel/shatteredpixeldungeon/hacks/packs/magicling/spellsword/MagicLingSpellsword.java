/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * The pack: the spell swordswoman. Her sword and blades are hers alone; the sword itself is also a weapon of the pack "Magic Ling: weapons I".
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MagicLingSpellsword extends ContentPack {

	@Override
	public String id(){ return "magicling_spellsword"; }

	@Override
	public Image icon(){ return new ItemSprite( SpellSheet.SWORD_SAINT, null ); }

	//class items, never dropped at random
	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_class" ).rowOf( MagicFlyBlade.class, HuntingFlyBlade.class, AutoFlyBlade.class, SpellSwordArmor.class ) );
		return out;
	}

	@Override
	public List<Recipe> recipes(){
		return Arrays.<Recipe>asList( new AutoFlyBlade.Recipe(), new HuntingFlyBlade.Recipe() );
	}

	@Override
	public ArrayList<PackClass> heroClasses(){
		ArrayList<PackClass> out = new ArrayList<>();
		out.add( new SpellswordClass( this ) );
		return out;
	}
}
