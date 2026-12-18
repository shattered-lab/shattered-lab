/*
 * Shattered Lab, content pack "Warped: monsters I".
 * GreyRat: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_a;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;

public class GreyRat extends Mob {

	{
		spriteClass = MobsASprites.GreyRatSprite.class;

		HP = HT = 9 + (Dungeon.depth * Random.NormalIntRange( 1, 3 ));
		defenseSkill = 3 + Math.round( Dungeon.depth / 2f );

		EXP = 2;
		maxLvl = 12;

		loot = MysteryMeat.class;
		lootChance = 0.05f / 4f;

		immunities.add( Amok.class );
		immunities.add( Sleep.class );
		immunities.add( Terror.class );
		immunities.add( Burning.class );
		immunities.add( Vertigo.class );
		immunities.add( Poison.class );
		immunities.add( StenchGas.class );
		resistances.add( ToxicGas.class );
		resistances.add( Grim.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 5 + Dungeon.depth );
	}

	@Override
	public int attackSkill( Char target ) {
		return 5 + Dungeon.depth;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}
}
