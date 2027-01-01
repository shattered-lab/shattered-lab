/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * WormWhyHuman: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), the rare kin of the tomb worm.
 * A dried tomb mummy: very heavy armor that water softens, 0-7 for each step it takes in water, and it
 * shrugs off the magic the anti-magic glyph resists.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class WormWhyHuman extends TombMob {

	{
		spriteClass = TombSprites.MummySprite.class;

		HP = HT = 40;
		defenseSkill = 0;
		EXP = 8;
		maxLvl = 17;

		immunities.addAll( AntiMagic.RESISTS );
	}

	private int armor = 42;
	private int lost = 0;

	public int armor(){
		return Math.max( armor, 0 );
	}

	@Override
	public void move( int step, boolean travelling ) {
		super.move( step, travelling );
		if (Dungeon.level.water[pos] && !flying && armor > 0){
			int s = Math.min( armor, Random.NormalIntRange( 0, 7 ) );
			armor -= s;
			lost += s;
		}
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 9, 19 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, armor() );
	}

	@Override
	public String description() {
		return Messages.get( this, "desc", armor(), lost );
	}

	private static final String ARMOR = "drRoll";
	private static final String LOST = "trRoll";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ARMOR, armor );
		bundle.put( LOST, lost );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		armor = bundle.getInt( ARMOR );
		lost = bundle.getInt( LOST );
	}
}
