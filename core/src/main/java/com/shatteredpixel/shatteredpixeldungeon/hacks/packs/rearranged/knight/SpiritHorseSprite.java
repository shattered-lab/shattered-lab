/*
 * Shattered Lab, content pack "Re-ARranged: Knight".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The sprite of the horseman's spirit horse.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.knight;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class SpiritHorseSprite extends MobSprite {

	public SpiritHorseSprite(){
		super();

		texture(KnightSheet.HORSE);

		TextureFilm frames = new TextureFilm(texture, 17, 13);

		idle = new Animation(2, true);
		idle.frames(frames, 0, 0, 0, 0, 1);

		run = new Animation(15, true);
		run.frames(frames, 2, 3, 4, 5, 6, 7, 8, 9, 10);

		attack = idle.clone();

		die = new Animation(15, false);
		die.frames(frames, 11, 12, 13, 14, 14, 14);

		play(idle);
	}

	@Override
	public int blood(){
		return 0xFF00FFFF;
	}
}
