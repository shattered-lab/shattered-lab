/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Monster sprites (HardMobSprite, PrisonRewardSprites, DestroyerSprite, and the fork's ZombieSprite and
 * DeadHandSprite for the zombie and its hand). The "hard" sheets are rows of 16x16 frames; the reward
 * monsters reuse a game sprite's frames on their own sheet of the same size.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ThiefSprite;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

public class AntiMobSprites {

	public static final String DIR = "sprites/packs/antiworld_mobs/";

	private static Object[] boxed( int[] f ){
		Object[] o = new Object[f.length];
		for (int i = 0; i < f.length; i++) o[i] = f[i];
		return o;
	}

	//a "hard" monster: sheet hard_<file>.png of 16x16 frames
	public static class Hard extends MobSprite {

		protected Hard( String file, int[] i, int[] r, int[] a, int[] d ){
			super();
			texture( DIR + "hard_" + file + ".png" );
			TextureFilm f = new TextureFilm( texture, 16, 16 );
			idle = animation( f, 3, true, i );
			run = animation( f, 10, true, r );
			attack = animation( f, 10, false, a );
			zap = attack;
			operate = attack;
			die = animation( f, 8, false, d );
			play( idle );
		}

		protected Animation animation( TextureFilm f, int fps, boolean loop, int[] ids ){
			Animation a = new Animation( fps, loop );
			a.frames( f, boxed( ids ) );
			return a;
		}
	}

	public static class NightmareAnt extends Hard {
		public NightmareAnt(){
			super( "nightmare_ant", new int[]{0, 1}, new int[]{2, 3}, new int[]{4, 5}, new int[]{7, 8} );
		}
	}

	//the chain to the convict in front is drawn as links
	public static class GnollConvict extends Hard {

		private Image link;

		public GnollConvict(){
			super( "gnoll_convict", new int[]{0, 1}, new int[]{2, 3}, new int[]{4, 5}, new int[]{7, 8} );
		}

		@Override
		public void draw(){
			if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs.GnollConvict && ch.isAlive() && visible){
				int prev = ((com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs.GnollConvict) ch).previousId;
				Actor a = prev == 0 ? null : Actor.findById( prev );
				if (a instanceof com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs.GnollConvict){
					Char other = (Char) a;
					if (other.isAlive() && other.sprite != null && other.sprite.visible){
						PointF from = center(), to = other.sprite.center();
						float dx = to.x - from.x, dy = to.y - from.y, dist = (float) Math.hypot( dx, dy );
						if (dist > 0 && dist < 40){
							if (link == null) link = Effects.get( Effects.Type.CHAIN );
							link.camera = camera();
							link.origin.set( link.width() / 2, link.height() / 2 );
							link.angle = (float) (Math.atan2( dy, dx ) * 180 / Math.PI) + 90;
							int count = Math.max( 1, Math.round( dist / 5 ) );
							for (int i = 1; i < count; i++){
								float t = i / (float) count;
								link.center( new PointF( from.x + dx * t, from.y + dy * t ) );
								link.draw();
							}
						}
					}
				}
			}
			super.draw();
		}

