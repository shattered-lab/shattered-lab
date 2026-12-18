/*
 * Shattered Lab, content pack "Sprouted: dew".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * what Dew Draw does, in four parts (F windows/WndDewDrawInfo), opened from the tinkerer's window.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.dew;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

public class WndDewDrawInfo extends Window {

	private static final int WIDTH = 120;
	private static final int BTN_HEIGHT = 20;
	private static final float GAP = 2;

	public WndDewDrawInfo() {

		super();

		DewVial vial = new DewVial();
		IconTitle titlebar = new IconTitle( new ItemSprite( vial.image(), null ), Messages.titleCase( vial.name() ) );
		titlebar.setRect( 0, 0, WIDTH, 0 );
		add( titlebar );

		float pos = titlebar.bottom() + GAP;
		for (String key : new String[]{"message1", "message2", "message3", "message4"}) {
			RenderedTextBlock text = PixelScene.renderTextBlock( Messages.get( this, key ), 6 );
			text.maxWidth( WIDTH );
			text.setPos( 0, pos );
			add( text );
			pos = text.bottom() + GAP;
		}

		RedButton btnOk = new RedButton( Messages.get( this, "okay" ) ) {
			@Override
			protected void onClick() {
				hide();
			}
		};
		btnOk.setRect( 0, pos, WIDTH, BTN_HEIGHT );
		add( btnOk );

		resize( WIDTH, (int) btnOk.bottom() );
	}
}
