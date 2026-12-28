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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopUI;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.coop.bot.BotPartner;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetClient;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetHost;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * Who plays the new coop game with which hero, one seat for each player. The host fills empty seats with bots here.
 */
public class PartySeats extends Component {

	public static final int SEAT_W = 26;
	public static final int SEAT_H = 28;
	private static final int GAP = 1;

	private static final int EMPTY = -2;
	private static final int CHOOSING = -1;

	private final Seat[] seats = new Seat[Party.MAX_HEROES];
	//only the host changes them
	private final boolean editable;
	//one below the other
	private final boolean column;

	public PartySeats( boolean editable, boolean column ){
		super();
		this.editable = editable;
		this.column = column;
		for (int i = 0; i < seats.length; i++){
			seats[i] = new Seat( i );
			add( seats[i] );
		}
		width = column ? SEAT_W : (SEAT_W + GAP) * seats.length - GAP;
		height = column ? (SEAT_H + GAP) * seats.length - GAP : SEAT_H;
		refresh();
	}

	@Override
	protected void layout() {
		if (seats == null) return;
		for (int i = 0; i < seats.length; i++) if (seats[i] != null) {
			seats[i].setRect( column ? x : x + i * (SEAT_W + GAP), column ? y + i * (SEAT_H + GAP) : y, SEAT_W, SEAT_H );
		}
	}

	@Override
	public synchronized void update() {
		super.update();
		refresh();
	}

	private void refresh(){
		int[] party = Net.isHost() ? NetHost.party() : NetClient.party;
		boolean[] bots = Net.isHost() ? NetHost.partyBots() : NetClient.partyBots;
		for (int i = 0; i < seats.length; i++){
			boolean known = party != null && i < party.length;
			seats[i].show( known ? party[i] : EMPTY, bots != null && i < bots.length && bots[i] );
		}
	}

	public void alpha( float value ){
		for (Seat s : seats) s.alpha( value );
	}

	private class Seat extends Button {

		private final int number;
		private int shown = -3;
		private boolean bot;
		private float alpha = 1f;

		private NinePatch bg;
		private ColorBlock mark;
		private Image icon;
		private RenderedTextBlock sign;
		private RenderedTextBlock name;

		private Seat( int number ){
			super();
			this.number = number;
			mark.hardlight( CoopUI.color( number ) );
		}

		@Override
		protected void createChildren() {
			super.createChildren();
			bg = Chrome.get( Chrome.Type.GREY_BUTTON_TR );
			add( bg );
			mark = new ColorBlock( 1, 1, 0xFFFFFFFF );
			add( mark );
			sign = PixelScene.renderTextBlock( 9 );
			add( sign );
			name = PixelScene.renderTextBlock( 5 );
			add( name );
		}

		private void show( int heroClass, boolean bot ){
			if (heroClass == shown && bot == this.bot) return;
			shown = heroClass;
			this.bot = bot;

			if (icon != null){
				icon.killAndErase();
				icon.destroy();
				icon = null;
			}
			if (heroClass >= 0){
				icon = PackClasses.selectIcon( HeroClass.values()[heroClass] );
				add( icon );
			} else if (heroClass == EMPTY && editable){
				icon = Icons.get( Icons.PLUS );
				add( icon );
			}
			sign.text( heroClass == CHOOSING ? "?" : heroClass == EMPTY && !editable ? "-" : "" );
			name.text( bot ? Messages.get( PartySeats.class, "bot" ) : Messages.get( CoopUI.class, "player_short", number + 1 ) );
			name.hardlight( heroClass == EMPTY ? 0x999999 : CoopUI.color( number ) );
			mark.visible = heroClass != EMPTY;
			alpha( alpha );
			layout();
		}

		@Override
		protected void layout() {
			super.layout();
			bg.x = x;
			bg.y = y;
			bg.size( width, height );
			//a line in the player's colour, thicker for the player on this device
			boolean own = number == Net.localHeroIndex;
			mark.size( width - 6, own ? 2 : 1 );
			mark.x = x + 3;
			mark.y = y + height - 3 - mark.height();
			float middle = y + 2 + (height - 12) / 2f;
			if (icon != null){
				icon.x = x + (width - icon.width()) / 2f;
				icon.y = middle - icon.height() / 2f;
				PixelScene.align( icon );
			}
			sign.setPos( x + (width - sign.width()) / 2f, middle - sign.height() / 2f );
			PixelScene.align( sign );
			name.setPos( x + (width - name.width()) / 2f, mark.y - name.height() - 1 );
			PixelScene.align( name );
		}

		private void alpha( float value ){
			alpha = value;
			bg.alpha( value );
			mark.alpha( value );
			if (icon != null) icon.alpha( value * (shown == EMPTY ? 0.7f : 1f) );
			sign.alpha( value );
			name.alpha( value );
		}

		@Override
		protected void onPointerDown() {
			if (!editable || number == 0) return;
			bg.brightness( 1.2f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			bg.resetColor();
			bg.alpha( alpha );
		}

		@Override
		protected void onClick() {
			if (!editable || number == 0 || alpha == 0) return;
			NetHost.Player p = NetHost.player( number );
			if (p == null || p.bot) chooseBot( p );
			else askToRemove( p );
		}

		@Override
		protected String hoverText() {
			return shown >= 0 ? Messages.titleCase( HeroClass.values()[shown].title() ) : null;
		}
	}

	//which hero the bot plays: a new one, or the one which is there already
	private static void chooseBot( final NetHost.Player p ){
		final ArrayList<HeroClass> classes = new ArrayList<>( BotPartner.PLAYS );
		//a game without the network needs at least one bot
		final boolean removable = p != null && (!NetHost.bot || NetHost.players().size() > 1);
		String[] options = new String[classes.size() + (removable ? 1 : 0)];
		for (int i = 0; i < classes.size(); i++) options[i] = Messages.titleCase( classes.get( i ).title() );
		if (removable) options[classes.size()] = Messages.get( PartySeats.class, "remove_bot" );
		ShatteredPixelDungeon.scene().addToFront( new WndOptions( Icons.get( Icons.TALENT ),
				Messages.get( PartySeats.class, "bot_title" ),
				Messages.get( PartySeats.class, "bot_info" ), options ){
			@Override
			protected boolean enabled( int index ) {
				return index >= classes.size() || classes.get( index ).isUnlocked();
			}

			@Override
			protected boolean hasIcon( int index ) {
				return true;
			}

			@Override
			protected Image getIcon( int index ) {
				return index < classes.size() ? PackClasses.selectIcon( classes.get( index ) ) : Icons.get( Icons.CLOSE );
			}

			@Override
			protected void onSelect( int index ) {
				if (index >= classes.size()) NetHost.remove( p );
				else if (p == null) NetHost.addBot( classes.get( index ) );
				else NetHost.setBotClass( p, classes.get( index ) );
			}
		} );
	}

	private static void askToRemove( final NetHost.Player p ){
		ShatteredPixelDungeon.scene().addToFront( new WndOptions( Icons.get( Icons.WARNING ),
				CoopUI.name( p.seat() ),
				Messages.get( PartySeats.class, "remove_info", CoopUI.name( p.seat() ) ),
				Messages.get( PartySeats.class, "remove_yes" ),
				Messages.get( PartySeats.class, "remove_no" ) ){
			@Override
			protected void onSelect( int index ) {
				if (index == 0) NetHost.remove( p );
			}
		} );
	}
}
