/*
 * Shattered Lab
 * Hero select with pack classes: the game's six classes stay in one row, the classes of packs that are on
 * go into one or more rows below it, so all are visible at once. Without pack classes the scene keeps the
 * game's own layout (these methods change nothing).
 *
 * The buttons come in HeroClass order, filtered by PackClasses.available(): the game's six first, then the
 * pack classes.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.watabou.noosa.Image;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;

import java.util.List;

public class HeroSelectRows {

	//narrowest button: the hero picture is 12 pixels wide
	private static final int MIN_WIDTH = 16;
	//minimum landscape width: the 12 pixel hero and one pixel on each side
	private static final int TIGHT_WIDTH = 14;

	public static int vanillaCount(){
		int n = 0;
		for (HeroClass c : PackClasses.availableClasses()) if (PackClasses.isVanilla(c)) n++;
		return n;
	}

	// Keep the description and start controls at the vanilla positions. If the
	// pack classes wrap, divide the original two-row height among the new rows.
	public static void landscape(List<? extends StyledButton> btns, float left, float width, float top,
	                             int btnHeight, int maxWidth){
		int first = vanillaCount();
		int packs = btns.size() - first;
		if (packs <= 0) return;

		int packRows = (int)Math.ceil(packs / (float)Math.max(1, (int)(width / TIGHT_WIDTH)));
		int cols = Math.max(first, (packs + packRows - 1) / packRows);
		int gap = width >= cols * MIN_WIDTH + cols - 1 ? 1 : 0;
		int btnWidth = Math.min(maxWidth, (int)((width - (cols - 1) * gap) / cols));
		int height = (2 * btnHeight + 1 - packRows) / (1 + packRows);

		row(btns, 0, first, left, width, top, btnWidth, height, gap);
		for (int r = 0; r < packRows; r++){
			int from = first + r * packs / packRows;
			int to = first + (r + 1) * packs / packRows;
			row(btns, from, to, left, width, top + (r + 1) * (height + 1), btnWidth, height, gap);
		}
	}

	//the game's portrait row hangs this far below the screen, which hides its bottom edge
	public static final int BELOW_SCREEN = 3;

	//portrait: the pack rows take the bottom of the screen, the game's row sits on top, and the title and
	//the controls above move up by the returned height. The game hides its single row's bottom edge below the
	//screen; with pack rows that left the last row looking cut off, so they move up by those pixels and the
	//pack row ends at the screen's bottom (the bottom inset included). y is the game's row top, rowHeight its
	//button height (with the bottom inset), minWidth the game's narrowest button.
	public static float portrait(List<? extends StyledButton> btns, float left, float width, float y,
	                             int btnHeight, float rowHeight, int minWidth){
		int first = vanillaCount();
		int packs = btns.size() - first;
		if (packs <= 0) return 0;

		//the game's button width for its six classes alone
		int vanillaWidth = Math.min(minWidth, (int)(width / first));
		float spare = (width - vanillaWidth * first) / 2f;
		if (spare > 0) vanillaWidth = (int)(vanillaWidth + Math.min(spare / (first / 2f), 15));

		int perRow = Math.max(1, (int)(width / MIN_WIDTH));
		int rows = (packs + perRow - 1) / perRow;
		int cols = (packs + rows - 1) / rows;
		int packWidth = Math.min(vanillaWidth, (int)(width / cols));
		float top = y - BELOW_SCREEN - (rows - 1) * btnHeight;
		row(btns, 0, first, left, width, top - btnHeight, vanillaWidth, btnHeight, 0);
		for (int r = 0; r < rows; r++){
			int from = first + r * packs / rows;
			int to = first + (r + 1) * packs / rows;
			row(btns, from, to, left, width, top + r * btnHeight, packWidth,
					r == rows - 1 ? rowHeight : btnHeight, 0);
		}
		return rows * btnHeight + BELOW_SCREEN;
	}

	private static void row(List<? extends StyledButton> btns, int from, int to, float left, float width,
	                        float y, int btnWidth, float btnHeight, int gap){
		int n = to - from;
		float total = n * btnWidth + (n - 1) * gap;
		float x = left + Math.max(0, (width - total) / 2f);
		for (int i = from; i < to; i++){
			StyledButton b = btns.get(i);
			Image icon = b.icon();
			if (icon != null && icon.width > 0 && icon.height > 0){
				icon.scale.set(Math.min(1, Math.min((btnWidth - 2f) / icon.width, (btnHeight - 2f) / icon.height)));
			}
			b.setRect(x, y, btnWidth, btnHeight);
			x += btnWidth + gap;
		}
	}
}
