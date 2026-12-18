/*
 * Shattered Lab, content pack "Magic Ling: normal monsters".
 * FireGhost: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

//"Red Ghost": a fiery flier. Every hit sets its target alight.
public class FireGhost extends Mob {

	{
		spriteClass = NormalSprites.FireGhostSprite.class;

		HP = HT = 35;
		defenseSkill = 19;

		EXP = 6;
		maxLvl = 16;

		flying = true;

		loot = new PotionOfLiquidFlame();
		lootChance = 0.1f;

		properties.add( Property.FIERY );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		//the fork fixed the base damage of its hits at 6 before armor effects
		damage = super.attackProc( enemy, 6 );
		if (Dungeon.level.flamable[enemy.pos]) {
			GameScene.add( Blob.seed( enemy.pos, 1, Fire.class ) );
		}
		if (enemy.buff( Burning.class ) == null) {
			Buff.affect( enemy, Burning.class ).reignite( enemy );
		}
		return damage;
	}

	@Override
	public int attackSkill( Char target ) {
		return 18;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 6, 19 );
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange( 0, 2 );
	}
}
