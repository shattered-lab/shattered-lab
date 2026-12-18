/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (windows/WndTierInfo.java): the numbers of a staff's minion at rank I, II and III, paged with < and >.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs.minions.MinionStats;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

public class WndTierInfo extends Window {

	private static final int WIDTH = 120;
	private static final int GAP = 2;
	private static final int BTN_H = 16;

	//title colours of rank I, II, III
	private static final int[] COLORS = {0xCD7F32, 0xC0C0C0, 0xFFD700};

	private final Staff staff;
	private int rank;

	private IconTitle title;
	private RenderedTextBlock text;
	private RedButton prev, next;

	public WndTierInfo(Staff staff){
		super();
		this.staff = staff;
		this.rank = staff.rank();

		title = new IconTitle(new ItemSprite(staff), "");
		add(title);

		prev = new RedButton("<", 8){
			@Override
			protected void onClick(){
				rank = (rank + 2) % 3;
				showRank();
			}
		};
		add(prev);

		next = new RedButton(">", 8){
			@Override
			protected void onClick(){
				rank = (rank + 1) % 3;
				showRank();
			}
		};
		add(next);

		showRank();
	}

	private void showRank(){
		title.label(Messages.titleCase(Messages.get(WndTierInfo.class, "title",
				staff.trueName(), MinionStats.rankNumeral(rank))), COLORS[rank]);
		title.setRect(0, 0, WIDTH, 0);

		if (text != null){
			remove(text);
			text.destroy();
		}
		text = PixelScene.renderTextBlock(staff.rankInfo(rank), 6);
		text.maxWidth(WIDTH);
		text.setPos(0, title.bottom() + 2 * GAP);
		add(text);

		float y = text.bottom() + 2 * GAP;
		prev.setRect(0, y, WIDTH / 2f - GAP / 2f, BTN_H);
		next.setRect(WIDTH / 2f + GAP / 2f, y, WIDTH / 2f - GAP / 2f, BTN_H);

		resize(WIDTH, (int) (prev.bottom()));
	}
}
