/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * what the three lair kings share (F SkeletonKing, CrabKing, ThiefKing). A boss with a health bar; it yells
 * when it first sees the hero and when it dies, and on its lair its death opens the way out (LairLevel).
 * Port notes: the notice yells are Warped's (the coordinator's choice; the fork named the hero in them);
 * the yell comes once, as 4.0.2 bosses do, where the fork's could repeat.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public abstract class LairKing extends Mob {

	{
		properties.add( Property.BOSS );
	}

	private boolean yelled = false;

	//what the king drops, in the fork's order
	protected abstract void dropRewards();

	//the fork's boss gold: Random.Int(1900, 4000)
	protected void dropGold() {
		Dungeon.level.drop( new Gold( Random.Int( 1900, 4000 ) ), pos ).sprite.drop();
	}

	protected void drop( Item item ) {
		Dungeon.level.drop( item, pos ).sprite.drop();
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss( this );
		}
		if (!yelled) {
			yelled = true;
			yell( Messages.get( this, "notice" ) );
		}
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss( this );
		}
		super.damage( dmg, src );
	}

	@Override
	public void die( Object cause ) {
		GameScene.bossSlain();
		dropRewards();
		LairLevel.kingSlain();
		super.die( cause );
		yell( Messages.get( this, "die" ) );
	}

	private static final String YELLED = "yelled";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( YELLED, yelled );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		yelled = bundle.getBoolean( YELLED );
		BossHealthBar.assignBoss( this );
	}
}
