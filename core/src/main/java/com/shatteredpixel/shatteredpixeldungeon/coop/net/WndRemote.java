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
package com.shatteredpixel.shatteredpixeldungeon.coop.net;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ButtonPane;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Visual;
import com.watabou.utils.Bundle;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;

import java.util.ArrayList;

/**
 * A copy of a window which is open on the host for this player (4.2).
 * It only draws what the host sends, what the player does with it is sent back to the host.
 */
public class WndRemote extends Window {

	private final int id;
	private int buttonCount;

	private final Group visuals = new Group();
	private final Group controls = new Group();
	private final ArrayList<RemotePane> panes = new ArrayList<>();
	private String shownControls = "";

	public WndRemote( final int id, Bundle wnd ){
		super();
		this.id = id;

		//the host's frame is part of the received visuals
		chrome.visible = false;
		add( visuals );
		add( controls );
		show( wnd );
	}

	/** Shows the window in its new state. Lists keep their position, and a finger which is down keeps its button. */
	public void show( Bundle wnd ){
		fit( wnd );

		wipe( visuals );
		drawInto( visuals, wnd );

		Bundle[] lists = array( wnd, WindowCodec.PANES );
		String now = layout( wnd, lists );
		if (!now.equals( shownControls )){
			shownControls = now;
			float[] scrolls = scrolls();
			wipe( controls );
			panes.clear();
			buttonCount = 0;
			addControls( controls, wnd );
			for (int i = 0; i < lists.length; i++){
				RemotePane pane = new RemotePane( lists[i] );
				panes.add( pane );
				controls.add( pane );
				pane.show( lists[i], i < scrolls.length ? scrolls[i] : 0 );
			}
		} else {
			for (int i = 0; i < lists.length; i++) panes.get( i ).show( lists[i], panes.get( i ).scroll() );
		}
	}

	private static void wipe( Group group ){
		for (Gizmo g : group.membersCopy()){
			if (g != null) g.destroy();
		}
		group.clear();
	}

	//the window is as large as on the host. If that is too much for this screen, it is drawn smaller
	private void fit( Bundle wnd ){
		float[] cam = wnd.getFloatArray( WindowCodec.CAMERA );
		RectF insets = Game.platform.getSafeInsets( PlatformSupport.INSET_BLK );
		float screenW = Game.width - insets.left - insets.right;
		float screenH = Game.height - insets.top - insets.bottom;

		camera.zoom = Math.min( PixelScene.defaultZoom, Math.min( screenW / cam[0], screenH / cam[1] ) );
		resize( wnd.getInt( WindowCodec.WIDTH ), wnd.getInt( WindowCodec.HEIGHT ) );
		//tabs stick out of the frame
		camera.resize( (int) cam[0], (int) cam[1] );
		camera.scroll.set( cam[2], cam[3] );
		camera.x = (int) (insets.left + (screenW - camera.screenWidth()) / 2);
		camera.y = (int) (insets.top + (screenH - camera.screenHeight()) / 2);
		shadow.boxRect( camera.x / PixelScene.defaultZoom, camera.y / PixelScene.defaultZoom,
				chrome.width() * camera.zoom / PixelScene.defaultZoom, chrome.height * camera.zoom / PixelScene.defaultZoom );
	}

	private static Bundle[] array( Bundle b, String key ){
		Bundle[] result = b.contains( key ) ? b.getBundleArray( key ) : null;
		return result != null ? result : new Bundle[0];
	}

	//where the controls are, without what they show
	private static String layout( Bundle wnd, Bundle[] lists ){
		StringBuilder s = new StringBuilder();
		for (String key : new String[]{ WindowCodec.BUTTONS, WindowCodec.SLIDERS, WindowCodec.AREAS }){
			for (Bundle b : array( wnd, key )) s.append( b ).append( ';' );
			s.append( '|' );
		}
		for (Bundle b : lists){
			for (String key : new String[]{ "x", "y", "w", "h" }) s.append( b.getFloat( key ) ).append( ',' );
		}
		return s.toString();
	}

	private void drawInto( Group group, Bundle layer ){
		for (Bundle v : array( layer, WindowCodec.VISUALS )){
			Visual vis = WindowCodec.decodeVisual( v, PixelScene.pixelFont, camera.zoom );
			if (vis == null) continue;
			group.add( vis );
			PixelScene.align( vis );
		}
	}

	private void addControls( Group group, Bundle layer ){
		for (Bundle a : array( layer, WindowCodec.AREAS )) group.add( new RemoteArea( a ) );
		for (Bundle b : array( layer, WindowCodec.BUTTONS )){
			buttonCount++;
			RemoteButton button = new RemoteButton( b );
			group.add( button );
			button.setRect( b.getFloat( "x" ), b.getFloat( "y" ), b.getFloat( "w" ), b.getFloat( "h" ) );
		}
		for (Bundle s : array( layer, WindowCodec.SLIDERS )){
			RemoteSlider slider = new RemoteSlider( s );
			group.add( slider );
			slider.setRect( s.getFloat( "x" ), s.getFloat( "y" ), s.getFloat( "w" ), s.getFloat( "h" ) );
		}
	}

