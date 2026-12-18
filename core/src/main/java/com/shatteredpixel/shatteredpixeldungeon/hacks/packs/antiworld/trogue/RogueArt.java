/* Shattered Lab. Antiworld Pixel Dungeon assets used with the author's permission. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackSheet;
public final class RogueArt {
	private RogueArt(){}
	public static final String DIR="sprites/packs/antiworld_tainted_rogue/";
	public static final String GHOST=DIR+"ghost.png", HERO=DIR+"material.png";
	private static final PackSheet SHEET=PackSheet.register(50,"sprites/packs/antiworld_tainted_rogue.png",256,16);
	private static int cell(int n){int i=SHEET.base+n;SHEET.size(i,16,16);return i;}
	public static final int FLESH=cell(0),LIQUEUR=cell(1),SHARD=cell(2),CLOTH=cell(3),YOUTH=cell(4);
}
