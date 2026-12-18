/*
 * Shattered Lab, content pack "Warped: monsters I".
 * LostSoul: from Warped Pixel Dungeon (GabriWar, GPLv3) and Unleashed Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.watabou.utils.Random;

//A burning undead: fire feeds it, cold tears it apart, and standing in water when the cold hits is worse
public class LostSoul extends Mob {

	{
		spriteClass = MobsASprites.LostSoulSprite.class;

		HP = HT = 100;
		defenseSkill = 32;
		baseSpeed = 2f;
		flying = true;

		EXP = 12;
		maxLvl = 32;

		properties.add( Property.UNDEAD );
		properties.add( Property.DEMONIC );
		properties.add( Property.FIERY );

		immunities.add( WandOfFireblast.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 22, 35 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 46;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 15 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 3 ) == 0) {
			Buff.affect( enemy, Burning.class ).reignite( enemy );
		}
		return damage;
	}

	@Override
	public boolean add( Buff buff ) {
		if (buff instanceof Burning) {
			//fire mends it rather than harming it
			if (HP < HT) {
				HP++;
				if (sprite != null) {
					sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
				}
			}
			return false;
		} else if (buff instanceof Frost || buff instanceof Chill) {
			if (Dungeon.level.water[pos]) {
				damage( Random.NormalIntRange( HT / 2, HT ), buff );
			} else {
				damage( Random.NormalIntRange( 1, HT * 2 / 3 ), buff );
			}
			return false;
		} else {
			return super.add( buff );
		}
	}
}
