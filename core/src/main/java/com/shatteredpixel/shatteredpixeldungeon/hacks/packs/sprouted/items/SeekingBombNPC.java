/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F actors/mobs/npcs/SeekingBombNPC.java): a released seeking bomb. It has 1 HP and accuracy 99, picks a
 * random monster it can see, runs at it and explodes as a bomb when it hits; destroyed, it explodes too. Tap
 * it to swap places, as with the game's helpers.
 * Port note: as in the fork, its own blast destroys it, and that sets off a second blast on the same cell.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SeekingBombNPC extends NPC {

	protected static final float SPAWN_DELAY = 0.1f;

	{
		spriteClass = ItemSprites.SeekingBomb.class;
		state = HUNTING;
	}

	public static SeekingBombNPC spawnAt( int pos ) {
		return spawn( new SeekingBombNPC(), pos );
	}

	protected static <T extends SeekingBombNPC> T spawn( T b, int pos ) {
		b.pos = pos;
		b.state = b.HUNTING;
		GameScene.add( b, SPAWN_DELAY );
		return b;
	}

	@Override
	public int attackSkill( Char target ) {
		return 99;
	}

	//the blast: a bomb's on this cell
	protected void blast() {
		new Bomb().explode( pos );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		int dmg = super.attackProc( enemy, damage );
		blast();
		yell( Messages.get( this, "explode" ) );
		destroy();
		if (sprite != null) sprite.die();
		return dmg;
	}

	//F chooseEnemy: keeps its target while it lives, else a random monster it can see
	@Override
	protected Char chooseEnemy() {
		if (enemy == null || !enemy.isAlive()) {
			ArrayList<Mob> enemies = new ArrayList<>();
			for (Mob mob : Dungeon.level.mobs) {
				if (mob.alignment == Alignment.ENEMY && fieldOfView != null && fieldOfView[mob.pos]) {
					enemies.add( mob );
				}
			}
			enemy = enemies.isEmpty() ? null : Random.element( enemies );
		}
		return enemy;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public void die( Object cause ) {
		blast();
		super.die( cause );
	}
}
