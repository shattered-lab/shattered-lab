/*
 * Shattered Lab, content pack "Warped: monsters II".
 * Mummy: ported from Warped Pixel Dungeon (GabriWar, GPLv3) (the Sand Temple's dead).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.watabou.utils.Random;

//its strength follows the depth it is made on; burns well
public class Mummy extends Mob {

	{
		spriteClass = BSprites.Mummy.class;

		properties.add( Property.UNDEAD );

		loot = Gold.class;
		lootChance = 0.25f;
	}

	private static int depth() {
		return Math.max( 1, Dungeon.depth );
	}

	public Mummy() {
		super();
		int d = depth();
		HP = HT = 10 + 6 * d;
		defenseSkill = 4 + d;
		EXP = 3 + d / 2;
		maxLvl = d + 8;
	}

	@Override
	public int damageRoll() {
		int d = depth();
		return Random.NormalIntRange( 1 + d / 2, 4 + d );
	}

	@Override
	public int attackSkill( Char target ) {
		return 9 + depth();
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, depth() / 2 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 4 ) == 0) Buff.prolong( enemy, Weakness.class, Weakness.DURATION / 2f );
		return damage;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (src instanceof Burning) dmg = Math.round( dmg * 1.5f );
		super.damage( dmg, src );
	}
}
