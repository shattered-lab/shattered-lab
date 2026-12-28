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
import com.shatteredpixel.shatteredpixeldungeon.coop.TurnTimer;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * What the host chooses for a new coop game besides packs and rules: whether it can be saved by hand, and whether
 * shots fly past the partners. The balance values (BalanceParam) are the same in any case and not shown to players.
 */
public class WndCoopBalance extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 180;
	private static final int GAP = 3;
	private static final int ROW = 18;

	private float pos;

	public WndCoopBalance(){
		super();
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle( Icons.get( Icons.WARNING ), Messages.titleCase( Messages.get( WndCoopSetup.class, "button" ) ) );
		title.setRect( 0, 0, width, 0 );
		add( title );
		pos = title.bottom() + GAP;

		CheckBox saves = new CheckBox( Messages.get( this, "saves" ) ){
			@Override
			protected void onClick() {
				super.onClick();
				BalanceParam.offer( checked() ? BalanceParam.Difficulty.EASY : BalanceParam.Difficulty.NORMAL );
			}
		};
		saves.checked( BalanceParam.offeredChoice() == BalanceParam.Difficulty.EASY );
		row( saves, Messages.get( this, "info" ), width );

		CheckBox shots = new CheckBox( Messages.get( this, "shots" ) ){
			@Override
			protected void onClick() {
				super.onClick();
				BalanceParam.offerShotsPass( checked() );
			}
		};
		shots.checked( BalanceParam.offeredShotsPass() );
		row( shots, Messages.get( this, "shots_info" ), width );

		RedButton timer = new RedButton( "", 7 ){
			@Override
			public void update() {
				super.update();
				//(it is changed in a window of its own)
				String text = TurnTimer.describe( BalanceParam.offeredTimer(), BalanceParam.offeredSeconds() );
				if (!text.equals( text() )) text( text );
			}

			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront( new WndTurnTimer( false ) );
			}
		};
		timer.icon( new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite( com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.ARTIFACT_HOURGLASS ) );
		timer.text( TurnTimer.describe( BalanceParam.offeredTimer(), BalanceParam.offeredSeconds() ) );
		RenderedTextBlock timerTitle = PixelScene.renderTextBlock( Messages.get( WndTurnTimer.class, "title" ), 8 );
		timerTitle.hardlight( TITLE_COLOR );
		timerTitle.setPos( 0, pos );
		add( timerTitle );
		add( timer );
		timer.setRect( 0, timerTitle.bottom() + GAP, width, ROW );
		pos = timer.bottom() + GAP;

		resize( width, (int) Math.ceil( pos ) );
	}

	private void row( CheckBox box, String info, int width ){
		add( box );
		box.setRect( 0, pos, width, ROW );
		RenderedTextBlock text = PixelScene.renderTextBlock( info, 6 );
		text.maxWidth( width );
		text.setPos( 0, box.bottom() + GAP );
		add( text );
		pos = text.bottom() + GAP * 2;
	}
}
