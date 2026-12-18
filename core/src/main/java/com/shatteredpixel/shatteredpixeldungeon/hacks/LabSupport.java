package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

public final class LabSupport {
	static void openRepository() {
		ShatteredPixelDungeon.platform.openURI("https://github.com/shattered-lab/shattered-lab");
	}

	public static void addStar(PixelScene scene, Component message, StyledButton patreon, float top, float height) {
		float x = patreon.left();
		float width = patreon.width();
		if (patreon.reqWidth() > width-4) patreon.text("Patreon (Evan)");

		RenderedTextBlock tip = PixelScene.renderTextBlock(Messages.get(LabSupport.class, "tip"), 6);
		tip.align(RenderedTextBlock.CENTER_ALIGN);
		tip.maxWidth((int)width);
		scene.add(tip);

		StyledButton star = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(LabSupport.class, "star"), 8) {
			@Override protected void onClick() {
				openRepository();
			}
		};
		star.icon(FeedbackIcons.star(true));
		star.textColor(Window.TITLE_COLOR);
		scene.add(star);

		float buttons = 2*patreon.height() + tip.height() + 11;
		float available = height-26-buttons;
		Component body = message;
		if (message.height() > available) {
			scene.erase(message);
			body = new ScrollPane(message);
			scene.add(body);
			body.setSize(width, available);
		}
		body.setPos(x, top+22+(available-body.height())/2);
		PixelScene.align(body);
		patreon.setPos(x, body.bottom()+2);
		PixelScene.align(patreon);
		tip.setPos(x+(width-tip.width())/2, patreon.bottom()+6);
		PixelScene.align(tip);
		star.setRect(x, tip.bottom()+3, width, patreon.height());
		PixelScene.align(star);
	}
}
