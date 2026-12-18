/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * ForgeLevel: floors 16 to 19 of the rat route, the Forge of Wishes (the fork's ForgeLevel, on the parts of its
 * RatCityLevel it uses). A 45x45 floor in gold tiles: an open ring round a furnace pit (a disk of radius 12), and
 * five halls on each side, open to the ring, with a door tile in the middle of each; the stairs up are in the
 * middle south hall, the stairs down in the middle north one. One floor tile in twelve is decorated, one wall in
 * five above a floor. On three floors in five a north hall is a forge room (ForgeRooms). 12 monsters on floor 16,
 * one more each floor down, none within 5 cells of the stairs up, plus 4 random items. A fall into the furnace lands
 * on this floor again, on a random free cell, and an item that falls in lands by the stairs up. The first floor's
 * stairs up lead to the way on of the Gnome Wizard's hall; the first arrival shows the fork's intro.
 * Magma (the smelter's) is a floor that sets anyone walking on it on fire (not fliers).
 * Changes from the fork: the Indor shards and mask shards it sometimes dropped here are not loot in this game
 * (the shards are in the Library), and its harder difficulties are cut. The forge's monsters can be champions
 * and mutated, as the game's monsters are.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ForgeLevel extends Level implements Branches.LocalFall {

	{
		color1 = Forge.COLOR1;
		color2 = Forge.COLOR2;
	}

	//the fork's region intro, shown once, on the first arrival on the first floor
	private boolean introShown;

	//the forge room: its left wall (-1: none) and kind
	private int roomLeft = -1;
	private ForgeRooms.Kind roomKind;

	//the smelter's magma
	protected boolean[] magma = new boolean[0];

	@Override
	public String tilesTex(){
		return Forge.TILES;
	}

	@Override
	public String waterTex(){
		return Assets.Environment.WATER_CITY;
	}

	@Override
	public void playLevelMusic(){
		Forge.playMusic( false );
	}

	// ===== the forge's terrain =====

	public boolean magma( int cell ){
		return cell >= 0 && cell < magma.length && magma[cell];
	}

	//molten metal, only on the Smith's floor
	public boolean metal( int cell ){
		return false;
	}

	void setMagma( int cell ){
		if (magma.length != length()) magma = new boolean[length()];
		magma[cell] = true;
		map[cell] = Terrain.CUSTOM_DECO_EMPTY;
	}

	// ===== the forge room =====

	void setRoom( int left, ForgeRooms.Kind kind ){
		roomLeft = left;
		roomKind = kind;
	}

	public int roomLeft(){
		return roomLeft;
	}

	public ForgeRooms.Kind roomKind(){
		return roomKind;
	}

	public int roomDoor(){
		return roomLeft < 0 ? -1 : roomLeft + 3 + ForgeRooms.BOTTOM * width();
	}

	//inside the forge room's walls
	public boolean inRoom( int cell ){
		if (roomLeft < 0 || cell < 0 || cell >= length()) return false;
		int x = cell % width(), y = cell / width();
		return x > roomLeft && x < roomLeft + 6 && y > ForgeRooms.TOP && y < ForgeRooms.BOTTOM;
	}

	// ===== building =====

	protected void stairs( int entry, int exit ){
		map[entry] = Terrain.ENTRANCE;
		map[exit] = Terrain.EXIT;
		transitions.add( new LevelTransition( this, entry, LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT ) );
	}

	@Override
	protected boolean build(){
		feeling = Feeling.NONE;
		setSize( ForgeRules.W, ForgeRules.W );
		magma = new boolean[length()];
		roomLeft = -1;
		roomKind = null;
		Painter.fill( this, 8, 8, 29, 29, Terrain.EMPTY );
		for (int p = 0; p < length(); p++) if (ForgeRules.hole( p % width(), p / width() )) map[p] = Terrain.CHASM;
		//five halls on each side, open to the ring, with a door tile in the middle
		for (int i = 9; i <= 33; i += 6){
			Painter.fill( this, i, 2, 5, 6, Terrain.EMPTY );
			map[i + 2 + 7 * width()] = Terrain.DOOR;
			Painter.fill( this, i, 37, 5, 6, Terrain.EMPTY );
			map[i + 2 + 37 * width()] = Terrain.DOOR;
			Painter.fill( this, 2, i, 6, 5, Terrain.EMPTY );
			map[7 + (i + 2) * width()] = Terrain.DOOR;
			Painter.fill( this, 37, i, 6, 5, Terrain.EMPTY );
			map[37 + (i + 2) * width()] = Terrain.DOOR;
		}
		decorateForge();
		stairs( 22 + 39 * width(), 22 + 5 * width() );
		ForgeRooms.add( this );
		for (boolean m : magma){
			if (m){
				customTiles.add( new ForgeSurface( width(), height() ) );
				break;
			}
		}
		return true;
	}

	protected void decorateForge(){
		for (int p = width(); p < length() - width(); p++){
			if (!insideMap( p )) continue;
			if (map[p] == Terrain.EMPTY && Random.Int( 12 ) == 0) map[p] = Terrain.EMPTY_DECO;
			else if (map[p] == Terrain.WALL && (map[p + width()] == Terrain.EMPTY || map[p + width()] == Terrain.EMPTY_DECO) && Random.Int( 5 ) == 0)
				map[p] = Terrain.WALL_DECO;
		}
	}

	@Override
	public void buildFlagMaps(){
		super.buildFlagMaps();
		for (int i = 0; i < length() && i < magma.length; i++) if (magma[i]) avoid[i] = true;
	}

	@Override
	public void updateCellFlags( int cell ){
		super.updateCellFlags( cell );
		if (magma( cell )) avoid[cell] = true;
	}

	// ===== monsters and items (the fork's RatCityLevel) =====

	@Override
	public Mob createMob(){
		return Forge.createMob();
	}

	@Override
	public int mobLimit(){
		return 12 + Dungeon.depth - Forge.FIRST;
	}

	private boolean onStairs( int p ){
		//by this floor's own width: while a floor is built Dungeon.level is not this floor yet
		for (LevelTransition t : transitions) if (t.inside( cellToPoint( p ) )) return true;
		return false;
	}

	protected ArrayList<Integer> freeCells( boolean avoidEntry, boolean avoidHeaps ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int p = 0; p < length(); p++){
			if (insideMap( p ) && !inRoom( p ) && passable[p] && !pit[p] && findMob( p ) == null && !onStairs( p )
					&& (!avoidHeaps || heaps.get( p ) == null) && (!avoidEntry || distance( p, entrance() ) >= 5)) cells.add( p );
		}
		return cells;
	}

	@Override
	protected void createMobs(){
		ArrayList<Integer> cells = freeCells( true, false );
		Random.shuffle( cells );
		for (int i = 0; i < mobLimit() && !cells.isEmpty(); i++){
			Mob m = createMob();
			int index = cells.size() - 1;
			if (Char.hasProp( m, Char.Property.LARGE )) while (index >= 0 && !openSpace[cells.get( index )]) index--;
			if (index >= 0){
				m.pos = cells.remove( index );
				mobs.add( m );
			}
		}
	}

	@Override
	protected void createItems(){
		ArrayList<Integer> cells = freeCells( false, true );
		Random.shuffle( cells );
		ArrayList<Item> items = new ArrayList<>( itemsToSpawn );
		for (int i = 0; i < 4; i++) items.add( Generator.random() );
		for (Item item : items) if (item != null && !cells.isEmpty()) drop( item, cells.remove( cells.size() - 1 ) );
		itemsToSpawn.clear();
	}

	//monsters never come back in or wander into the forge room
	@Override
	public int randomRespawnCell( Char ch ){
		int cell;
		int count = 0;
		do {
			if (++count > 30) return -1;
			cell = Random.Int( length() );
		} while ((Dungeon.level == this && heroFOV[cell])
				|| !passable[cell]
				|| inRoom( cell )
				|| (Char.hasProp( ch, Char.Property.LARGE ) && !openSpace[cell])
				|| Actor.findChar( cell ) != null);
		return cell;
	}

	@Override
	public int randomDestination( Char ch ){
		int cell;
		do {
			cell = Random.Int( length() );
		} while (!passable[cell] || inRoom( cell ) || (Char.hasProp( ch, Char.Property.LARGE ) && !openSpace[cell]));
		return cell;
	}

	//a fall into the furnace lands on a free cell of this floor
	@Override
	public int fallCell( boolean fallIntoPit ){
		ArrayList<Integer> cells = freeCells( false, false );
		return cells.isEmpty() ? entrance() : Random.element( cells );
	}

	//an item that falls into the furnace lands by the stairs up, as on every floor of the forge
	@Override
	public Heap drop( Item item, int cell ){
		if (Dungeon.level == this && cell >= 0 && cell < length() && pit[cell]) cell = entrance();
		return super.drop( item, cell );
	}

	//magma sets anyone walking on it on fire
	@Override
	public void occupyCell( Char ch ){
		if (!ch.flying && magma( ch.pos ) && !ch.isImmune( Burning.class )) Buff.affect( ch, Burning.class ).reignite( ch );
		super.occupyCell( ch );
	}

	@Override
	public Group addVisuals(){
		super.addVisuals();
		if (Dungeon.level == this) Forge.loadSounds();
		if (!introShown && Dungeon.depth == Forge.FIRST && Dungeon.level == this && !(this instanceof ForgeBossLevel)){
			introShown = true;
			final String text = Messages.get( ForgeLevel.class, "intro" );
			Game.runOnRenderThread( () -> GameScene.show( new WndStory( text ) ) );
		}
		return visuals;
	}

	private static final String INTRO = "intro_shown", ROOM = "forge_room", KIND = "forge_room_kind", MAGMA = "magma";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( INTRO, introShown );
		bundle.put( ROOM, roomLeft );
		if (roomKind != null) bundle.put( KIND, roomKind );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < magma.length; i++) if (magma[i]) cells.add( i );
		int[] out = new int[cells.size()];
		for (int i = 0; i < out.length; i++) out[i] = cells.get( i );
		bundle.put( MAGMA, out );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		introShown = bundle.getBoolean( INTRO );
		roomLeft = bundle.contains( ROOM ) ? bundle.getInt( ROOM ) : -1;
		roomKind = bundle.contains( KIND ) ? bundle.getEnum( KIND, ForgeRooms.Kind.class ) : null;
		magma = new boolean[length()];
		if (bundle.contains( MAGMA )) for (int c : bundle.getIntArray( MAGMA )) if (c >= 0 && c < magma.length) magma[c] = true;
		//the flags were built before the magma was known
		for (int i = 0; i < magma.length; i++) if (magma[i]) avoid[i] = true;
	}
}
