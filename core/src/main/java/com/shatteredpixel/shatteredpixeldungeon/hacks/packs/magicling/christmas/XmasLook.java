/*
 * Shattered Lab, content pack "Magic Ling: Christmas".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * XmasLook: the Huntress in winter clothes with antlers while the rule WinterHuntress is on, with the spirit bow in
 * her hand when it is in the quickslot (the fork's XmasHuntressSprite). Her arrows leave a trail of snow and lights, a
 * kill with the bow is celebrated, and snow whirls under her feet while she levitates.
 * Changes from the fork: taking the bow is one burst of snow crystals instead of an 0.8 second scene with a sleigh
 * that held up her turn.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue.RogueForm;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackFx;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class XmasLook {

	private static final String PLAIN = MagicLingChristmas.DIR + "huntress.png", BOW = MagicLingChristmas.DIR + "huntress_bow.png";
	private static final int W = 26, H = 21;

	public static boolean worn( Hero hero ){
		return hero != null && hero.heroClass == HeroClass.HUNTRESS && ModRules.on( MagicLingChristmas.WinterHuntress.ID );
	}

	private static boolean bow( Hero hero ){
		for (int i = 0; i < QuickSlot.SIZE; i++){
			Item item = hero.quickslot.getItem( i );
			if (item instanceof SpiritBow && hero.belongings.contains( item )) return true;
		}
		return false;
	}

	/** RogueForm.texture: her sheet, or null. */
	public static String texture( Hero hero ){
		return !worn( hero ) ? null : bow( hero ) ? BOW : PLAIN;
	}

	/** PackClasses.heroAnimations: the frames of her sheets, or null for another sheet. */
	public static MovieClip.Animation[] animations( SmartTexture sheet ){
		if (!ModRules.on( MagicLingChristmas.WinterHuntress.ID )) return null;
		if (sheet != TextureCache.get( PLAIN ) && sheet != TextureCache.get( BOW )) return null;
		TextureFilm f = new TextureFilm( sheet, W, H );
		MovieClip.Animation attack = of( f, 24, false, 28, 29, 30, 31, 32, 33, 34, 0 );
		return new MovieClip.Animation[]{
				of( f, 6, true, 0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 8, 9, 10, 11, 12 ),
				of( f, 20, true, 13, 14, 15, 16, 17, 18, 19, 20 ),
				of( f, 10, false, 21, 22, 23, 24, 25, 26, 27 ),
				attack, attack.clone(),
				of( f, 10, false, 35, 36, 37, 38 ),
				of( f, 5, true, 39, 40, 41, 42, 43, 44 ),
				of( f, 10, false, 45, 46, 47, 48, 48 )
		};
	}

	private static MovieClip.Animation of( TextureFilm film, int fps, boolean loop, Object... frames ){
		MovieClip.Animation a = new MovieClip.Animation( fps, loop );
		a.frames( film, frames );
		return a;
	}

	/** HeroSprite.avatar: her face, or null. */
	public static Image still( Hero hero ){
		return worn( hero ) ? new Image( PLAIN, 7, 1, 13, 16 ) : null;
	}

	/** The arrow's trail, or null. */
	public static Emitter arrow( Hero hero ){
		return worn( hero ) ? new SnowFx.Trail() : null;
	}

	/** PackClasses.onMobDie */
	public static void onMobDie( Mob mob, Object cause ){
		if (!(cause instanceof Hero) || !worn( (Hero) cause ) || mob.sprite == null || !Dungeon.level.heroFOV[mob.pos]) return;
		if (!(((Hero) cause).belongings.attackingWeapon() instanceof SpiritBow.SpiritArrow)) return;
		PointF c = mob.sprite.center();
		PackFx.show( PackFx.CHRISTMAS, c.x, c.y );
	}

	/** GameScene.create, by way of the mana pane */
	public static void attach( GameScene scene ){
		if (Packs.enabled( Packs.byId( MagicLingChristmas.ID ) )) scene.add( new Watch() );
	}

	//changes the sheet when the bow comes or goes, and lets it snow under her feet
	private static class Watch extends Gizmo {
		private float snow;

		@Override
		public void update(){
			snow += Game.elapsed;
			boolean fall = snow >= .07f;
			if (fall) snow = 0;
			for (Hero h : Party.heroes){
				if (!worn( h ) || !h.isAlive() || !(h.sprite instanceof HeroSprite) || h.sprite.parent == null || h.buff( HeroDisguise.class ) != null) continue;
				HeroSprite s = (HeroSprite) h.sprite;
				//never in the middle of a movement or a blow
				if (s.looping() && !s.isMoving && s.texture != TextureCache.get( RogueForm.texture( h ) )){
					boolean changed = s.texture == TextureCache.get( PLAIN ) || s.texture == TextureCache.get( BOW );
					s.setRogueFormTexture();
					if (changed && s.visible) s.emitter().burst( MagicMissile.WhiteParticle.FACTORY, 12 );
				}
				if (fall && s.visible && h.buff( Levitation.class ) != null)
					SnowFx.under( s.parent, s.x + s.width() / 2f, s.y + s.height() );
			}
		}
	}
}
