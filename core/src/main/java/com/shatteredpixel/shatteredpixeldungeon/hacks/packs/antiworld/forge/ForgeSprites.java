/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * ForgeSprites: the forge's monsters (two 16x16 frames each, as the fork's DinosaurSprite reads them: idle 0-1,
 * run 0-1, attack 1, death 0; the elemental's zap is its attack) and the Smith of Indor, whose sheet changes with
 * his stage: the statue, the molten statue (while the furnace heats and floods), the winged smith, then the fallen
 * one. While the furnace floods he sinks into the metal and fades; during the rain of fire he is not seen.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public final class ForgeSprites {

	private ForgeSprites(){}

	private static MobSprite.Animation anim( TextureFilm f, int fps, boolean loop, Object... frames ){
		MobSprite.Animation a = new MobSprite.Animation( fps, loop );
		a.frames( f, frames );
		return a;
	}

	public static abstract class Two extends MobSprite {

		protected Two( String file ){
			super();
			texture( Forge.SPRITES + file + ".png" );
			TextureFilm f = new TextureFilm( texture, 16, 16 );
			idle = anim( f, 3, true, 0, 1 );
			run = anim( f, 10, true, 0, 1 );
			attack = anim( f, 10, false, 1 );
			die = anim( f, 8, false, 0 );
			play( idle );
		}
	}

	public static class Smith extends Two {
		public Smith(){
			super( "indor_smith" );
		}
	}

	public static class Machine extends Two {
		public Machine(){
			super( "indor_machine" );
		}
	}

	public static class Elemental extends Two {

		public Elemental(){
			super( "indor_elemental" );
			zap = attack.clone();
		}

		@Override
		public void zap( int cell ){
			super.zap( cell, () -> {
				idle();
				if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental){
					((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental) ch).onZapComplete();
				}
			} );
		}
	}

	public static class Melting extends Two {
		public Melting(){
			super( "melting_elemental" );
		}
	}

	public static class Core extends Two {
		public Core(){
			super( "indor_core" );
		}
	}

	public static class Boss extends MobSprite {

		private static final String[] FORMS = { "indor_boss_statue", "indor_boss_statue_molten", "indor_boss_winged", "indor_boss_final" };

		private int current = -1;

		public Boss(){
			super();
			form( 0 );
		}

		public static int formOf( int stage ){
			return stage <= 1 ? 0 : stage <= 3 ? 1 : stage == 4 ? 2 : 3;
		}

		public int form(){
			return current;
		}

		public void form( int stage ){
			int f = formOf( stage );
			if (f == current) return;
			current = f;
			alpha( 1 );
			texture( Forge.SPRITES + FORMS[f] + ".png" );
			TextureFilm film = new TextureFilm( texture, 16, 16 );
			idle = anim( film, 4, true, 0, 1 );
			run = anim( film, 8, true, 0, 1, 2, 3 );
			attack = anim( film, 8, false, 1, 2, 3 );
			die = anim( film, 6, false, 2, 3 );
			play( idle );
		}

		//for the scene of the Amulet (ArchaeologyCutscene)
		public void cinematicFly(){
			play( run );
		}

		public void cinematicStrike(){
			play( attack, true );
		}

		@Override
		public void link( Char ch ){
			super.link( ch );
			if (ch instanceof IndorBoss) form( ((IndorBoss) ch).stage );
		}

		@Override
		public void update(){
			super.update();
			if (ch instanceof IndorBoss){
				IndorBoss b = (IndorBoss) ch;
				form( b.stage );
				if (b.stage == 3){
					alpha( Math.max( 0.10f, 1f - b.floodProgress() ) );
					y = worldToCamera( ch.pos ).y + 10 * b.floodProgress();
				} else if (b.stage == 6){
					alpha( 0 );
					visible = false;
				}
			}
		}
	}
}
