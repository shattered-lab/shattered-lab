/*
 * Shattered Lab
 * Talent tiers with more talents than fit in one row (pack classes: a subclass tier of 2 class talents and
 * 6 subclass talents). From 7 talents on, the tier pane lays them out in two rows, as Re-ARranged Pixel
 * Dungeon does. Tiers of up to 6 talents keep the game's own single row.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;

import java.util.List;

public class TalentRows {

	public static final int WRAP = 7;

	//lays the buttons out in two rows starting at top; false (nothing done) for fewer than WRAP buttons
	public static boolean layout(List<TalentButton> buttons, float x, float width, float top){
		if (buttons.size() < WRAP) return false;
		int firstRow = Math.round(buttons.size() / 2f);
		row(buttons.subList(0, firstRow), x, width, top);
		row(buttons.subList(firstRow, buttons.size()), x, width, top + TalentButton.HEIGHT + 4);
		return true;
	}

	private static void row(List<TalentButton> buttons, float x, float width, float top){
		float gap = (width - buttons.size() * TalentButton.WIDTH) / (buttons.size() + 1);
		float left = x + gap;
		for (TalentButton btn : buttons){
			btn.setPos(left, top);
			PixelScene.align(btn);
			left += btn.width() + gap;
		}
	}
}
