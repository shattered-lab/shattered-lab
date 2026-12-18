/*
 * Shattered Lab, content pack "Warped: monsters I".
 * ColdSpirit: from Warped Pixel Dungeon (GabriWar, GPLv3), ported there from Remixed Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;

public class ColdSpirit extends Mob {

	{
		spriteClass = MobsASprites.ColdSpiritSprite.class;

		HP = HT = 50;
		defenseSkill = 16;
		baseSpeed = 1.3f;
		flying = true;

		EXP = 8;
		maxLvl = 20;

		properties.add( Property.ICY );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 12, 15 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 22;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 22 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 4 ) == 0) {
			Freezing.affect( enemy.pos );
		}
		return damage;
	}
}
