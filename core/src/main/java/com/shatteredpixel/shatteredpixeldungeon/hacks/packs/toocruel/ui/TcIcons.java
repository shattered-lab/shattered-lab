// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's tag and trophy icons (tcpd/TCPDIcons.kt, interfaces/icons_TCPD.png), cut into
// sprites/packs/toocruel_trials/ui_icons.png: trophies in the top row, tag icons below, then the small token.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.ui;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;

public final class TcIcons {

	private TcIcons(){}

	public static final String ASSET = "sprites/packs/toocruel_trials/ui_icons.png";

	//x, y, w, h in ASSET
	public static final int[] CHALLENGE_DULL      = {0, 0, 14, 12};
	public static final int[] CHALLENGE_GOLD      = {14, 0, 14, 12};
	public static final int[] CHALLENGE_GOLD_BLOOD = {28, 0, 14, 12};
	public static final int[] CHALLENGE_GOLD_OOZE = {42, 0, 14, 12};
	public static final int[] RAT                 = {0, 12, 16, 16};
	public static final int[] MAP                 = {16, 12, 16, 16};
	public static final int[] MIMIC               = {32, 12, 16, 16};
	public static final int[] CHEST               = {48, 12, 16, 16};
	public static final int[] STAR                = {64, 12, 16, 16};
	public static final int[] TOKENS              = {80, 12, 16, 16};
	public static final int[] CAKE                = {96, 12, 16, 16};
	public static final int[] UP_DOWN_ARROWS      = {112, 12, 16, 16};
	public static final int[] DWARF_KING          = {0, 28, 16, 16};
	//the small Blackjack token (TCPDIcons.BLACKJACK_TOKEN), for the token buff
	public static final int[] TOKEN_SMALL         = {16, 28, 7, 7};

	public static Image get(int[] r){
		Image img = new Image(ASSET);
		img.frame(img.texture.uvRect(r[0], r[1], r[0] + r[2], r[1] + r[3]));
		return img;
	}

	//Tag.icon() of the fork
	public static Image tag(Tc.Tag tag){
		switch (tag){
			case ENEMY: return get(RAT);
			case HERO: return HeroSprite.avatar(HeroClass.WARRIOR, 6);
			case COMBAT: return new ItemSprite(ItemSpriteSheet.SWORD);
			case LEVEL: return get(MAP);
			case ENVIRONMENT: return Icons.get(Icons.GRASS);
			case ITEM: return new ItemSprite(ItemSpriteSheet.CHEST);
			case NEW_STUFF: return get(STAR);
			case RNG: return get(TOKENS);
			case DUNGEON: return Icons.get(Icons.ENTER);
			case TRAPS: return new ItemSprite(ItemSpriteSheet.TRAP_MECHANISM);
			case MIMICS: return get(MIMIC);
			case BOSS: return get(DWARF_KING);
			case SILLY: return get(CAKE);
			case ADDON: return get(UP_DOWN_ARROWS);
			case POSITIVE: return new ItemSprite(ItemSpriteSheet.ANKH);
			case EASY: return get(CHALLENGE_DULL);
			case NORMAL: return get(CHALLENGE_GOLD);
			case HARD: return get(CHALLENGE_GOLD_BLOOD);
			case EXTREME: default: return get(CHALLENGE_GOLD_OOZE);
		}
	}
}
