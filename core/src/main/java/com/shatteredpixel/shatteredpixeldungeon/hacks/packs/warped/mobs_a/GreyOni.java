/*
 * Shattered Lab, content pack "Warped: monsters I".
 * GreyOni: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class GreyOni extends Mob {

	{
		spriteClass = MobsASprites.GreyOniSprite.class;

		state = SLEEPING;
		HP = HT = 500;
		defenseSkill = 35;

		EXP = 22;

		properties.add( Property.MINIBOSS );

		immunities.add( Amok.class );
		immunities.add( Terror.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 55, 115 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 55;
	}

	@Override
	public float attackDelay() {
		return 1.5f;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 32 );
	}

	@Override
	public float spawningWeight() {
		return 0;
	}
}
