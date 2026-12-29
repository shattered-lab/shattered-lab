/*
 * Shattered Lab, content packs.
 * Says which mod an item, a monster, an enchantment or a trap comes from: the last line of its window.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public final class Origin {

	private Origin(){
	}

	//the text with a line about the mod below it. Everything the game itself has stays as it is
	public static String add( Object thing, String text ){
		String mod = thing == null || text == null ? null : mod(thing instanceof Class ? (Class<?>) thing : thing.getClass());
		return mod == null ? text : text + "\n\n" + Messages.get(Origin.class, "from", mod);
	}

	//the name of the mod the class was ported from, or null if it's one of the game's own
	public static String mod( Class<?> cls ){
		//things made on the spot from a class of a pack count as well
		String id = WndPacksSimple.mod(cls);
		return id == null ? null : WndPacksSimple.name(id);
	}
}
