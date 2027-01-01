/*
 * Shattered Lab, content pack "Antiworld: robots".
 * WndRobotText: a long text to read, the help and the log of a robot, with a scroll pane and two buttons.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

abstract class WndRobotText extends Window {

	private static final int BUTTON = 16, GAP = 2;

	//atEnd: starts with the last lines, as a log does
	WndRobotText(String title, String text, boolean atEnd, String yes, String no){
		int w = Math.min(200, PixelScene.uiCamera.width - 16);
		RenderedTextBlock head = PixelScene.renderTextBlock(title, 9);
		head.hardlight(TITLE_COLOR);
		head.maxWidth(w);
		head.setPos((w - head.width()) / 2, GAP);
		add(head);

		RenderedTextBlock body = PixelScene.renderTextBlock(6);
		body.setHightlighting(false);
		body.text(text, w - 6);
		Component content = new Component();
		content.add(body);
		body.setPos(1, 1);
		content.setSize(w, body.bottom() + 2);

		float top = head.bottom() + 2 * GAP;
		float h = Math.max(20, Math.min(content.height(), PixelScene.uiCamera.height - 30 - top - BUTTON - GAP));
		resize(w, (int) Math.ceil(top + h + GAP + BUTTON));
		ScrollPane pane = new ScrollPane(content);
		add(pane);
		pane.setRect(0, top, w, h);
		pane.scrollTo(0, atEnd ? Math.max(0, content.height() - h) : 0);

		button(yes, true, 0, (w - GAP) / 2f);
		button(no, false, (w + GAP) / 2f, (w - GAP) / 2f);
	}

	private void button(String label, boolean yes, float x, float width){
		RedButton b = new RedButton(label){
			@Override
			protected void onClick(){
				hide();
				onSelect(yes);
			}
		};
		b.setRect(x, height - BUTTON, width, BUTTON);
		add(b);
	}

	abstract void onSelect(boolean yes);
}
