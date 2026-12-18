/*
 * Shattered Lab, content pack "Magic Ling: tomb monsters".
 * NecroAura: the necro aura of Magic Ling Pixel Dungeon (LingASDJ, GPLv3). Undead crossbowmen and guards
 * fight as a legion: each one counts its comrades in the 5x5 square around it. A crossbowman shoots one extra
 * bolt per comrade (up to 3), a guard blocks more per comrade.
 * The buff only draws the square's border around a crossbowman that has comrades in it. The fork kept
 * emitters on the border cells in a static map; here the border flickers each turn, so nothing outlives
 * the level.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

public class NecroAura extends Buff {

	public static final int RANGE = 2;

	{
		type = buffType.POSITIVE;
	}

	//within the 5x5 square around a cell
	public static boolean within( int from, int to ){
		if (Dungeon.level == null) return false;
		int w = Dungeon.level.width();
		return Math.abs( from % w - to % w ) <= RANGE && Math.abs( from / w - to / w ) <= RANGE;
	}

	public static boolean legion( Char ch ){
		return ch instanceof NecroArcher || ch instanceof NecroGuard;
	}

	//crossbowmen and guards inside ch's aura. The fork counts them whatever side they are on
	public static int comrades( Char ch ){
		if (Dungeon.level == null) return 0;
		int n = 0;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m == ch || !m.isAlive() || !legion( m )) continue;
			if (within( ch.pos, m.pos )) n++;
		}
		return n;
	}

	@Override
	public boolean act() {
		if (!(target instanceof NecroArcher) || !target.isAlive()){
			detach();
			return true;
		}
		if (comrades( target ) > 0) showBorder( target.pos );
		spend( TICK );
		return true;
	}

	private static void showBorder( int center ){
		int w = Dungeon.level.width();
		for (int dx = -RANGE; dx <= RANGE; dx++){
			for (int dy = -RANGE; dy <= RANGE; dy++){
				if (Math.abs( dx ) != RANGE && Math.abs( dy ) != RANGE) continue;
				int cell = center + dx + dy * w;
				if (!Dungeon.level.insideMap( cell ) || !Dungeon.level.heroFOV[cell]) continue;
				if (Dungeon.level.solid[cell]) continue;
				CellEmitter.get( cell ).burst( AuraParticle.FACTORY, 1 );
			}
		}
	}

	//a cold blue spark that rises and fades
	public static class AuraParticle extends PixelParticle.Shrinking {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((AuraParticle)emitter.recycle( AuraParticle.class )).reset( x, y );
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public AuraParticle() {
			super();
			lifespan = 0.8f;
			color( 0x3AA0FF );
		}

		public void reset( float x, float y ){
			revive();
			this.x = x;
			this.y = y;
			left = lifespan;
			size = 6;
			speed.set( Random.Float( -5, +5 ), Random.Float( -10, -22 ) );
		}

		@Override
		public void update() {
			super.update();
			am = left / lifespan;
		}
	}
}
