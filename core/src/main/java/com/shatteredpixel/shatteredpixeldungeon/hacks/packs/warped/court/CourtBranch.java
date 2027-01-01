/*
 * Shattered Lab, content pack "Warped: the Rat King's court".
 * CourtBranch: the way to the Rat King's court and back. There is no gate to it in the Library (the boss arenas
 * have the rematch): the Rat King himself leads there when a hero comes to him with the amulet,
 * from Warped Pixel Dungeon (GabriWar, GPLv3), which took it from Rat King Adventure (Trashbox Bobylev, GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.court;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatKing;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;

public class CourtBranch extends Branch {

	public static final int ID = 26;
	public static final int DEPTH = 39;

	//where the party came from: set before the switch and kept in the court's own save
	public static int returnDepth = 5;
	public static int returnBranch = 0;
	public static int returnPos = -1;

	private static boolean talking = false;

	@Override
	public int id() {
		return ID;
	}

	@Override
	public int entryDepth() {
		return DEPTH;
	}

	@Override
	public Level newLevel( int depth ) {
		return depth == DEPTH ? new RatKingCourt() : null;
	}

	@Override
	public boolean libraryGate() {
		return false;
	}

	@Override
	public boolean noTeleport() {
		return true;
	}

	@Override
	public int lookRegion( int depth ) {
		return 1;
	}

	//RatKing.interact: with the amulet in a hero's bag, or on the climb home, he asks for a fight first.
	//True if he did; once beaten he is done with it, and in his own court he has nowhere further to go
	public static boolean challenge( RatKing king, Hero hero ) {
		if (talking || !Packs.enabled( Packs.byId( RatKingCourtPack.ID ) )) return false;
		if (Dungeon.level.locked || Dungeon.level instanceof RatKingCourt) return false;
		if (Party.anyHero( h -> h.buff( KingSlain.class ) != null )) return false;
		if (!Party.anyHero( h -> h.buff( AscensionChallenge.class ) != null )
				&& hero.belongings.getItem( Amulet.class ) == null) return false;

		Game.runOnRenderThread( () -> GameScene.show( new WndAmulet( king, hero ) ) );
		return true;
	}

	public static class WndAmulet extends WndOptions {
		private final RatKing king;
		private final Hero hero;

		public WndAmulet( RatKing king, Hero hero ) {
			super( king.sprite(), Messages.titleCase( king.name() ), Messages.get( CourtBranch.class, "amulet" ),
					Messages.get( CourtBranch.class, "amulet_fight" ), Messages.get( CourtBranch.class, "amulet_later" ) );
			this.king = king;
			this.hero = hero;
		}

		public void choose( int index ) {
			hide();
			onSelect( index );
		}

		@Override
		protected void onSelect( int index ) {
			if (index == 0) {
				king.yell( Messages.get( CourtBranch.class, "boss_start" ) );
				enter( king, hero );
			} else if (index == 1 && hero.belongings.getItem( KingsCrown.class ) != null) {
				//the amulet doesn't stand between him and a crown brought to him
				talking = true;
				try {
					king.interact( hero );
				} finally {
					talking = false;
				}
			} else {
				king.yell( Messages.get( CourtBranch.class, "amulet_coward" ) );
			}
		}
	}

	private static void enter( RatKing king, Hero hero ) {
		if (Dungeon.level == null || !hero.isAlive()) return;

		returnDepth = Dungeon.depth;
		returnBranch = Dungeon.branch;
		returnPos = hero.pos;
		//a court left before the fight is built anew, so that it knows the new way back
		Dungeon.generatedLevels.remove( Integer.valueOf( ID*1000 + DEPTH ) );

		//he goes ahead of the hero: the room is left without him
		CellEmitter.get( king.pos ).burst( Speck.factory( Speck.WOOL ), 8 );
		Sample.INSTANCE.play( Assets.Sounds.PUFF );
		if (king.landmark() != null) Notes.remove( king.landmark() );
		king.destroy();
		if (king.sprite != null) king.sprite.killAndErase();

		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = DEPTH;
		InterlevelScene.returnBranch = ID;
		InterlevelScene.returnPos = -1;
		Game.switchScene( InterlevelScene.class );
	}
}
