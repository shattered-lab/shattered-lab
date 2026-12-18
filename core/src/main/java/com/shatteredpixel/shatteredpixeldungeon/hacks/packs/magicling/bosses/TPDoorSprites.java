// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class TPDoorSprites extends MobSprite {
	public TPDoorSprites() {
		super();

		texture("sprites/packs/magicling_bosses/TPDoor.png");

		TextureFilm frames = new TextureFilm(texture, 16, 16);

		idle = new Animation(6, true);
		idle.frames(frames, 0, 1, 2);

		run = idle.clone();

		attack = idle.clone();

		die = new Animation(7, false);
		die.frames(frames, 1, 2);

		play(idle);
	}
}
