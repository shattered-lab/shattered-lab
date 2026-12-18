/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * the window of the tinkerer of floor 2 (F windows/WndTinkerer): WATER or Dew Draw for the toadstool, and a
 * button that explains Dew Draw (WndDewDrawInfo).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

public class WndTinkerer extends Window {

	private static final int WIDTH = 120;
	private static final int BTN_HEIGHT = 20;
	private static final float GAP = 2;

	public WndTinkerer( final Tinkerer1 tinkerer, final Item item ) {

		super();

		IconTitle titlebar = new IconTitle( new ItemSprite( item.image(), null ), Messages.titleCase( item.name() ) );
		titlebar.setRect( 0, 0, WIDTH, 0 );
		add( titlebar );

		RenderedTextBlock message = PixelScene.renderTextBlock( Messages.get( this, "message" ), 6 );
		message.maxWidth( WIDTH );
		message.setPos( 0, titlebar.bottom() + GAP );
		add( message );

		RedButton btnWater = new RedButton( Messages.get( this, "water" ) ) {
			@Override
			protected void onClick() {
				hide();
				tinkerer.choose( Tinkerer1.WATER );
			}
		};
		btnWater.setRect( 0, message.top() + message.height() + GAP, WIDTH, BTN_HEIGHT );
		add( btnWater );

		RedButton btnDraw = new RedButton( Messages.get( this, "draw" ) ) {
			@Override
			protected void onClick() {
				hide();
				tinkerer.choose( Tinkerer1.DRAW );
			}
		};
		btnDraw.setRect( 0, btnWater.bottom() + GAP, WIDTH, BTN_HEIGHT );
		add( btnDraw );

		RedButton btnInfo = new RedButton( Messages.get( this, "info" ) ) {
			@Override
			protected void onClick() {
				GameScene.show( new WndDewDrawInfo() );
			}
		};
		btnInfo.setRect( 0, btnDraw.bottom() + GAP, WIDTH, BTN_HEIGHT );
		add( btnInfo );

		resize( WIDTH, (int) btnInfo.bottom() );
	}
}
