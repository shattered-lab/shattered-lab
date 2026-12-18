// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.shadow;

import com.shatteredpixel.shatteredpixeldungeon.sprites.RipperSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ScorpioSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpawnerSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SuccubusSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.PointF;

/** Antiworld atlases keep the original frame layout of their native sprites. */
public final class ShadowSprites {
	private static final String DIR = "sprites/packs/antiworld_regions/shadow/";
	private static final String BOLT = "effects/packs/antiworld_regions/shadow/shadow_charge.png";
	private ShadowSprites(){}

	public static class Incubus extends SuccubusSprite {
		private final Animation cast;
		public Incubus(){
			texture(DIR + "incubus.png");
			cast = attack.clone();
			play(idle, true);
		}
		public void castAt(int cell){
			turnTo(ch.pos, cell);
			play(cast);
		}
		@Override
		public synchronized void onComplete(Animation anim){
			if (anim == cast) idle();
			else super.onComplete(anim);
		}
	}

	public static class Scorpio extends ScorpioSprite {
		private int target;
		public Scorpio(){
			texture(DIR + "shadow_scorpio.png");
			play(idle, true);
		}
		@Override
		public void attack(int cell){
			target = cell;
			zap(cell);
		}
		@Override
		public synchronized void onComplete(Animation anim){
			if (anim != zap){
				super.onComplete(anim);
				return;
			}
			idle();
			if (parent == null){
				ch.onAttackComplete();
				return;
			}
			Image bolt = new Image(BOLT);
			PointF from = center(), to = DungeonTilemap.raisedTileCenterToWorld(target);
			float duration = Math.max(0.04f, PointF.distance(from, to) / 240f);
			bolt.point(new PointF(from.x - bolt.width()/2, from.y - bolt.height()/2));
			parent.add(bolt);
			PosTweener travel = new PosTweener(bolt,
					new PointF(to.x - bolt.width()/2, to.y - bolt.height()/2), duration);
			travel.listener = tweener -> {
				bolt.killAndErase();
				ch.onAttackComplete();
			};
			parent.add(travel);
		}
	}

	public static class Ripper extends RipperSprite {
		public Ripper(){
			texture(DIR + "shadow_ripper.png");
			play(idle, true);
		}
	}

	public static class Spawner extends SpawnerSprite {
		public Spawner(){
			texture(DIR + "shadow_spawner.png");
			play(idle, true);
		}
	}
}
