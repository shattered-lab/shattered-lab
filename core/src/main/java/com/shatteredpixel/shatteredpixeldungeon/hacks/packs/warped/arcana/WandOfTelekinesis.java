/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * WandOfTelekinesis: from Warped Pixel Dungeon (GabriWar, GPLv3).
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
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class WandOfTelekinesis extends Wand {

	{
		image = ArcanaSheet.WAND_TELEKINESIS;

		collisionProperties = Ballistica.STOP_SOLID;
	}

	@Override
	public String statsDesc() {
		return Messages.get(this, "stats_desc", 4 + (levelKnown ? buffedLvl() : 0));
	}

	@Override
	public void onZap(Ballistica bolt) {

		boolean mapUpdated = false;
		int maxDistance = buffedLvl() + 4;
		int dist = Math.min(bolt.dist, maxDistance);

		Heap heap = null;

		for (int i = 1; i <= dist; i++) {
			int c = bolt.path.get(i);

			Char ch = Actor.findChar(c);
			if (ch != null) {
				if (i < dist) {
					int next = bolt.path.get(i + 1);
					if ((Dungeon.level.passable[next] || Dungeon.level.avoid[next])
							&& Actor.findChar(next) == null) {

						Actor.add(new Pushing(ch, ch.pos, next));
						ch.pos = next;
						if (ch instanceof Mob) {
							Dungeon.level.occupyCell(ch);
						}
					} else {
						ch.damage(maxDistance - 1 - i, this);
					}
				} else {
					ch.damage(maxDistance - 1 - i, this);
				}
				wandProc(ch, chargesPerCast());
			}

			if (heap == null) {
				heap = Dungeon.level.heaps.get(c);
				if (heap != null) {
					switch (heap.type) {
						case HEAP:
							Item item = heap.pickUp();
							if (item.doPickUp(curUser)) {
								GLog.i(Messages.get(this, "pickup", item.name()));
							} else {
								Dungeon.level.drop(item, curUser.pos).sprite.drop();
							}
							break;
						case CHEST:
							//opening a chest from across the room
							heap.type = Heap.Type.HEAP;
							heap.sprite.link();
							heap.sprite.drop();
							break;
						default:
					}
				}
			}

			int before = Dungeon.level.map[c];
			Dungeon.level.pressCell(c);

			if (before == Terrain.OPEN_DOOR && Actor.findChar(c) == null) {
				Dungeon.level.set(c, Terrain.DOOR);
				GameScene.updateMap(c);
			} else if (Dungeon.level.water[c]) {
				GameScene.ripple(c);
			}

			if (!mapUpdated && Dungeon.level.map[c] != before) {
				mapUpdated = true;
			}
		}

		if (mapUpdated) {
			Dungeon.observe();
		}
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.FORCE, curUser.sprite, bolt.collisionPos, callback);
		SpatialSound.play(Assets.Sounds.ZAP, curUser);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		//no on-hit effect
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(0x88CCFF);
		particle.am = 0.6f;
		particle.setLifespan(0.8f);
		particle.acc.set(10, -10);
		particle.setSize(0.5f, 2f);
		particle.shuffleXY(1f);
	}
}
