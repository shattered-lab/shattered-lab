/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * RatKingBossSprite: five forms on one sheet, 16 frames each, from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 * The fork washes the whole screen with the colour of his form; here the light lies on the floor of his court.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.TextureFilm;

public class RatKingBossSprite extends MobSprite {

	private int cellToAttack;
	private boolean shooting;

	private ColorBlock light;
	private int lightPhase = -1;

	public RatKingBossSprite() {
		super();
		texture( RatKingCourtPack.DIR + "ratkingboss.png" );
		changeSprite( 0 );
	}

	public void changeSprite( int phase ) {
		TextureFilm film = new TextureFilm( texture, 16, 17 );
		int offset = Math.min( 4, Math.max( 0, phase ) ) * 16;

		idle = new Animation( 2, true );
		idle.frames( film, offset, offset, offset, offset+1 );

		run = new Animation( 10, true );
		run.frames( film, offset+6, offset+7, offset+8, offset+9, offset+10 );

		attack = new Animation( 15, false );
		attack.frames( film, offset+2, offset+3, offset+4, offset+5, offset );

		die = new Animation( 10, false );
		die.frames( film, offset+11, offset+12, offset+13, offset+14 );

		zap = attack.clone();

		operate = new Animation( 8, false );
		operate.frames( film, offset+2, offset+6, offset+2, offset+6 );

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof RatKingBoss) changeSprite( ((RatKingBoss) ch).phase );
	}

	@Override
	public void update() {
		super.update();
		if (!(ch instanceof RatKingBoss)) return;
		RatKingBoss king = (RatKingBoss) ch;
		if (king.HP < king.HT * 0.5f && parent != null && aura == null) aura( 0xFFFF00, 8 );
		if (king.phase3()) hardlight( 0xFFFF00 );
		if (king.isAlive() && lightPhase != king.phase) shine( king.phase );
	}

	private void shine( int phase ) {
		if (parent == null || Dungeon.level == null) return;
		dark();
		lightPhase = phase;
		int color = phaseColor( phase );
		if (color == 0) return;
		light = new ColorBlock( Dungeon.level.width() * DungeonTilemap.SIZE, Dungeon.level.height() * DungeonTilemap.SIZE, color );
		parent.addToBack( light );
	}

	private void dark() {
		if (light != null) light.killAndErase();
		light = null;
	}

	@Override
	public void die() {
		dark();
		super.die();
	}

	@Override
	public void kill() {
		//he was the only thing lighting the court
		dark();
		super.kill();
	}

	//the sniper's shot
	public void shoot( int cell ) {
		shooting = true;
		cellToAttack = cell;
		zap( cell );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap && shooting && ch instanceof RatKingBoss) {
			shooting = false;
			idle();
			((MissileSprite) parent.recycle( MissileSprite.class )).reset( this, cellToAttack, new ScorpioShot(),
					() -> ((RatKingBoss) ch).onZapComplete() );
		} else {
			super.onComplete( anim );
		}
	}

	public static class ScorpioShot extends Item {
		{
			image = ItemSpriteSheet.SHURIKEN;
		}
	}

	//the colours of the fork's battlefield filter
	public static int phaseColor( int phase ) {
		switch (phase) {
			case RatKingBoss.GLADIATOR:  return 0x40ff667f;
			case RatKingBoss.BATTLEMAGE: return 0x405ce6cf;
			case RatKingBoss.ASSASSIN:   return 0x90060803;
			case RatKingBoss.SNIPER:     return 0x40b8e65c;
			default:                     return 0;
		}
	}
}
