// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class MolotovHuntsmanSprite extends MobSprite {
	public static class BossMolotovHuntsmanSprite extends MolotovHuntsmanSprite {
		public BossMolotovHuntsmanSprite() {
			texture("sprites/packs/magicling_bosses/huntsman.png");
			TextureFilm var1 = new TextureFilm(this.texture, 16, 16);
			this.idle = new Animation(2, true);
			this.idle.frames(var1, 0, 0, 0, 1, 0, 0, 1, 1);
			this.run = new Animation(12, true);
			this.run.frames(var1, 2, 3, 4, 5, 6);
			this.attack = new Animation(12, false);
			this.attack.frames(var1, 11, 12, 13, 14);
			this.die = new Animation(12, false);
			this.die.frames(var1, 7, 8, 9, 10);
			this.play(this.idle);
		}
	}

	public MolotovHuntsmanSprite() {
		this.texture("sprites/packs/magicling_bosses/huntsman.png");
		TextureFilm var1 = new TextureFilm(this.texture, 16, 16);
		this.idle = new Animation(2, true);
		this.idle.frames(var1, 0, 0, 0, 1, 0, 0, 1, 1);
		this.run = new Animation(12, true);
		this.run.frames(var1, 2, 3, 4, 5, 6);
		this.attack = new Animation(12, false);
		this.attack.frames(var1, 11, 12, 13, 14);
		this.die = new Animation(12, false);
		this.die.frames(var1, 7, 8, 9, 10);
		this.play(this.idle);
	}

	public void attack(int var1) {
		if (!Dungeon.level.adjacent(var1, this.ch.pos)) {
			((MissileSprite) this.parent.recycle(MissileSprite.class))
			    .reset(
			        this.ch.pos, var1, new com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb(), new Callback() {
				        public void call() {
					        MolotovHuntsmanSprite.this.ch.onAttackComplete();
				        }
			        });
			this.play(this.attack);
			this.turnTo(this.ch.pos, var1);
		} else {
			super.attack(var1);
		}
	}
}
