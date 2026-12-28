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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;
import com.watabou.utils.StateTree;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.TreeMap;

/**
 * Online client: most states of the host only differ in the characters from the one before, or not at all. The floor
 * and the rest of the game don't have to be loaded again then, so the picture doesn't stop while a hero walks.
 *
 * Only used on the render thread.
 */
public class StateDiff {

	public enum Kind {
		NOTHING, CHARS, ALL
	}

	//names as in Dungeon, Actor, Item, Statistics and Level
	private static final HashSet<String> GAME_CHARS = new HashSet<>( Arrays.asList(
			"hero", "coop_partners", "coop_acting", "duration", "nextid", "next_item_id" ) );
	private static final HashSet<String> LEVEL_CHARS = new HashSet<>( Arrays.asList(
			"mobs", "blobs", "visited", "mapped" ) );
	private static final String LEVEL = "level", BLOBS = "blobs", CLASS_NAME = "__className";

	private static StateTree.Node game, level;
	private static Level appliedTo;
	private static boolean sameBlobs;

	/** Something was changed here since the last state, e.g. a character moved by an event. */
	public static boolean touched = false;

	/** The state which is shown now, null while it isn't certain. */
	public static void applied( StateTree.Node gameTree, StateTree.Node levelTree ){
		game = gameTree;
		level = levelTree;
		appliedTo = gameTree == null ? null : Dungeon.level;
		if (gameTree != null) touched = false;
	}

	public static Kind compare( StateTree.Node gameTree, StateTree.Node levelTree ){
		if (game == null || level == null || appliedTo == null || appliedTo != Dungeon.level) return Kind.ALL;
		StateTree.Obj was = floor( level ), is = floor( levelTree );
		if (was == null || is == null || !(game instanceof StateTree.Obj) || !(gameTree instanceof StateTree.Obj)) return Kind.ALL;
		HashSet<String> changed = changed( (StateTree.Obj) game, (StateTree.Obj) gameTree );
		HashSet<String> changedFloor = changed( was, is );
		sameBlobs = !changedFloor.contains( BLOBS );
		if (changed.isEmpty() && changedFloor.isEmpty() && !touched) return Kind.NOTHING;
		if (!GAME_CHARS.containsAll( changed ) || !LEVEL_CHARS.containsAll( changedFloor )
				//placeholders of old saves are restored after the heroes
				|| ((StateTree.Obj) gameTree).get( "placements" ) != null
				|| !plain( Dungeon.level )
				|| !sameBlobs && (blocks( was ) || blocks( is ))) return Kind.ALL;
		return Kind.CHARS;
	}

	/** Loads the characters, gases and explored cells, the floor stays. Only right after {@link #compare}. */
	public static void applyChars( StateTree.Node gameTree, StateTree.Node levelTree ){
		Level floor = Dungeon.level;
		StateTree.Obj is = floor( levelTree );

		TreeMap<String, StateTree.Node> chars = new TreeMap<>();
		for (String key : GAME_CHARS) put( chars, key, ((StateTree.Obj) gameTree).get( key ) );
		for (Map.Entry<String, StateTree.Node> e : ((StateTree.Obj) gameTree).toMap().entrySet()){
			if (e.getKey().startsWith( "coop_" )) chars.put( e.getKey(), e.getValue() );
		}
		TreeMap<String, StateTree.Node> parts = new TreeMap<>();
		for (String key : LEVEL_CHARS) put( parts, key, is.get( key ) );
		Bundle bundle = Bundle.fromTreeToRead( StateTree.Obj.of( parts ) );

		try {
			//as while loading: the characters must not look at the old floor
			Dungeon.loadCharacters( Bundle.fromTree( StateTree.Obj.of( chars ) ) );
			floor.visited = bundle.getBooleanArray( "visited" );
			floor.mapped = bundle.getBooleanArray( "mapped" );
			floor.mobs.clear();
			for (Bundlable m : bundle.getCollection( "mobs" )) if (m != null) floor.mobs.add( (Mob) m );
			if (!sameBlobs){
				floor.blobs.clear();
				for (Bundlable b : bundle.getCollection( BLOBS )) if (b != null) floor.blobs.put( ((Blob) b).getClass(), (Blob) b );
			}
		} finally {
			Dungeon.level = floor;
		}
		Dungeon.applyClientLevel( floor );
	}

	private static void put( TreeMap<String, StateTree.Node> to, String key, StateTree.Node node ){
		if (node != null) to.put( key, node );
	}

	private static StateTree.Obj floor( StateTree.Node levelTree ){
		StateTree.Node l = levelTree instanceof StateTree.Obj ? ((StateTree.Obj) levelTree).get( LEVEL ) : null;
		return l instanceof StateTree.Obj ? (StateTree.Obj) l : null;
	}

	private static boolean same( StateTree.Node a, StateTree.Node b ){
		return a == null ? b == null : a.equals( b );
	}

	private static HashSet<String> changed( StateTree.Obj a, StateTree.Obj b ){
		HashSet<String> result = new HashSet<>();
		if (a == b) return result;
		TreeMap<String, StateTree.Node> was = a.toMap(), is = b.toMap();
		HashSet<String> keys = new HashSet<>( was.keySet() );
		keys.addAll( is.keySet() );
		for (String key : keys) if (!same( was.get( key ), is.get( key ) )) result.add( key );
		return result;
	}

	//boss floors and the like keep references to their characters
	private static final HashMap<Class<?>, Boolean> plain = new HashMap<>();

	private static boolean plain( Level l ){
		Boolean known = plain.get( l.getClass() );
		if (known == null){
			try {
				Class<?> c = l.getClass().getMethod( "restoreFromBundle", Bundle.class ).getDeclaringClass();
				known = c == Level.class || c == RegularLevel.class || c == LibraryLevel.class;
			} catch (Exception e){
				known = false;
			}
			plain.put( l.getClass(), known );
		}
		return known;
	}

	//webs and walls of light are part of the terrain
	private static final HashMap<String, Boolean> blocking = new HashMap<>();

	private static boolean blocks( StateTree.Obj floor ){
		StateTree.Node all = floor.get( BLOBS );
		if (!(all instanceof StateTree.Arr)) return false;
		for (int i = 0; i < ((StateTree.Arr) all).size(); i++){
			StateTree.Node blob = ((StateTree.Arr) all).get( i );
			StateTree.Node name = blob instanceof StateTree.Obj ? ((StateTree.Obj) blob).get( CLASS_NAME ) : null;
			if (!(name instanceof StateTree.Value) || ((StateTree.Value) name).asString() == null) return true;
			String cl = ((StateTree.Value) name).asString();
			Boolean known = blocking.get( cl );
			if (known == null){
				try {
					known = Reflection.forName( cl ).getMethod( "onBuildFlagMaps", Level.class ).getDeclaringClass() != Blob.class;
				} catch (Exception e){
					known = true;
				}
				blocking.put( cl, known );
			}
			if (known) return true;
		}
		return false;
	}
}
