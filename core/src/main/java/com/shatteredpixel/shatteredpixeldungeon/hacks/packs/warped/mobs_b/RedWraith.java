/*
 * Shattered Lab, content pack "Warped: monsters II".
 * RedWraith: ported from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.watabou.utils.Random;

//a wraith that scares and dizzies what it touches
public class RedWraith extends Wraith {

	{
		spriteClass = BSprites.RedWraith.class;

		HP = HT = 1;

		flying = true;

		loot = Dewdrop.class;
		lootChance = 0.5f;

		immunities.add( Grim.class );
		immunities.add( ToxicGas.class );
		immunities.add( Amok.class );
		immunities.add( Terror.class );
		immunities.add( Vertigo.class );
		immunities.add( Burning.class );
		immunities.add( Paralysis.class );
		immunities.add( Roots.class );
		immunities.add( Frost.class );
		immunities.add( Sleep.class );
		immunities.add( Charm.class );
	}

	public RedWraith() {
		super();
		adjustStats( Math.max( 1, Dungeon.scalingDepth() ) );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 3 + level );
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + level;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (Random.Int( 4 ) == 0) {
			Buff.affect( enemy, Vertigo.class, Vertigo.DURATION );
			Buff.affect( enemy, Terror.class, Terror.DURATION ).object = enemy.id();
		}
		return damage;
	}

	@Override
	public void adjustStats( int level ) {
		this.level = level;
		HP = HT = 1 + level;
		EXP = 1 + level;
		defenseSkill = attackSkill( null ) * 5;
		enemySeen = true;
	}
}