	//how far the lists are scrolled, the host needs it when the window is built again
	private float[] scrolls(){
		float[] result = new float[panes.size()];
		for (int i = 0; i < result.length; i++) result[i] = panes.get( i ).scroll();
		return result;
	}

	private void send( String what, int... values ){
		NetClient.windowInput( id, what, values, scrolls() );
	}

	private class RemoteButton extends Button {

		private final int index;
		private final boolean hold;

		RemoteButton( Bundle b ){
			super();
			index = b.getInt( "i" );
			hold = b.getBoolean( "l" );
		}

		@Override
		protected void onClick() {
			send( "btn", index );
		}

		@Override
		protected boolean onLongClick() {
			if (hold) send( "hold", index );
			return hold;
		}
	}

	private class RemoteArea extends PointerArea {

		private final int index;

		RemoteArea( Bundle b ){
			super( b.getFloat( "x" ), b.getFloat( "y" ), b.getFloat( "w" ), b.getFloat( "h" ) );
			index = b.getInt( "i" );
			if (b.getBoolean( "full" )){
				camera = PixelScene.uiCamera;
				x = y = 0;
				width = camera.width;
				height = camera.height;
			}
		}

		@Override
		protected void onClick( PointerEvent event ) {
			send( "area", index );
		}
	}

	private class RemoteSlider extends OptionSlider {

		private final int index;

		RemoteSlider( Bundle b ){
			this( b, b.getStringArray( "t" ), b.getIntArray( "r" ) );
		}

		private RemoteSlider( Bundle b, String[] texts, int[] range ){
			super( texts[0], texts[1], texts[2], range[0], range[1] );
			index = b.getInt( "i" );
			setSelectedValue( range[2] );
			enable( b.getBoolean( "on" ) );
		}

		@Override
		protected void onChange() {
			send( "slide", index, getSelectedValue() );
		}
	}

	//a list which is scrolled on this device, taps go to the host in the coordinates of its content
	private class RemotePane extends ButtonPane {

		private final int index;
		private final Group shown = new Group(), touch = new Group();
		private Bundle[] buttons = new Bundle[0];
		private String shownButtons = null;
		private float reported;

		RemotePane( Bundle b ){
			super();
			index = b.getInt( "i" );
			content.add( shown );
			content.add( touch );
			content.camera.zoom = WndRemote.this.camera.zoom;
		}

		void show( Bundle b, float scroll ){
			content.setSize( b.getFloat( "cw" ), b.getFloat( "ch" ) );
			wipe( shown );
			drawInto( shown, b );

			buttons = array( b, WindowCodec.BUTTONS );
			StringBuilder now = new StringBuilder();
			for (String key : new String[]{ WindowCodec.BUTTONS, WindowCodec.SLIDERS, WindowCodec.AREAS }){
				for (Bundle c : array( b, key )) now.append( c ).append( ';' );
			}
			if (!now.toString().equals( shownButtons )){
				shownButtons = now.toString();
				wipe( touch );
				addControls( touch, b );
			}

			setRect( b.getFloat( "x" ), b.getFloat( "y" ), b.getFloat( "w" ), b.getFloat( "h" ) );
			scrollTo( 0, b.contains( "to" ) ? b.getFloat( "to" ) : scroll );
			reported = scroll();
		}

		float scroll(){
			return content.camera.scroll.y;
		}

		@Override
		public synchronized void update() {
			super.update();
			//only the part of a long list around the visible one is here, the host sends the next in time
			if (Math.abs( scroll() - reported ) > height){
				reported = scroll();
				send( "scroll" );
			}
		}

		@Override
		public void onClick( float x, float y ) {
			for (Bundle b : buttons){
				if (x >= b.getFloat( "x" ) && x < b.getFloat( "x" ) + b.getFloat( "w" )
						&& y >= b.getFloat( "y" ) && y < b.getFloat( "y" ) + b.getFloat( "h" )) return;
			}
			send( "tap", index, Math.round( x * 10 ), Math.round( y * 10 ) );
		}
	}

	@Override
	public void onBackPressed() {
		send( "back" );
	}

	//testing (coop autopilot): clicks a button like a player, false if there is no such button
	public boolean clickButton( int index ){
		if (index < 0 || index >= buttonCount) return false;
		send( "btn", index );
		return true;
	}

	//testing: taps into a list like a player, or scrolls it
	public void tapPane( int pane, float x, float y ){
		panes.get( pane ).onClick( x, y );
	}

	public void scrollPane( int pane, float y ){
		panes.get( pane ).scrollTo( 0, y );
	}
}
