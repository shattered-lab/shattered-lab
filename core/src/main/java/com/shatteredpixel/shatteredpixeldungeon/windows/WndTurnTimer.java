/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * SPD Koop
 * Copyright (C) 2026 ceddie
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.coop.BalanceParam;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopUI;
import com.shatteredpixel.shatteredpixeldungeon.coop.TurnTimer;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetHost;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/** The host chooses how long a player may think, for the next new game or for the running one. */
public class WndTurnTimer extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 180;
	private static final int GAP = 2;
	private static final int ROW = 16;

	//what the slider offers: small steps where they matter, and few enough to hit them with a finger
	private static final int[] SECONDS = { 1, 2, 3, 4, 5, 6, 7, 8, 10, 12, 15, 20, 25, 30 };

	private static int step( int seconds ){
		int i = 0;
		while (i < SECONDS.length - 1 && SECONDS[i] < seconds) i++;
		return i;
	}

	private final boolean running;
	private TurnTimer.Mode mode;
	private int seconds;

	private final RedButton[] buttons = new RedButton[TurnTimer.Mode.values().length];
	private final OptionSlider slider;

	public WndTurnTimer( boolean running ){
		super();
		this.running = running;
		mode = running ? TurnTimer.mode() : BalanceParam.offeredTimer();
		seconds = running ? BalanceParam.TURN_SECONDS.get() : BalanceParam.offeredSeconds();
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle( new ItemSprite( ItemSpriteSheet.ARTIFACT_HOURGLASS ), Messages.get( this, "title" ) );
		title.setRect( 0, 0, width, 0 );
		add( title );
		float pos = title.bottom() + GAP * 2;

		int columns = PixelScene.landscape() ? 2 : 1;
		float w = (width - GAP * (columns - 1)) / (float) columns;
		for (final TurnTimer.Mode m : TurnTimer.Mode.values()){
			int i = m.ordinal();
			RedButton b = buttons[i] = new RedButton( m.title(), 8 ){
				@Override
				protected void onClick() {
					mode = m;
					changed();
				}
			};
			add( b );
			b.setRect( (i % columns) * (w + GAP), pos + (i / columns) * (ROW + GAP), w - ROW, ROW );

			IconButton info = new IconButton( Icons.get( Icons.INFO ) ){
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage( Icons.get( Icons.INFO ), m.title(), m.info( seconds ) ) );
				}
			};
			add( info );
			info.setRect( b.right(), b.top(), ROW, ROW );
		}
		pos = buttons[buttons.length - 1].bottom() + GAP * 2;

		slider = new OptionSlider( " ", Integer.toString( SECONDS[0] ), Integer.toString( SECONDS[SECONDS.length - 1] ), 0, SECONDS.length - 1 ){
			@Override
			protected void onChange() {
				seconds = SECONDS[getSelectedValue()];
				changed();
			}
		};
		slider.setSelectedValue( step( seconds ) );
		add( slider );
		slider.setRect( 0, pos, width, 22 );
		resize( width, (int) Math.ceil( slider.bottom() ) );
		show();
	}

	private void show(){
		for (int i = 0; i < buttons.length; i++) buttons[i].textColor( i == mode.ordinal() ? TITLE_COLOR : WHITE );
		boolean on = mode != TurnTimer.Mode.OFF;
		slider.enable( on );
		slider.setTitle( Messages.get( this, "seconds", seconds ) );
	}

	private void changed(){
		if (running){
			BalanceParam.TURN_TIMER.set( mode.ordinal() );
			BalanceParam.TURN_SECONDS.set( seconds );
		} else {
			BalanceParam.offerTimer( mode, seconds );
		}
		show();
	}

	//everybody is told once, not at every step of the slider
	@Override
	public void hide() {
		if (running && !before.equals( now() )){
			if (Net.isHost()) NetHost.markDirty();
			GLog.i( CoopUI.systemLog( Messages.get( this, "changed", now() ) ) );
		}
		super.hide();
	}

	private final String before = now();

	private static String now(){
		return TurnTimer.describe( TurnTimer.mode(), BalanceParam.TURN_SECONDS.get() );
	}
}
