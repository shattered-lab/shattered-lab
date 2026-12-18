/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * GraveRat: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * A carrion rat: it heals when another creature it can see dies, and bursts into a rotten cloud when it dies.
 * The fork's rot gas is the game's corrosive gas here, and its grave meat drop is mystery meat.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GraveRat extends TombMob {

	{
		spriteClass = TombSprites.GraveRatSprite.class;

		HP = HT = 40;
		defenseSkill = 16;
		EXP = 8;
		maxLvl = 15;

		loot = MysteryMeat.class;
		lootChance = 0.16f;

		immunities.add( CorrosiveGas.class );
	}

	public static final int FEAST = 8;

	//the monsters of the level at its last turn (not saved: after a load it starts watching again)
	private final ArrayList<Mob> lastMobs = new ArrayList<>();

	@Override
	protected boolean act() {
		for (Mob m : lastMobs){
			if (m == this || Dungeon.level.mobs.contains( m )) continue;
			if (Dungeon.level.distance( pos, m.pos ) <= viewDistance){
				feast();
				break;
			}
		}
		lastMobs.clear();
		lastMobs.addAll( Dungeon.level.mobs );
		return super.act();
	}

	public void feast(){
		HP = Math.min( HP + FEAST, HT );
		if (sprite != null && sprite.visible){
			sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( FEAST ), FloatingText.HEALING );
		}
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		GameScene.add( Blob.seed( pos, 350, CorrosiveGas.class ).setStrength( 4 ) );
	}

	@Override
	public int attackSkill( Char target ) {
		return 16;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 19 );
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 6 );
	}
}
