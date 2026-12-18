/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Svyatozar glory: a tier 3 sword that needs 4 more strength; each hit blesses the hero for 2 turns, and
 * its ability (Song of the Sky) makes a time bubble of 4 turns.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;

public class SvyatozarGlory extends MeleeWeapon {

	{
		image = ArmsSheet.SVYATOZAR_GLORY;
		tier = 3;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.85f;
	}

	@Override
	public int STRReq( int lvl ){
		return super.STRReq( lvl ) + 4;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ){
		if (attacker instanceof Hero) Buff.prolong( attacker, Bless.class, 2f );
		return super.proc( attacker, defender, damage );
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		beforeAbilityUsed( hero, null );
		Buff.affect( hero, Swiftthistle.TimeBubble.class ).reset( 4 );
		hero.sprite.operate( hero.pos );
		afterAbilityUsed( hero );
		hero.spendAndNext( 1f );
	}
}
