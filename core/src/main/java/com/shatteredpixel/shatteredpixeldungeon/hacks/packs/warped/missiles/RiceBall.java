/*
 * Shattered Lab, content pack "Warped: thrown weapons".
 * RiceBall: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Sprouted Pixel Dungeon (dachhack).
 * Tier 1; thrown four times as fast, teleports an unhurt target away and puts it to sleep.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

public class RiceBall extends MissileWeapon {

	{
		image = MissileSheet.RICE_BALL;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.0f;

		bones = false;

		tier = 1;
		baseUses = 5;
	}

	@Override
	public int min(int lvl) {
		return 1;
	}

	@Override
	public int max(int lvl) {
		return 2 + lvl;
	}

	@Override
	public float delayFactor(Char owner) {
		return super.delayFactor(owner) * 0.25f;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//only lands on an unhurt target, and not on bosses, the immovable, the undead or constructs
		if (defender.HP == defender.HT
				&& !Char.hasProp(defender, Char.Property.BOSS)
				&& !Char.hasProp(defender, Char.Property.MINIBOSS)
				&& !Char.hasProp(defender, Char.Property.IMMOVABLE)
				&& !Char.hasProp(defender, Char.Property.UNDEAD)
				&& !Char.hasProp(defender, Char.Property.INORGANIC)) {
			Buff.affect(defender, Drowsy.class);
			defender.sprite.centerEmitter().start(Speck.factory(Speck.NOTE), 0.3f, 5);
			ScrollOfTeleportation.teleportChar(defender);
		}
		return super.proc(attacker, defender, damage);
	}
}
