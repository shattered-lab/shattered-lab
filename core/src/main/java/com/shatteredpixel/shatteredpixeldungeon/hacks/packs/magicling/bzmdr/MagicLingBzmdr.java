/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/** One boss with his own hall behind the gate of the boss arenas (room 35). */
public class MagicLingBzmdr extends ContentPack {

	@Override
	public String id(){ return "magicling_bzmdr"; }

	@Override
	public Image icon(){ return new Image( BzmdrSprite.TEXTURE, 13, 9, 16, 16 ); }

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){ return new ArrayList<>(); }

	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( BZMDR.class );
		return out;
	}
}
