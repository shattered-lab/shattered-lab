/*
 * Shattered Lab, content pack "Warped: monsters I".
 * Larva: from Warped Pixel Dungeon (GabriWar, GPLv3) and Unleashed Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class Larva extends Mob {

	{
		spriteClass = MobsASprites.LarvaSprite.class;

		HP = HT = 25;
		defenseSkill = 20;

		EXP = 0;
		state = HUNTING;

		properties.add( Property.DEMONIC );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 15, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}
}
