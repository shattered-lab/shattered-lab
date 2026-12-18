/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * NecroPioneer: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), the rare leader of the undead scouts.
 * Very fast. After each strike it leaps up to 2 cells back and throws a bone knife that makes the target
 * bleed hard and limp. The fork's bone knife item is not ported: it drops a throwing knife instead.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class NecroPioneer extends TombMob implements TombMob.Necro {

	{
		spriteClass = TombSprites.NecroPioneerSprite.class;

		HP = HT = 55;
		defenseSkill = 22;
		EXP = 12;
		maxLvl = 25;

		properties.add( Property.UNDEAD );
	}

	//as in the fork: always twice as fast, whatever slows or hastens it
	@Override
	public float speed() {
		return 2f;
	}

	@Override
	public int attackSkill( Char target ) {
		return 22;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 26 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (enemy == null || !enemy.isAlive() || enemy != this.enemy) return damage;

		//leap back, away from the target
		int w = Dungeon.level.width();
		int stepX = Integer.compare( pos % w, enemy.pos % w );
		int stepY = Integer.compare( pos / w, enemy.pos / w );
		int to = pos;
		for (int i = 0; i < 2; i++){
			int next = to + stepX + stepY * w;
			if (!Dungeon.level.insideMap( next ) || !Dungeon.level.passable[next] || Actor.findChar( next ) != null) break;
			to = next;
		}
		if (to != pos){
			ScrollOfTeleportation.appear( this, to );
			Dungeon.level.updateFieldOfView( this, fieldOfView );
		}

		//and throw a bone knife
		final Char target = enemy;
		if (sprite != null && sprite.parent != null && (sprite.visible || target.sprite.visible)){
			sprite.zap( target.pos );
			((MissileSprite)sprite.parent.recycle( MissileSprite.class )).reset( sprite, target.pos, new ThrowingKnife(), new Callback() {
				@Override
				public void call() {
					knife( target );
				}
			} );
		} else {
			knife( target );
		}
		return damage;
	}

	public static void knife( Char target ){
		if (target == null || !target.isAlive()) return;
		Buff.affect( target, Bleeding.class ).set( Random.NormalIntRange( 8, 20 ) );
		Buff.affect( target, Cripple.class, 4f );
	}

	//as in the fork, it always leaves its knife (the fork's bone knife; here a throwing knife)
	@Override
	public void die( Object cause ) {
		super.die( cause );
		Dungeon.level.drop( new ThrowingKnife().quantity( 1 ), pos ).sprite.drop();
	}
}
