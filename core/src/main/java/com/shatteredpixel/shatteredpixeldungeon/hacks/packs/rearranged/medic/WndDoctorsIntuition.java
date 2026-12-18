/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The talent doctor's intuition identifies random potions when it is taken; this window (the fork's
 * Talent.WndIdentify) lists them.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.HashSet;

public class WndDoctorsIntuition extends Window {

	private static final int WIDTH = 120;

	//identifies up to that many unknown potions (as a scroll of divination picks them); the window shows only
	//when all of them could be found, as in the fork
	public static void identifyPotions( int amount ) {
		HashSet<Class<? extends Potion>> potions = Potion.getUnknown();

		ArrayList<Item> IDed = new ArrayList<>();
		int left = amount;

		while (left > 0) {
			if (potions.isEmpty()) {
				break;
			}
			Potion p = Reflection.newInstance(Random.element(potions));
			p.identify();
			IDed.add(p);
			potions.remove(p.getClass());
			left--;
		}

		if (left == 0) {
			GameScene.show(new WndDoctorsIntuition(IDed, Talent.DOCTORS_INTUITION));
		}
	}

	public WndDoctorsIntuition( ArrayList<Item> IDed, Talent talent ){
		IconTitle cur = new IconTitle(new TalentIcon(talent),
				Messages.titleCase(Messages.get(this, "name")));
		cur.setRect(0, 0, WIDTH, 0);
		add(cur);

		RenderedTextBlock msg = PixelScene.renderTextBlock(Messages.get(this, "desc"), 6);
		msg.maxWidth(120);
		msg.setPos(0, cur.bottom() + 2);
		add(msg);

		float pos = msg.bottom() + 10;

		for (Item i : IDed){
			cur = new IconTitle(i);
			cur.setRect(0, pos, WIDTH, 0);
			add(cur);
			pos = cur.bottom() + 2;
		}

		resize(WIDTH, (int)pos);
	}
}
