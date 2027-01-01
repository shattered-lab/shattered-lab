/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * WndRobotTerminal: the windows of a robot for the hero beside it: its program, equipment, log and help.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.List;

public final class WndRobotTerminal {

	private static final int PAGE = 5;

	private WndRobotTerminal(){}

	private static String t(String key, Object... args){
		return Messages.get(WndRobotTerminal.class, key, args);
	}

	static boolean valid(RobotMob r, Hero hero){
		return Dungeon.level != null && Dungeon.level.mobs.contains(r) && r.isAlive() && hero != null && hero.isAlive() && r.canInteract(hero);
	}

	public static void open(RobotMob r, Hero hero){
		Game.runOnRenderThread(() -> {
			if (Game.scene() instanceof GameScene && !Game.switchingScene()) menu(r, hero);
		});
	}

	private static Image icon(RobotRules.Part kind){
		return new ItemSprite(RobotSheet.image(kind));
	}

	private static void menu(RobotMob r, Hero hero){
		if (!valid(r, hero)) return;
		String status = t(r.running ? "online" : "offline") + "\n" + t("status", r.HP, r.HT, RobotPart.name(r.walk), r.modules.size());
		GameScene.show(new WndOptions(icon(r.walk), "DM-CUSTOM #" + r.id(), status,
				t("edit"), t(r.running ? "stop" : "start"), t("install"), t("equipment"), t("logs"), t("help")){
			@Override
			protected void onSelect(int index){
				if (!valid(r, hero)) return;
				switch (index){
					case 0:
						editor(r, hero, r.source);
						break;
					case 1:
						if (r.running) r.running = false;
						else if (!r.setProgram(r.source)){
							logs(r, hero);
							return;
						}
						menu(r, hero);
						break;
					case 2:
						RobotAssembly.installPile(r, hero.pos);
						RobotAssembly.installPile(r, r.pos);
						menu(r, hero);
						break;
					case 3:
						equipment(r, hero, new ArrayList<>(r.modules), 0);
						break;
					case 4:
						logs(r, hero);
						break;
					case 5:
						help(r, hero);
						break;
				}
			}
		});
	}

	private static void editor(RobotMob r, Hero hero, String source){
		GameScene.show(new WndTextInput("DM-CUSTOM #" + r.id(), t("editor_hint"), source, RobotLanguage.MAX_SOURCE, true, t("compile"), t("close")){
			@Override
			public void onSelect(boolean yes, String text){
				if (!yes || !valid(r, hero)) return;
				if (r.setProgram(text)){
					menu(r, hero);
					return;
				}
				String error = r.log.substring(r.log.lastIndexOf('\n') + 1);
				GameScene.show(new WndOptions(t("error"), error, t("edit"), t("close")){
					@Override
					protected void onSelect(int index){
						if (index == 0 && valid(r, hero)) editor(r, hero, text);
					}
				});
			}
		});
	}

	//a page of the modules as they were when the list was opened
	private static void equipment(RobotMob r, Hero hero, List<RobotMob.Module> list, int start){
		if (!valid(r, hero)) return;
		final int count = Math.min(PAGE, list.size() - start);
		List<String> labels = new ArrayList<>();
		for (int i = 0; i < count; i++){
			RobotMob.Module m = list.get(start + i);
			labels.add(t("slot", m.id, RobotPart.name(m.kind), m.cooldown));
		}
		final int previous = start > 0 ? labels.size() : -1;
		if (previous != -1) labels.add(t("previous"));
		final int next = start + count < list.size() ? labels.size() : -1;
		if (next != -1) labels.add(t("next"));
		labels.add(t("close"));
		GameScene.show(new WndOptions(t("equipment"), t(list.isEmpty() ? "no_modules" : "remove_hint"), labels.toArray(new String[0])){
			@Override
			protected boolean hasIcon(int index){
				return index < count;
			}

			@Override
			protected Image getIcon(int index){
				return icon(list.get(start + index).kind);
			}

			@Override
			protected void onSelect(int index){
				if (!valid(r, hero)) return;
				if (index < count) removal(r, hero, list.get(start + index));
				else if (index == previous) equipment(r, hero, list, start - PAGE);
				else if (index == next) equipment(r, hero, list, start + PAGE);
				else menu(r, hero);
			}
		});
	}

	private static void removal(RobotMob r, Hero hero, RobotMob.Module m){
		GameScene.show(new WndOptions(icon(m.kind), RobotPart.name(m.kind), t("remove_ask"), t("remove"), t("close")){
			@Override
			protected void onSelect(int index){
				if (!valid(r, hero)) return;
				if (index == 0) r.removeModule(m.id);
				equipment(r, hero, new ArrayList<>(r.modules), 0);
			}
		});
	}

	private static void logs(RobotMob r, Hero hero){
		GameScene.show(new WndRobotText(t("logs"), r.log, true, t("back"), t("close")){
			@Override
			void onSelect(boolean yes){
				if (yes) menu(r, hero);
			}
		});
	}

	//the help, with the example at its end. The example opens as a draft
	private static void help(RobotMob r, Hero hero){
		GameScene.show(new WndRobotText(t("help"), t("api_help") + "\n\n" + t("language") + "\n\n" + RobotPrograms.GUARDIAN, false,
				t("open_guardian"), t("back")){
			@Override
			void onSelect(boolean yes){
				if (!valid(r, hero)) return;
				if (yes) editor(r, hero, RobotPrograms.GUARDIAN);
				else menu(r, hero);
			}
		});
	}
}
