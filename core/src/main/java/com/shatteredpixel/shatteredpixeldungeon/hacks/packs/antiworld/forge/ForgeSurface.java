/*
 * Shattered Lab, content pack "Antiworld: Forge of Wishes".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * ForgeSurface: the forge's own terrain drawn over a floor (the fork's magma and molten metal tiles, which were
 * terrains of their own there). The floor keeps which cells are magma or metal; the terrain map below decides what
 * can be walked on (magma is a floor, metal a pit). The molten metal shimmers in four frames, a quarter second each.
 * Examined, a cell of either shows its name and description.
 * ForgeSurface.Glow: the fork's heat glow over the Smith's floor, a soft light on the metal and on the dry floor
 * beside it that pulses slowly; it takes no part in examining.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

public class ForgeSurface extends CustomTilemap {

	public ForgeSurface(){
		texture = Forge.TILES;
	}

	public ForgeSurface( int width, int height ){
		this();
		setRect( 0, 0, width, height );
	}

	protected static ForgeLevel level(){
		return Dungeon.level instanceof ForgeLevel ? (ForgeLevel) Dungeon.level : null;
	}

	public static int frame(){
		return (int) (Game.timeTotal / Forge.METAL_FRAME_TIME) % Forge.METAL_FRAMES;
	}

	//the tile of a cell: molten metal (its frame), magma, or nothing
	public static int tile( ForgeLevel l, int cell, int frame ){
		if (l.metal( cell )) return Forge.TILE_METAL + frame;
		if (l.magma( cell )) return Forge.TILE_MAGMA;
		return -1;
	}

	private boolean animated;

	protected int cell( int x, int y ){
		ForgeLevel l = level();
		return l == null ? -1 : x + tileX + (y + tileY) * l.width();
	}

	@Override
	protected void updateAll( int[] data ){
		ForgeLevel l = level();
		animated = false;
		int f = frame();
		for (int i = 0; i < data.length; i++){
			int c = l == null ? -1 : (i % tileW + tileX) + (i / tileW + tileY) * l.width();
			data[i] = c < 0 || c >= l.length() ? -1 : tile( l, c, f );
			if (c >= 0 && c < l.length() && l.metal( c )) animated = true;
		}
	}

	@Override
	protected boolean updateCell( int cell, int[] data ){
		ForgeLevel l = level();
		if (l == null) return false;
		int i = (cell % l.width() - tileX) + (cell / l.width() - tileY) * tileW;
		if (i < 0 || i >= data.length) return false;
		int t = tile( l, cell, frame() );
		if (l.metal( cell )) animated = true;
		if (data[i] == t) return false;
		data[i] = t;
		return true;
	}

	@Override
	public Tilemap create(){
		if (vis != null && vis.alive) vis.killAndErase();
		vis = new Layer( texture );
		vis.x = tileX * SIZE;
		vis.y = tileY * SIZE;
		vis.map( new int[tileW * tileH], tileW );
		return vis;
	}

	@Override
	public String name( int tileX, int tileY ){
		ForgeLevel l = level();
		int c = cell( tileX, tileY );
		if (l == null || c < 0 || c >= l.length()) return null;
		if (l.metal( c )) return Messages.get( ForgeBossLevel.class, "metal_name" );
		if (l.magma( c )) return Messages.get( ForgeLevel.class, "magma_name" );
		return null;
	}

	@Override
	public String desc( int tileX, int tileY ){
		ForgeLevel l = level();
		int c = cell( tileX, tileY );
		if (l == null || c < 0 || c >= l.length()) return null;
		if (l.metal( c )) return Messages.get( ForgeBossLevel.class, "metal_desc" );
		if (l.magma( c )) return Messages.get( ForgeLevel.class, "magma_desc" );
		return null;
	}

	private class Layer extends Tilemap {

		private int shown = -1;

		Layer( Object tx ){
			super( tx, new TextureFilm( tx, SIZE, SIZE ) );
		}

		@Override
		protected NoosaScript script(){
			//as the game's custom tiles: the floor's lighting applies
			return NoosaScript.get();
		}

		@Override
		public synchronized void updateMap(){
			updateAll( data );
			super.updateMap();
		}

		@Override
		public synchronized void updateMapCell( int cell ){
			if (updateCell( cell, data )) super.updateMap();
		}

		@Override
		public void update(){
			super.update();
			if (animated){
				int f = frame();
				if (f != shown){
					shown = f;
					updateMap();
				}
			}
		}
	}

	// ===== the heat glow =====

	public static class Glow extends CustomTilemap {

		public Glow(){
			texture = Forge.GLOW;
		}

		public Glow( int width, int height ){
			this();
			setRect( 0, 0, width, height );
		}

		//the fork's ForgeGlowTilemap: the metal glows (tile 0); dry floor beside metal gets the glow of its metal
		//sides, north 1, east 2, south 4, west 8 (tile 1 + those)
		public static int tile( ForgeLevel l, int cell ){
			if (l.metal( cell )) return 0;
			int t = l.map[cell];
			if (t != Terrain.EMPTY && t != Terrain.EMPTY_DECO && t != Terrain.EMPTY_SP) return -1;
			int w = l.width(), mask = 0;
			if (cell >= w && l.metal( cell - w )) mask |= 1;
			if (cell % w < w - 1 && l.metal( cell + 1 )) mask |= 2;
			if (cell + w < l.length() && l.metal( cell + w )) mask |= 4;
			if (cell % w > 0 && l.metal( cell - 1 )) mask |= 8;
			return mask == 0 ? -1 : 1 + mask;
		}

		@Override
		protected void updateAll( int[] data ){
			ForgeLevel l = level();
			for (int i = 0; i < data.length; i++){
				int c = l == null ? -1 : (i % tileW + tileX) + (i / tileW + tileY) * l.width();
				data[i] = c < 0 || c >= l.length() ? -1 : tile( l, c );
			}
		}

		@Override
		protected boolean updateCell( int cell, int[] data ){
			//a cell's glow depends on its neighbours: the whole layer is drawn again
			updateAll( data );
			return true;
		}

		@Override
		public Tilemap create(){
			if (vis != null && vis.alive) vis.killAndErase();
			vis = new Light( texture );
			vis.x = tileX * SIZE;
			vis.y = tileY * SIZE;
			vis.map( new int[tileW * tileH], tileW );
			return vis;
		}

		//only a light: examining a cell shows what is under it
		@Override
		public Image image( int tileX, int tileY ){
			return null;
		}

		private class Light extends Tilemap {

			private float phase;

			Light( Object tx ){
				super( tx, new TextureFilm( tx, SIZE, SIZE ) );
				alpha( .32f );
			}

			@Override
			public synchronized void updateMap(){
				updateAll( data );
				super.updateMap();
			}

			@Override
			public synchronized void updateMapCell( int cell ){
				if (updateCell( cell, data )) super.updateMap();
			}

			@Override
			public void update(){
				super.update();
				phase = (phase + Game.elapsed) % (float) (Math.PI * 2 / 2.4);
				alpha( .32f + .065f * (float) Math.sin( phase * 2.4f ) );
			}

			@Override
			public void draw(){
				Blending.setLightMode();
				try {
					super.draw();
				} finally {
					Blending.setNormalMode();
				}
			}
		}
	}
}