		@Override
		public void destroy(){
			if (link != null){
				link.destroy();
				link = null;
			}
			super.destroy();
		}
	}

	//shows its sleeping frames while asleep
	public static class SleepingGuard extends Hard {

		private Animation awakeIdle, sleepIdle;

		public SleepingGuard(){
			super( "sleeping_guard", new int[]{0, 1}, new int[]{2, 3}, new int[]{4, 5}, new int[]{7, 8} );
			awakeIdle = idle;
			sleepIdle = animation( new TextureFilm( texture, 16, 16 ), 2, true, new int[]{9, 10} );
		}

		@Override
		public void update(){
			if (ch instanceof Mob && ch.isAlive()){
				Mob m = (Mob) ch;
				Animation next = m.state == m.SLEEPING ? sleepIdle : awakeIdle;
				if (idle != next){
					boolean wasIdle = curAnim == idle;
					idle = next;
					if (wasIdle) play( idle );
				}
			}
			super.update();
		}
	}

	public static class Trumpeter extends Hard {
		public Trumpeter(){
			super( "trumpeter", new int[]{0, 1}, new int[]{2, 3}, new int[]{4, 5}, new int[]{7, 8} );
		}
	}

	public static class Piper extends Hard {
		public Piper(){
			super( "piper", new int[]{0, 1}, new int[]{2, 3}, new int[]{4, 5}, new int[]{7, 8} );
		}
	}

	public static class FlamingAssassin extends Hard {
		public FlamingAssassin(){
			super( "flaming_assassin", new int[]{0, 1}, new int[]{2, 3}, new int[]{4, 5}, new int[]{7, 8} );
		}
	}

	public static class BeardedElder extends Hard {
		public BeardedElder(){
			super( "bearded_elder", new int[]{0, 1}, new int[]{2, 3}, new int[]{4, 5}, new int[]{7, 8} );
		}
	}

	public static class OrdinaryDemon extends Hard {
		public OrdinaryDemon(){
			super( "ordinary_demon", new int[]{0, 1}, new int[]{2, 3}, new int[]{4, 5}, new int[]{7, 8} );
		}
	}

	public static class JackInTheBox extends Hard {
		public JackInTheBox(){
			super( "jack_in_the_box", new int[]{0, 1}, new int[]{2, 3}, new int[]{4, 5}, new int[]{7, 8} );
		}
	}

	//the game's gnoll frames on the crab costume sheet
	public static class CrabGnoll extends GnollSprite {
		public CrabGnoll(){
			super();
			RectF original = frame();
			texture( DIR + "prison_crab_gnoll.png" );
			frame( original );
		}
	}

	//the spirit hawk's frames on the steel eagle sheet
	public static class SteelEagle extends SpiritHawk.HawkSprite {
		public SteelEagle(){
			super();
			RectF original = frame();
			texture( DIR + "prison_steel_eagle.png" );
			frame( original );
		}
	}

	//the thief's frames on the clown sheet
	public static class HappyClown extends ThiefSprite {
		public HappyClown(){
			super();
			RectF original = frame();
			texture( DIR + "prison_clown.png" );
			frame( original );
		}
	}

	//the fork's zombie frames
	public static class PrisonZombie extends MobSprite {
		public PrisonZombie(){
			super();
			texture( DIR + "prison_zombie.png" );
			TextureFilm f = new TextureFilm( texture, 16, 16 );
			run = anim( f, 7, true, 0, 2, 0, 3 );
			attack = anim( f, 9, false, 4, 5, 4, 0 );
			idle = anim( f, 2, true, 0, 1 );
			die = anim( f, 6, false, 7, 8 );
			zap = attack.clone();
			play( idle );
		}

		private Animation anim( TextureFilm f, int fps, boolean loop, int... frames ){
			Animation a = new Animation( fps, loop );
			a.frames( f, boxed( frames ) );
			return a;
		}
	}

	//the fork's dead hand frames
	public static class HostileHand extends MobSprite {
		public HostileHand(){
			super();
			texture( DIR + "prison_hand.png" );
			TextureFilm f = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 3, true );
			idle.frames( f, 0, 1 );
			run = new Animation( 10, true );
			run.frames( f, 0, 1, 2, 1 );
			attack = new Animation( 12, false );
			attack.frames( f, 0, 3, 0 );
			die = new Animation( 8, false );
			die.frames( f, 0, 4, 5 );
			play( idle );
		}
	}

	public static class Destroyer extends MobSprite {
		public Destroyer(){
			super();
			renderShadow = false;
			texture( DIR + "destroyer.png" );
			TextureFilm f = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 1, true );
			idle.frames( f, 0 );
			run = new Animation( 8, true );
			run.frames( f, 0 );
			attack = new Animation( 8, false );
			attack.frames( f, 0, 0 );
			die = new Animation( 6, false );
			die.frames( f, 0, 0 );
			play( idle );
		}
	}
}
