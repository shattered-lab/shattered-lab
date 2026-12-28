/*
 * Shattered Lab, content pack "Antiworld: Barber Catacombs".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * BarberBossLevel: floor 25 of the rat route, the Barber's hall (the fork's BarberBossLevel): an empty 51x51 hall in
 * the catacombs' stone, dark and silent like them, with the stairs up in the south and the Barber chained in the
 * middle. No other monsters and no items. The hall seals when his chains break. When he dies the hall opens and
 * his last words show (the fork's ending lines); while they are unread the stairs stay shut, also over a save.
 * Changes from the fork: the fork ended the run here with its "barber" ending once the lines were read; here a way
 * out opens where the Barber stood, leading back to the Antiworld door of the Library, and the stairs up work again.
 * The fork never unsealed the hall (the run ended); it opens here when he dies.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.barber;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus.AntiworldDoor;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;

public class BarberBossLevel extends CatacombLevel {

	public static final int SIZE = 51;

	//the Barber is dead: the hall is open (and he never comes back on it)
	private boolean beaten;
	//his last words are not read yet
	private boolean endingPending;
	private boolean endingShown;

	public boolean beaten(){
		return beaten;
	}

	public boolean endingPending(){
		return endingPending;
	}

	public int center(){
		return width() / 2 + height() / 2 * width();
	}

	public BarberBoss barber(){
		for (Mob m : mobs) if (m instanceof BarberBoss) return (BarberBoss) m;
		return null;
	}

	//the way out, once it is open, or null (getTransition(type) falls back to the stairs up)
	public LevelTransition exitTransition(){
		for (LevelTransition t : transitions) if (t.type == LevelTransition.Type.REGULAR_EXIT) return t;
		return null;
	}

	@Override
	protected boolean build(){
		feeling = Feeling.NONE;
		setSize( SIZE, SIZE );
		cracked = new boolean[length()];
		Painter.fill( this, 2, 2, width() - 4, height() - 4, Terrain.EMPTY );
		stairs( width() / 2 + (height() - 4) * width(), -1 );
		return true;
	}

	@Override
	protected void createMobs(){
		//a reset of the floor (a resurrection) never brings back a beaten Barber
		if (beaten || barber() != null) return;
		BarberBoss b = new BarberBoss();
		b.pos = center();
		mobs.add( b );
	}

	@Override
	protected void createItems(){
		itemsToSpawn.clear();
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ){
		if (locked || endingPending) return false;
		if (transition.type == LevelTransition.Type.REGULAR_EXIT){
			if (!beaten) return false;
			Branches.toLibrary( Branches.byId( AntiworldDoor.ID ) );
			return true;
		}
		return super.activateTransition( hero, transition );
	}

	//BarberBoss.die
	public void complete(){
		if (beaten) return;
		beaten = true;
		endingPending = true;
		unseal();
		GameScene.bossSlain();
		showEnding();
	}

	//his last words, also when a saved floor with them unread is shown again
	public void showEnding(){
		if (!endingPending || endingShown) return;
		endingShown = true;
		Game.runOnRenderThread( () -> {
			if (Dungeon.level != this || !Party.anyHero( h -> h.isAlive() )){
				endingShown = false;
				return;
			}
			GameScene.show( new Ending( this ) );
		} );
	}

	//the lines read: the way out opens where the Barber stood
	public void endingRead(){
		endingShown = false;
		endingPending = false;
		openWayOut();
	}

	private void openWayOut(){
		if (exitTransition() != null) return;
		int c = center();
		set( c, Terrain.EXIT, this );
		transitions.add( new LevelTransition( this, c, LevelTransition.Type.REGULAR_EXIT ) );
		if (Dungeon.level == this) GameScene.updateMap( c );
	}

	public static class Ending extends WndMessage {

		private final BarberBossLevel level;

		public Ending( BarberBossLevel level ){
			super( Messages.get( BarberBoss.class, "end1" ) + "\n\n" + Messages.get( BarberBoss.class, "end2" ) + "\n\n"
					+ Messages.get( BarberBoss.class, "end3" ) );
			this.level = level;
		}

		@Override
		public void hide(){
			super.hide();
			level.endingRead();
		}
	}

	@Override
	public Group addVisuals(){
		super.addVisuals();
		if (Dungeon.level == this && endingPending) showEnding();
		return visuals;
	}

	private static final String BEATEN = "barber_beaten", ENDING = "barber_ending";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( BEATEN, beaten );
		bundle.put( ENDING, endingPending );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		beaten = bundle.getBoolean( BEATEN );
		endingPending = bundle.getBoolean( ENDING );
	}
}
