/*
 * Shattered Lab, content pack "Warped: wands, rings, artifacts & bombs".
 * RitualTiles: from Warped Pixel Dungeon (GabriWar, GPLv3), its WarpedRoomTiles: the one-cell pictures of the
 * ritual rooms (only their two rows of the fork's sheet are taken).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.arcana;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

public class RitualTiles {

	public static final String TEXTURE = "environment/packs/warped_arcana/rituals.png";

	//each asleep and then lit (lit = asleep + 1)
	public static final int SKULL_PILE    = 0;
	public static final int PACT_ALTAR    = 2;
	public static final int RITUAL_PIT    = 4;
	public static final int BLOOD_OBELISK = 6;
	public static final int CANDLE        = 8;
	public static final int SIGIL         = 9;

	//a single cell of furniture or floor art; key names its strings: <key>_name and <key>_desc
	public static class Deco extends CustomTilemap {

		{
			texture = TEXTURE;
			tileW = tileH = 1;
		}

		public int frame = 0;
		public String key = "";

		protected int currentFrame() {
			return frame;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[]{currentFrame()}, 1);
			return v;
		}

		@Override
		public String name(int tileX, int tileY) {
			return key.isEmpty() ? null : Messages.get(RitualTiles.class, key + "_name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return key.isEmpty() ? null : Messages.get(RitualTiles.class, key + "_desc");
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("frame", frame);
			bundle.put("key", key);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			frame = bundle.getInt("frame");
			key = bundle.getString("key");
		}
	}

	//a cell with two faces; its text follows the face too: <key>_on_desc once it is lit
	public static class Switch extends Deco {

		public boolean on = false;

		@Override
		protected int currentFrame() {
			return on ? frame + 1 : frame;
		}

		public void set(boolean value) {
			if (on == value) return;
			on = value;
			Game.runOnRenderThread(() -> {
				if (vis != null && vis.alive) vis.map(new int[]{currentFrame()}, 1);
			});
		}

		@Override
		public String desc(int tileX, int tileY) {
			if (key.isEmpty()) return null;
			return Messages.get(RitualTiles.class, key + (on ? "_on_desc" : "_desc"));
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("on", on);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			on = bundle.getBoolean("on");
		}
	}

	//lays a picture on a cell while a room is being painted
	public static void place(Level level, int cell, int frame, String key, boolean twoFaced) {
		Deco deco = twoFaced ? new Switch() : new Deco();
		deco.frame = frame;
		deco.key = key;
		deco.pos(cell, level);
		level.customTiles.add(deco);
	}

	//the two-faced tile lying on a cell, if there is one (rooms of older saves have none)
	public static Switch switchAt(Level level, int cell) {
		int x = cell % level.width(), y = cell / level.width();
		for (CustomTilemap tile : level.customTiles) {
			if (tile instanceof Switch && tile.tileX == x && tile.tileY == y) return (Switch) tile;
		}
		return null;
	}

	public static void light(Level level, int cell) {
		Switch tile = switchAt(level, cell);
		if (tile != null) tile.set(true);
	}
}
