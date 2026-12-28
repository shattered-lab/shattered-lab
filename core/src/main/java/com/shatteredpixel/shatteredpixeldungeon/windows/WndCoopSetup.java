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

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.coop.BalanceParam;
import com.shatteredpixel.shatteredpixeldungeon.coop.NewGameSetup;
import com.shatteredpixel.shatteredpixeldungeon.coop.TurnTimer;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ButtonPane;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.WndPacksSimple;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.NormalGame;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;

/**
 * What the host has chosen for the new game, for the other players: difficulty, start, packs, rules, challenges.
 */
public class WndCoopSetup extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 200;
	private static final int GAP = 4;

	private final ButtonPane pane;
	private final int width;
	private float pos = 0;

	public WndCoopSetup( NewGameSetup setup ){
		super();

		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle( Icons.get( Icons.TALENT ), Messages.get( this, "title" ) );
		title.setRect( 0, 0, width, 0 );
		add( title );
		float top = title.bottom() + GAP;

		pane = new ButtonPane();
		add( pane );
		Component content = pane.content();

		section( content, Icons.get( Icons.WARNING ), Messages.get( WndCoopBalance.class, "title" ),
				Messages.get( WndCoopBalance.class, setup.difficulty == BalanceParam.Difficulty.EASY ? "easy_option" : "normal_option" ) );
		section( content, Icons.get( Icons.TARGET ), Messages.get( WndCoopBalance.class, "shots" ),
				Messages.get( WndCoopBalance.class, setup.shotsPass ? "shots_on" : "shots_off" ) );
		section( content, new ItemSprite( ItemSpriteSheet.ARTIFACT_HOURGLASS ), Messages.get( WndTurnTimer.class, "title" ),
				TurnTimer.describe( setup.timer, setup.seconds ) );

		boolean normal = false;
		StringBuilder rules = new StringBuilder();
		for (ModRule r : setup.rules){
			if (r instanceof NormalGame) normal = true;
			else line( rules, r.title() );
		}
		section( content, Icons.get( Icons.ENTER ), Messages.get( this, "start" ),
				Messages.get( this, normal ? "start_normal" : "start_lab" ) );

		HashSet<String> on = new HashSet<>( Arrays.asList( setup.packs ) );
		StringBuilder packs = new StringBuilder();
		for (Map.Entry<String, ArrayList<ContentPack>> e : WndPacksSimple.groups().entrySet()){
			int n = 0;
			for (ContentPack p : e.getValue()) if (on.contains( p.id() )) n++;
			if (n == e.getValue().size()) line( packs, WndPacksSimple.name( e.getKey() ) );
			else if (n > 0) line( packs, Messages.get( WndPacksSimple.class, "row_part", WndPacksSimple.name( e.getKey() ), n, e.getValue().size() ) );
		}
		section( content, new ItemSprite( ItemSpriteSheet.CHEST ), Messages.get( this, "packs" ), packs.toString() );
		section( content, new ItemSprite( ItemSpriteSheet.HACK_GRIMOIRE ), Messages.get( this, "rules" ), rules.toString() );

		StringBuilder challenges = new StringBuilder();
		for (int i = 0; i < Challenges.MASKS.length; i++){
			if ((setup.challenges & Challenges.MASKS[i]) != 0) line( challenges, Messages.titleCase( Messages.get( Challenges.class, Challenges.NAME_IDS[i] ) ) );
		}
		section( content, Icons.get( setup.challenges != 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY ),
				Messages.get( WndChallenges.class, "title" ), challenges.toString() );
		content.setSize( width, pos );

		int height = (int) Math.min( PixelScene.uiCamera.height * 0.8f, top + pos );
		resize( width, height );
		pane.setRect( 0, top, width, height - top );
	}

	private static void line( StringBuilder s, String text ){
		if (s.length() > 0) s.append( "\n" );
		s.append( "- " ).append( text );
	}

	private void section( Component content, Image icon, String name, String text ){
		if (pos > 0) pos += GAP;
		float iconW = 16;
		icon.x = (iconW - icon.width()) / 2f;
		content.add( icon );

		RenderedTextBlock head = PixelScene.renderTextBlock( name, 7 );
		head.hardlight( TITLE_COLOR );
		head.maxWidth( width - (int) iconW - 3 );
		head.setPos( iconW + 3, pos + 1 );
		content.add( head );

		RenderedTextBlock body = PixelScene.renderTextBlock( text.isEmpty() ? Messages.get( this, "none" ) : text, 6 );
		body.maxWidth( width - (int) iconW - 3 );
		body.setPos( iconW + 3, head.bottom() + 2 );
		content.add( body );

		icon.y = pos;
		PixelScene.align( icon );
		pos = Math.max( body.bottom(), icon.y + icon.height() ) + 1;
	}

	//the list draws through its own camera, which has to follow the window
	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		if (pane != null) pane.setPos( pane.left(), pane.top() );
	}
}
