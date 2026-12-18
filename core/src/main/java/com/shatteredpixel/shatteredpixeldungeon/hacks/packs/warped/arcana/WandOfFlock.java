/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * WandOfFlock: from Warped Pixel Dungeon (GabriWar, GPLv3), art from Overgrown Pixel Dungeon via Warped.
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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

public class WandOfFlock extends Wand {

	{
		image = ArcanaSheet.WAND_FLOCK;

		collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
	}

	@Override
	public String statsDesc() {
		return Messages.get(this, "stats_desc", levelKnown ? Math.max(0, buffedLvl() + 2) : 2);
	}

	@Override
	public void onZap(Ballistica bolt) {

		int level = buffedLvl();
		int n = level + 2;
		float lifespan = level + 3;

		int cell = bolt.collisionPos;
		if (Actor.findChar(cell) != null && bolt.dist > 1) {
			cell = bolt.path.get(bolt.dist - 1);
		}

		//the flock spreads outward as far as it needs to
		boolean[] passable = BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null);
		for (Char ch : Actor.chars()) {
			passable[ch.pos] = false;
		}
		PathFinder.buildDistanceMap(cell, passable, n);

		int spawned = 0;
		for (int d = 0; d <= n && spawned < n; d++) {
			for (int c = 0; c < Dungeon.level.length() && spawned < n; c++) {
				if (PathFinder.distance[c] != d) continue;

				Sheep sheep = new Sheep();
				sheep.pos = c;
				GameScene.add(sheep);
				Dungeon.level.occupyCell(sheep);
				sheep.initialize(lifespan);

				CellEmitter.get(c).burst(Speck.factory(Speck.WOOL), 4);
				spawned++;
			}
		}

		wandProc(curUser, chargesPerCast());
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.WARD, curUser.sprite, bolt.collisionPos, callback);
		SpatialSound.play(Assets.Sounds.ZAP, curUser);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		//no on-hit effect
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(0xFFFFFF);
		particle.am = 0.8f;
		particle.setLifespan(0.8f);
		particle.setSize(1f, 2f);
		particle.shuffleXY(0.5f);
	}
}
