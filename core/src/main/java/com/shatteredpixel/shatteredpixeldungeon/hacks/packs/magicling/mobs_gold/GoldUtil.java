/*
 * Shattered Lab, content pack "Magic Ling: gold monsters".
 * GoldUtil: small helpers shared by the monsters of the pack.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_gold;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class GoldUtil {

	//restores HP up to the maximum, shows the numbers and returns how much was restored
	public static int heal( Char ch, int amount ){
		int gained = Math.max( 0, Math.min( amount, ch.HT - ch.HP ) );
		if (gained > 0){
			ch.HP += gained;
			if (ch.sprite != null && ch.sprite.visible){
				com.watabou.noosa.particles.Emitter emitter = ch.sprite.emitter();
				if (emitter != null) emitter.burst( Speck.factory( Speck.HEALING ), 1 );
				ch.sprite.showStatus( CharSprite.POSITIVE, "+%dHP", gained );
			}
		}
		return gained;
	}
}
