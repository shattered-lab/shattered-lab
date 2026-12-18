/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * WandOfBlink: from Warped Pixel Dungeon (GabriWar, GPLv3).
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
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.watabou.noosa.tweeners.AlphaTweener;

public class WandOfBlink extends Wand {

	{
		image = ArcanaSheet.WAND_BLINK;

		collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
	}

	@Override
	public String statsDesc() {
		return Messages.get(this, "stats_desc", 4 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public void onZap(Ballistica bolt) {

		int maxDist = buffedLvl() + 4;
		int cell;

		if (bolt.dist > maxDist) {
			cell = bolt.path.get(maxDist);
		} else if (Actor.findChar(bolt.collisionPos) != null && bolt.dist > 1) {
			cell = bolt.path.get(bolt.dist - 1);
		} else {
			cell = bolt.collisionPos;
		}

		//a bolt stopped on its own first cell has nowhere to back off to
		if (Actor.findChar(cell) != null && bolt.dist > 0) {
			cell = bolt.path.get(Math.min(bolt.dist - 1, maxDist));
		}

		//fx() hid the hero's sprite; show it again
		curUser.sprite.visible = true;

		curUser.sprite.interruptMotion();
		curUser.move(cell);
		curUser.sprite.place(cell);

		if (curUser.invisible == 0) {
			curUser.sprite.alpha(0);
			curUser.sprite.parent.add(new AlphaTweener(curUser.sprite, 1, 0.4f));
		}

		curUser.sprite.emitter().start(Speck.factory(Speck.LIGHT), 0.2f, 3);
		SpatialSound.play(Assets.Sounds.TELEPORT, curUser);

		Dungeon.level.occupyCell(curUser);
		Dungeon.observe();

		wandProc(curUser, chargesPerCast());
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		curUser.sprite.visible = false;
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.BEACON, curUser.sprite, bolt.collisionPos, callback);
		SpatialSound.play(Assets.Sounds.ZAP, curUser);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		//no on-hit effect
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(0xFFFFFF);
		particle.am = 0.5f;
		particle.setLifespan(0.6f);
		particle.setSize(1f, 2f);
		particle.shuffleXY(0.5f);
	}
}
