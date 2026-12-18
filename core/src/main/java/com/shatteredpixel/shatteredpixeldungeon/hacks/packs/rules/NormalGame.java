/*
 * Shattered Lab
 * Mod rule "Normal game", asked for by players: a run like the original game, but with the mod's graphics
 * settings (light, shaders, 3D sound) and any content packs or rules chosen. The run starts on floor 1, the
 * stairs up from floor 1 lead out of the dungeon as in the original, and the hero gets none of the lab
 * gear: no grimoire (so no cheats), no library card, no bag of holding, nothing identified in advance.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Callback;

public class NormalGame extends ModRule {

	public static final String ID = "lab_normal_game";

	@Override
	public String id(){
		return ID;
	}

	public static boolean on(){
		return ModRules.on(ID);
	}

	//the first floor of a new run: the library (0), or floor 1 in a normal game
	public static int startDepth(){
		return on() ? 1 : 0;
	}

	//the stairs up from floor 1 lead out of the dungeon (and need the Amulet) instead of to the library
	public static boolean surfaceAbove(){
		return on();
	}

	//the button in the hero select options (the gear): "Normal game: on/off". Turning it on first explains
	//what it does; onChange runs after every change (the scene updates its gear colour and rule count)
	public static StyledButton optionsButton(final Callback onChange){
		final StyledButton b = new StyledButton(com.shatteredpixel.shatteredpixeldungeon.Chrome.Type.BLANK, buttonText(), 6){
			//the rule can also change in the mod rules window: keep the label in step
			private boolean shownOn = ModRules.chosen(ID);

			@Override
			public void update() {
				super.update();
				if (shownOn != ModRules.chosen(ID)){
					shownOn = !shownOn;
					text(buttonText());
				}
			}

			@Override
			protected void onClick() {
				final StyledButton self = this;
				if (ModRules.chosen(ID)){
					ModRules.choose(ID, false);
					self.text(buttonText());
					if (onChange != null) onChange.call();
					return;
				}
				ShatteredPixelDungeon.scene().addToFront(new WndOptions(Icons.get(Icons.ENTER),
						Messages.get(NormalGame.class, "title"),
						Messages.get(NormalGame.class, "desc"),
						Messages.get(NormalGame.class, "turn_on"),
						Messages.get(NormalGame.class, "cancel")){
					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						ModRules.choose(ID, true);
						self.text(buttonText());
						if (onChange != null) onChange.call();
					}
				});
			}
		};
		b.leftJustify = true;
		b.icon(Icons.get(Icons.ENTER));
		return b;
	}

	public static String buttonText(){
		return Messages.get(NormalGame.class, ModRules.chosen(ID) ? "button_on" : "button_off");
	}
}
