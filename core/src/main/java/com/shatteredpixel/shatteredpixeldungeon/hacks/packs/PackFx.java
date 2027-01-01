/*
 * Shattered Lab: pictures of packs for everyone in a shared game. A pack shows something with PackFx.show, and the
 * other devices get the same few numbers and show it too. Only for display.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetEvents;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.BzmdrFx;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.BzmdrScenes;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.BzmdrSprite;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.WarnCell;
import com.watabou.noosa.Game;

public final class PackFx {

	private PackFx(){}

	public static final int WARNING = 1, BZMDR = 2, BZMDR_SPRITE = 3, BZMDR_SCENE = 4, SPELL = 5, CHRISTMAS = 6;

	/** Shows it here and for everyone else. */
	public static void show( int kind, float... data ){
		NetEvents.packFx( kind, data );
		play( kind, data );
	}

	/** Only for the others: the one who calls shows it in another way. */
	public static void send( int kind, float... data ){
		NetEvents.packFx( kind, data );
	}

	/** Shows what came from the host. */
	public static void received( int kind, float[] data ){
		if (data == null) return;
		for (float f : data) if (Float.isNaN( f ) || Float.isInfinite( f )) return;
		Game.runOnRenderThread( () -> {
			if (kind == BZMDR_SPRITE) BzmdrSprite.remote( data );
			else if (kind == BZMDR_SCENE) BzmdrScenes.remote( data );
			else play( kind, data );
		} );
	}

	private static void play( int kind, float[] data ){
		switch (kind){
			case WARNING: WarnCell.show( data ); break;
			case BZMDR: BzmdrFx.show( data ); break;
			case SPELL: com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword.SpellFx.show( data ); break;
			case CHRISTMAS: com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas.SnowFx.burst( data ); break;
		}
	}
}
