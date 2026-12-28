/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal.ColdMagicRat;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class RiceRat extends Mob implements Callback {

	private static final float TIME_TO_ZAP	= 3f;

	{
		spriteClass = RiceRatSprite.class;

		HP = HT = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor() ? 80 : 30;

		defenseSkill = 4;

		EXP = 5;
		maxLvl = 21;

		loot = Generator.Category.FOOD;
		lootChance = 0.6f;
	}

	@Override
	public int damageRoll() {
		return com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor()
				? Random.NormalIntRange(22, 26) : Random.NormalIntRange(12, 19);
	}

	@Override
	public int attackSkill( Char target ) {
		return 18;
	}

	@Override
	public int drRoll() {
		return 0;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
	}

	protected boolean doAttack( Char enemy ) {

		if (Dungeon.level.adjacent( pos, enemy.pos )) {

			return super.doAttack( enemy );

		} else {

			if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
				sprite.zap( enemy.pos );
				return false;
			} else {
				zap();
				return true;
			}
		}
	}

	private void zap() {
		spend( TIME_TO_ZAP );

		if(enemy != null && enemy.isAlive()){
			if (hit( this, enemy, true )) {

				int dmg = Random.NormalIntRange( 10, 12 );
				enemy.damage( dmg, new ColdMagicRat.DarkBolt() );

				if (Party.isHero(enemy) && !enemy.isAlive()) {
					Dungeon.fail( this );
					GLog.n( Messages.get(this, "frost_kill") );
				}
			} else {
				enemy.sprite.showStatus( CharSprite.NEUTRAL,  enemy.defenseVerb() );
			}
		}

	}

	public void onZapComplete() {
		zap();
		next();
	}

	@Override
	public void call() {
		next();
	}

}
