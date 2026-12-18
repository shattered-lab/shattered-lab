// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's BlackjackKeeperSprite (tcpd/sprites/BlackjackKeeperSprite.kt): two 14x14 frames, and a coin that
// jumps out of his hand now and then.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.PixelParticle;

public class BlackjackKeeperSprite extends MobSprite {

	public static final String ASSET = "sprites/packs/toocruel_trials/blackjackkeeper.png";

	private PixelParticle coin;

	public BlackjackKeeperSprite(){
		super();
		texture(ASSET);
		TextureFilm film = new TextureFilm(texture, 14, 14);

		idle = new Animation(10, true);
		idle.frames(film, 1, 1, 1, 1, 1, 0, 0, 0, 0);

		die = new Animation(20, false);
		die.frames(film, 0);

		run = idle.clone();
		attack = idle.clone();

		idle();
	}

	@Override
	public void onComplete(Animation anim){
		super.onComplete(anim);
		if (visible && anim == idle && parent != null){
			if (coin == null){
				coin = new PixelParticle();
				parent.add(coin);
			}
			coin.reset(x + (flipHorizontal ? 0 : 13), y + 7, 0x800000, 1, 0.5f);
			coin.speed.y = -40;
			coin.acc.y = +160;
		}
	}
}
