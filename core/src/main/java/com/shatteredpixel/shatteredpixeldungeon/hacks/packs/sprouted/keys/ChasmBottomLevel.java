/*
 * Shattered Lab, content pack "Sprouted: key levels".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c
 * (F levels/DeadEndLevel.java at depth 34, F levels/features/Chasm.java): the Chasm's bottom (branch 20, depth
 * 24), the small cave room where a fall in the Chasm lands. The fall breaks the SanChikarah of Transcendence
 * the hero carries, and a new one waits on the Chasm's next visit. The stairs lead home.
 * Port notes:
 * - the fork's stairs led back up to the Chasm's far pedestal, where the hero read the book to go home and
 *   left it there; here they lead home at once, and the book of the heavens stays behind all the same;
 * - the fork's fall also killed the hero's pet; Lab's pets survive it (they follow every fall);
 * - the fork broke the piece without a word; here the log says so.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedPortal;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadEndLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Music;

public class ChasmBottomLevel extends DeadEndLevel {

	//made on every fall (a DeadEndLevel is never kept): the fall breaks the piece of the Chasm
	@Override
	public void create() {
		super.create();
		Hero hero = Dungeon.hero();
		if (hero == null) return;
		SanChikarahTranscend piece = hero.belongings.getItem( SanChikarahTranscend.class );
		if (piece != null) {
			piece.detachAll( hero.belongings.backpack );
			Item.updateQuickslot();
			SproutedState s = SproutedState.peek();
			if (s != null) s.dropped.remove( piece.flag() );
			GLog.n( Messages.get( ChasmBottomLevel.class, "piece_lost" ) );
		}
	}

	//no remains here: the fork's dead end had none
	@Override
	protected void createItems() {
	}

	//the stairs lead home; the book of the heavens stays here
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (locked) return false;
		BookOfTranscendence book = hero.belongings.getItem( BookOfTranscendence.class );
		if (book != null) {
			drop( book.detachAll( hero.belongings.backpack ), hero.pos );
			Item.updateQuickslot();
		}
		hero.busy();
		SproutedPortal.back( hero );
		return true;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks( CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false );
	}
}
