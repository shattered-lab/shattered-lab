/*
 * Shattered Lab, content pack "Warped: monsters I".
 * ClayGolem: from Warped Pixel Dungeon (GabriWar, GPLv3) and Unleashed Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;

public class ClayGolem extends Mob {

	{
		spriteClass = MobsASprites.ClayGolemSprite.class;

		HP = HT = 40;
		defenseSkill = 20;

		EXP = 8;
		maxLvl = 18;

		immunities.add( Terror.class );
		immunities.add( Sleep.class );
		//stand-in for Unleashed's mindless type
		immunities.add( ScrollOfPsionicBlast.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 18 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 15;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	public float attackDelay() {
		return 1.5f * super.attackDelay();
	}
}
