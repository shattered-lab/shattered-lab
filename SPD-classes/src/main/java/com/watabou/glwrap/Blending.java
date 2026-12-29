/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.watabou.glwrap;

import com.badlogic.gdx.Gdx;

public class Blending {
	
	public static void useDefault(){
		enable();
		setNormalMode();
	}
	
	public static void enable(){
		Gdx.gl.glEnable( Gdx.gl.GL_BLEND );
	}
	
	public static void disable(){
		Gdx.gl.glDisable( Gdx.gl.GL_BLEND );
	}
	
	//SHD: only what shines is drawn, or only the rest (the dungeon light, hacks/light). ALL is the game as it is
	public static final int ALL = 0, SHINING = 1, REST = 2, TEXT = 3;
	private static int only = ALL;
	private static boolean shone, wrote;

	/** Returns whether there was anything that shines since the last time. */
	public static boolean only( int what ){
		boolean before = shone;
		shone = false;
		only = what;
		Gdx.gl.glColorMask( true, true, true, true );
		setNormalMode();
		return before;
	}

	/** Whether something isn't drawn now anyway. */
	public static boolean skips( boolean shines, boolean empty ){
		if (only == ALL) return false;
		if (empty || only == TEXT) return true;
		if (shines) shone = true;
		return only == (shines ? REST : SHINING);
	}

	/** Text is drawn on its own, as it can't be read in a picture with the pixels of the map. Returns whether to go on. */
	public static boolean text( boolean begins ){
		if (only == ALL) return true;
		if (only != TEXT) {
			wrote = true;
			return false;
		}
		Gdx.gl.glColorMask( begins, begins, begins, begins );
		return true;
	}

	/** Returns whether there was text that has to be drawn on its own since the last time. */
	public static boolean wrote(){
		boolean before = wrote;
		wrote = false;
		return before;
	}

	private static void mask( boolean shines ){
		boolean draws = !skips( shines, false );
		Gdx.gl.glColorMask( draws, draws, draws, draws );
	}

	//in this mode colors overwrite eachother, based on alpha value
	public static void setNormalMode(){
		if (only != ALL) { //SHD
			mask( false );
			//the picture this goes to is drawn over others later on, so it has to know how solid it is
			Gdx.gl.glBlendFuncSeparate( Gdx.gl.GL_SRC_ALPHA, Gdx.gl.GL_ONE_MINUS_SRC_ALPHA, Gdx.gl.GL_ONE, Gdx.gl.GL_ONE_MINUS_SRC_ALPHA );
			return;
		}
		Gdx.gl.glBlendFunc( Gdx.gl.GL_SRC_ALPHA, Gdx.gl.GL_ONE_MINUS_SRC_ALPHA );
	}
	
	//in this mode colors add to eachother, eventually reaching pure white
	public static void setLightMode(){
		if (only != ALL) mask( true ); //SHD
		Gdx.gl.glBlendFunc( Gdx.gl.GL_SRC_ALPHA, Gdx.gl.GL_ONE );
	}
	
}
