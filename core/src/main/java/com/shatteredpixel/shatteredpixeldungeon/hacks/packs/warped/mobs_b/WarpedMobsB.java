/*
 * Shattered Lab, content pack "Warped: monsters II".
 * WarpedMobsB: monsters from Warped Pixel Dungeon (GabriWar, GPLv3). The spiders, slimes, spider bot,
 * zombie and yeti came to Warped from Remixed and Unleashed Pixel Dungeon, the poison goo from Sprouted.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.mobs_b;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

import java.util.ArrayList;
import java.util.Arrays;

public class WarpedMobsB extends ContentPack {

	@Override
	public String id() {
		return "warped_mobs_b";
	}

	@Override
	public Image icon() {
		Image i = new Image( BSprites.DIR + "rm_spider_mind.png" );
		i.frame( new TextureFilm( i.texture, 16, 16 ).get( 0 ) );
		return i;
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		return new ArrayList<>();
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs() {
		return new ArrayList<>( Arrays.<Class<? extends Mob>>asList(
				SlimeBrown.class, SlimeRed.class, WildCrab.class,
				Zombie.class, RuinSkeleton.class, Mummy.class,
				SpiderServant.class, SpiderGuard.class, SpiderMind.class, SpiderExploding.class,
				SpiderEgg.class, SpiderNest.class,
				SpiderBot.class, Yeti.class, PitcherPlant.class, RedWraith.class, RiftElemental.class,
				PoisonGoo.class, ShellCrab.class, SpectralRat.class,
				MagicEye.class, MossySkeleton.class, Oni.class ) );
	}

	@Override
	public ArrayList<Spawn> spawns() {
		return new ArrayList<>( Arrays.asList(
				new Spawn( SlimeBrown.class, 3, 4, 0.3f ),
				new Spawn( SlimeRed.class, 3, 4, 0.25f ),
				new Spawn( WildCrab.class, 3, 4, 0.2f ),
				new Spawn( Zombie.class, 6, 9, 0.25f ),
				new Spawn( RuinSkeleton.class, 6, 9, 0.15f ),
				new Spawn( SpiderServant.class, 6, 9, 0.2f ),
				new Spawn( SpiderExploding.class, 6, 9, 0.15f ),
				new Spawn( SpiderGuard.class, 8, 9, 0.15f ),
				new Spawn( SpiderMind.class, 8, 9, 0.12f ),
				new Spawn( Mummy.class, 11, 14, 0.2f ),
				new Spawn( SpiderBot.class, 16, 17, 0.25f ),
				new Spawn( Yeti.class, 16, 19, 0.15f ) ) );
	}
}
