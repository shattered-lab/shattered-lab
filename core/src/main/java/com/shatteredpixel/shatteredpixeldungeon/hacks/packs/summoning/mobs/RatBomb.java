/*
 * Shattered Lab, content pack "Summoning: monsters".
 * RatBomb: from Summoning Pixel Dungeon (TrashboxBobylev, GPLv3), rewritten for 4.0.2.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.mobs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//The exploding mouse's flashbang: an ordinary bomb that also blinds and cripples the hero's allies near it
//and flashes the screen. It is thrown only by the mouse and cannot be picked up.
public class RatBomb extends Bomb {

	{
		image = ItemSpriteSheet.FLASHBANG;
	}

	//lights the fuse of a bomb the mouse has thrown to the cell
	public void lightAt( int cell ) {
		Heap heap = Dungeon.level.drop( this, cell );
		if (heap != null && heap.sprite != null && !heap.isEmpty()) {
			heap.sprite.drop( cell );
		}
		Actor.addDelayed( fuse = createFuse().ignite( this ), 2 );
	}

	@Override
	public void explode( int cell ) {
		super.explode( cell );
		for (Char ch : Actor.chars().toArray( new Char[0] )) {
			if (ch.fieldOfView != null && ch.fieldOfView[cell]) {
				int power = 25 - 8 * Dungeon.level.distance( ch.pos, cell );
				if (power > 0 && ch instanceof Mob && !(ch instanceof ExplodingTNT)
						&& ch.alignment != Char.Alignment.ENEMY) {
					Buff.prolong( ch, Blindness.class, power );
					Buff.prolong( ch, Cripple.class, power );
					((Mob) ch).clearEnemy();
					((Mob) ch).state = ((Mob) ch).WANDERING;
				}
				if (Party.isHero(ch)) {
					GameScene.flash( 0xFFFFFF );
				}
			}
		}
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		return false;
	}
}
