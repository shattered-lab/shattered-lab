/*
 * Shattered Lab
 * The Amulet scene's "call it a day" button ends the run as a win and deletes its save. Players read it
 * as "stop for today" and lost their runs (the Amulet is also on a Library shelf), so it asks first.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.lang.reflect.Method;

public class AmuletConfirm {

	private static boolean confirmed = false;

	//true: the question is shown and the button must do nothing yet. After "yes" the button is pressed
	//again, and this time it returns false so the run ends as in the original
	public static boolean ask(final Button exit){
		if (confirmed){
			confirmed = false;
			return false;
		}
		ShatteredPixelDungeon.scene().addToFront(new WndOptions(new ItemSprite(ItemSpriteSheet.AMULET),
				Messages.get(AmuletConfirm.class, "title"),
				Messages.get(AmuletConfirm.class, "text"),
				Messages.get(AmuletConfirm.class, "yes"),
				Messages.get(AmuletConfirm.class, "no")){
			@Override
			protected void onSelect(int index) {
				if (index != 0) return;
				confirmed = true;
				try {
					Method m = Button.class.getDeclaredMethod("onClick");
					m.setAccessible(true);
					m.invoke(exit);
				} catch (Exception e){
					confirmed = false;
					throw new RuntimeException(e);
				}
			}
		});
		return true;
	}
}
