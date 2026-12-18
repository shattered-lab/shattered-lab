/*
 * Shattered Lab
 * Mod rule from Warped Pixel Dungeon (GabriWar): a bigger backpack, 49 slots instead of 20 (as in
 * Warped today). The inventory pane grows to show every slot, in as many columns as the screen has room
 * for; the bag window adds columns and shrinks its slots until every slot and the bag tabs fit the screen.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;

public class BigBackpack extends ModRule {

	public static final String ID = "warped_big_backpack";

	public static final int BACKPACK = 49;
	private static final int VANILLA = 20;

	@Override
	public String id(){
		return ID;
	}

	//slots added to the backpack
	public static int extra(){
		return ModRules.on(ID) ? BACKPACK - VANILLA : 0;
	}

	//a slot count of the vanilla layouts, grown by the extra slots
	public static int slots(int vanilla){
		return vanilla + extra();
	}

	//other bags keep their own size: only the backpack shows the extra slots
	public static boolean slotShown(int slot, boolean backpack){
		return backpack || slot < VANILLA;
	}

	//---- inventory pane (large interface): same slot size, more columns and rows
	private static final int SLOT = 18, PANE_PAD = 7, PANE_ROWS_BASE = 2, ROW = 25, HEIGHT_BASE = 82;
	//the status pane takes the bottom left of the large interface: 160 px of bars, then its buff row and
	//busy icon up to 173 px (the vanilla pane, 187 px wide, fits the narrowest 360 px screen beside it)
	private static final int PANE_RESERVE_H = 60, PANE_RESERVE_W = 173;

	private static int paneCols(int vanillaWidth, int slots){
		int cols = (vanillaWidth - PANE_PAD) / SLOT;
		int camH = PixelScene.uiCamera != null ? PixelScene.uiCamera.height : 0;
		int camW = PixelScene.uiCamera != null ? PixelScene.uiCamera.width : 0;
		int maxW = PixelScene.landscape() ? camW - PANE_RESERVE_W : camW - 4;
		for (int c = cols; ; c++){
			int rows = Math.max(PANE_ROWS_BASE, (slots + c - 1) / c);
			boolean fitsH = HEIGHT_BASE + (rows - PANE_ROWS_BASE) * ROW <= camH - PANE_RESERVE_H;
			if (fitsH && c >= cols) return c;
			if (PANE_PAD + SLOT * (c + 1) > maxW || c > 60) return c;
		}
	}

	public static int paneWidth(int vanilla, int slots){
		if (extra() == 0) return vanilla;
		return Math.max(vanilla, PANE_PAD + SLOT * paneCols(vanilla, slots));
	}

	public static int paneHeight(int vanillaWidth, int vanilla, int slots){
		if (extra() == 0) return vanilla;
		int rows = Math.max(PANE_ROWS_BASE, (slots + paneCols(vanillaWidth, slots) - 1) / paneCols(vanillaWidth, slots));
		return vanilla + (rows - PANE_ROWS_BASE) * ROW;
	}

	//---- bag window: slot size and columns so that every slot and the bag tabs fit the screen
	private static final int TITLE = 14, EDGE = 2;

	//{columns, rows, slot width, slot height} of the bag window (vanilla lays out 25 slots in every bag).
	//chromeW is the frame width, chromeH the height of the frame top plus the bag tabs under the slots.
	//Use square cells and leave room to see the dungeon above and below a tall window.
	public static int[] windowFit(int cols, int slotW, int slotH, int chromeW, int chromeH){
		int total = slots(25);
		if (extra() == 0) return new int[]{cols, (total + cols - 1) / cols, slotW, slotH};
		float zoom = PixelScene.uiCamera.zoom;
		RectF in = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		//the window is centred on the whole screen, so a cutout on one side takes the room on both
		int camW = PixelScene.uiCamera.width - 2 * (int) Math.ceil(Math.max(in.left, in.right) / zoom);
		int camH = PixelScene.uiCamera.height - 2 * (int) Math.ceil(Math.max(in.top, in.bottom) / zoom);
		int roomW = camW - chromeW - 2 * EDGE;
		int roomH = camH - chromeH - TITLE - 2 * EDGE;
		return compactGrid(total, cols, Math.min(20, Math.min(slotW, slotH)), roomW, roomH);
	}

	private static int[] compactGrid(int total, int cols, int cap, int roomW, int roomH){
		int[] best = null;
		for (int c = cols; c <= total; c++){
			int rows = (total + c - 1) / c;
			int size = Math.min(cap, Math.min((roomW + 1) / c - 1, (roomH + 1) / rows - 1));
			if (best == null || size > best[2] || size == best[2] && rows < best[1] && rows >= c){
				best = new int[]{c, rows, size, size};
			}
		}
		return best;
	}

	//columns of the bag window with the standard frame (6 px margins, 25 px tabs)
	public static int windowCols(int cols, int slotWidth, int slotHeight){
		return windowFit(cols, slotWidth, slotHeight, 12, 6 + 25)[0];
	}
}
