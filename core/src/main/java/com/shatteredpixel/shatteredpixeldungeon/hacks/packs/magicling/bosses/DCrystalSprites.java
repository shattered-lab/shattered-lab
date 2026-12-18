// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class DCrystalSprites extends MobSprite {
	public DCrystalSprites() {
		super();

		texture("sprites/packs/magicling_bosses/DCrstal.png");

		TextureFilm frames = new TextureFilm(texture, 16, 16);

		idle = new Animation(1, false);
		idle.frames(frames, 0);

		run = idle.clone();

		attack = idle.clone();

		die = new Animation(1, false);
		die.frames(frames, 2);

		play(idle);
	}
}
