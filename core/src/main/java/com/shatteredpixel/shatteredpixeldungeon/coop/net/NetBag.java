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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.EmoIcon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuickBag;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;

/**
 * Online coop: a small backpack above the hero of every other player who has their backpack open, so everybody
 * knows why nothing happens. Each device tells the others when its backpack opens or closes.
 */
public class NetBag {

	private static boolean sentOpen;
	//by the number of the hero
	private static final boolean[] open = new boolean[Party.MAX_HEROES];
	private static final BagIcon[] icons = new BagIcon[Party.MAX_HEROES];

	//render thread, every frame of the game scene
	public static void update(){
		if (!Net.isOnline()){
			reset();
			return;
		}

		boolean own = GameScene.showingWindow( WndBag.class ) || GameScene.showingWindow( WndQuickBag.class );
		if (own != sentOpen){
			sentOpen = own;
			Bundle b = NetSession.message( "bag" );
			b.put( "open", own );
			NetChat.send( b );
		}

		for (int i = 0; i < icons.length; i++){
			Hero partner = i == Net.localHeroIndex ? null : Party.get( i );
			CharSprite sprite = partner != null && partner.isAlive() ? partner.sprite : null;
			boolean show = open[i] && sprite != null && sprite.visible;
			if (icons[i] != null && (!show || icons[i].parent == null || icons[i].owner() != sprite)){
				icons[i].killAndErase();
				icons[i] = null;
			}
			if (show && icons[i] == null) icons[i] = new BagIcon( sprite );
		}
	}

	public static boolean isOpen( int player ){
		return player >= 0 && player < open.length && open[player];
	}

	public static boolean partnerOpen(){
		for (int i = 0; i < open.length; i++) if (i != Net.localHeroIndex && open[i]) return true;
		return false;
	}

	//another player's backpack opened or closed
	static void received( int player, boolean value ){
		if (player >= 0 && player < open.length) open[player] = value;
	}

	//a new connection: the players tell again once their backpacks open
	public static void reset(){
		sentOpen = false;
		java.util.Arrays.fill( open, false );
	}

	static void reset( int player ){
		open[player] = false;
	}

	private static class BagIcon extends EmoIcon {

		BagIcon( CharSprite owner ){
			super( owner );
			copy( Icons.get( Icons.BACKPACK ) );
			maxSize = 1.15f;
			timeScale = 0.6f;
			x = owner.x + owner.width - width / 2;
			y = owner.y - height;
		}

		CharSprite owner(){
			return owner;
		}

		@Override
		protected PointF centerPoint(){
			//like the other icons above characters: up and left, centered at the bottom-left
			return new PointF( 2.5f + 0.25f*width(), 2.5f + 0.75f*height() );
		}
	}
}
