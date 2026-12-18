/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * WandOfTeleportation: from Warped Pixel Dungeon (GabriWar, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;

public class WandOfTeleportation extends Wand {

	{
		image = ArcanaSheet.WAND_TELEPORTATION;

		collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
	}

	@Override
	public void onZap(Ballistica bolt) {

		Char ch = Actor.findChar(bolt.collisionPos);

		if (ch == curUser) {
			ScrollOfTeleportation.teleportPreferringUnseen(curUser);
			wandProc(ch, chargesPerCast());

		} else if (ch != null && !(ch instanceof NPC)) {
			ScrollOfTeleportation.teleportChar(ch);
			wandProc(ch, chargesPerCast());

		} else {
			GLog.i(Messages.get(this, "nothing"));
		}
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.BEACON, curUser.sprite, bolt.collisionPos, callback);
		SpatialSound.play(Assets.Sounds.ZAP, curUser);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		int level = Math.max(0, buffedLvl());
		float procChance = (level + 1f) / (level + 5f) * procChanceMultiplier(attacker);
		if (Random.Float() < procChance && !(defender instanceof NPC)) {
			ScrollOfTeleportation.teleportChar(defender);
		}
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(0x44CCFF);
		particle.am = 0.5f;
		particle.setLifespan(0.6f);
		particle.setSize(1f, 2f);
		particle.shuffleXY(1f);
	}
}
