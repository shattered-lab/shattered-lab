/*
 * Shattered Lab, content pack "Warped: monsters I".
 * IceDemon: from Warped Pixel Dungeon (GabriWar, GPLv3) and Unleashed Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;

public class IceDemon extends Mob {

	{
		spriteClass = MobsASprites.IceDemonSprite.class;

		HP = HT = 110;
		defenseSkill = 26;

		EXP = 12;
		maxLvl = 29;

		properties.add( Property.DEMONIC );
		properties.add( Property.ICY );

		resistances.add( Grim.class );
		resistances.add( ScrollOfPsionicBlast.class );
		immunities.add( Freezing.class );
		immunities.add( Terror.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 35 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 40;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 18 );
	}
}
