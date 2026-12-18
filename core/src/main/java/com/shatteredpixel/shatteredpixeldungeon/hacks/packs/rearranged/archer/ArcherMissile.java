/*
 * Shattered Lab, content pack "Re-ARranged: Archer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * ArcherMissile: a projectile that exists for one throw only (the fork's DisposableMissileWeapon):
 * throwing it never splits a stack off it, it flies itself. Its second cast leaves the hero's backpack
 * alone and spends the turns it is given, so a juggler can throw several at once.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.watabou.utils.Callback;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public abstract class ArcherMissile extends MissileWeapon {

	@Override
	public Item split(int amount) {
		return this;
	}

	//how much faster than a thrown item the missile flies
	public float flightSpeed() {
		return 3f;
	}

	//throws at dst: detach takes the missile from the backpack first, turnsUse is the time the throw takes,
	//callback runs after the missile landed
	public void cast( final Hero user, final int dst, final boolean detach, final float turnsUse, final Callback callback ) {
		launch(this, user, dst, detach, turnsUse, callback);
	}

	//the same for any thrown weapon (a juggler throws darts and knives too)
	public static void launch( final MissileWeapon wep, final Hero user, final int dst, final boolean detach,
	                           final float turnsUse, final Callback callback ) {

		final int cell = wep.throwPos( user, dst );
		user.sprite.zap( cell );
		user.busy();

		wep.throwSound();

		final Char enemy = Actor.findChar( cell );
		QuickSlotButton.target(enemy);

		final boolean hold = SharpShooterBuff.holdsTurn(wep); //a burst shot leaves ending the turn to the burst
		Callback land = new Callback() {
			@Override
			public void call() {
				curUser = user;
				Item i = wep;
				if (detach) {
					i = wep.detach(user.belongings.backpack);
				}
				if (enemy == null && !hold) user.spend(turnsUse);
				if (i != null) onThrow(i, cell);
				if (!hold) { if (enemy == null) user.next(); else user.spendAndNext(turnsUse); }
				if (callback != null) callback.call();
			}
		};

		if (enemy != null) {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).reset(user.sprite, enemy.sprite, wep, land);
		} else {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).reset(user.sprite, cell, wep, land);
		}
		wep.updateQuickslot();
	}

	//Item.onThrow is protected and the item is not always one of ours
	private static void onThrow( Item item, int cell ) {
		try {
			Method m = Item.class.getDeclaredMethod("onThrow", int.class);
			m.setAccessible(true);
			m.invoke(item, cell);
		} catch (Exception e) {
			Throwable cause = e instanceof InvocationTargetException ? e.getCause() : e;
			if (cause instanceof RuntimeException) throw (RuntimeException) cause;
			throw new RuntimeException(cause);
		}
	}
}
