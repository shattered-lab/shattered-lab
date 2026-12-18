/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Excalibur: a tier 5 greatsword with more damage that cannot be cursed and does no harm to dwarves (the
 * dwarf king, ghouls, monks, warlocks, golems). The blacksmith may offer it as his second weapon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;
import com.watabou.utils.Bundle;

public class Excalibur extends Greatsword {

	{
		image = ArmsSheet.EXCALIBUR;
		tier = 5;
	}

	public static boolean isDwarf( Char ch ){
		return ch instanceof DwarfKing || ch instanceof Ghoul || ch instanceof Monk || ch instanceof Warlock
				|| ch instanceof Golem || ch instanceof Blacksmith;
	}

	@Override
	public int min( int lvl ){
		return super.min( lvl ) + 3 + lvl;
	}

	@Override
	public int max( int lvl ){
		return super.max( lvl ) + 8 + 2 * lvl;
	}

	@Override
	public Weapon enchant( Weapon.Enchantment e ){
		return super.enchant( e != null && e.curse() ? null : e );
	}

	@Override
	public boolean doEquip( Hero hero ){
		cursed = false;
		return super.doEquip( hero );
	}

	@Override
	public Item random(){
		super.random();
		cursed = false;
		return this;
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		cursed = false;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		return isDwarf( defender ) ? 0 : super.proc( attacker, defender, damage );
	}
}
