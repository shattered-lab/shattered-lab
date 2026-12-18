/*
 * Shattered Lab
 * A scroll pane for a list of buttons (content packs, mod rules). In a plain ScrollPane the buttons are
 * added after the pane, so they get a touch first and keep it: a drag that starts on a row never reaches
 * the pane, and the list doesn't scroll on a phone. Here the pane sees every touch first and lets it
 * through to the buttons; once the touch moves far enough to be a drag, the pressed button is let go,
 * so a drag scrolls the list and never toggles or opens the row it started on.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PointF;

public class ButtonPane extends ScrollPane {

	private boolean moved;

	public ButtonPane(){
		super(new Component());
	}

	@Override
	protected void createChildren() {
		controller = new PointerController(){
			@Override
			protected void onPointerDown(PointerEvent event) {
				moved = false;
			}

			@Override
			protected void onDrag(PointerEvent event) {
				//the same threshold as the pane's own
				if (!moved && PointF.distance(event.current, event.start) > PixelScene.defaultZoom * 8){
					moved = true;
					Unpress.unpress();
				}
				super.onDrag(event);
			}
		};
		controller.blockLevel = PointerArea.NEVER_BLOCK;
		add(controller);

		thumb = new ColorBlock(1, 1, THUMB_COLOR);
		thumb.am = THUMB_ALPHA;
		add(thumb);
	}

	@Override
	protected void layout() {
		super.layout();
		//ahead of the rows, which were added after the pane
		controller.givePointerPriority();
	}

	//the last touch on the pane moved far enough to be a drag
	public boolean dragged(){
		return moved;
	}

	//Button keeps the pressed button in a protected field; forgetting it cancels that button's click
	//and long click (its hot area then sees the release as someone else's)
	private static abstract class Unpress extends Button {
		static void unpress(){
			pressedButton = null;
		}
	}
}
