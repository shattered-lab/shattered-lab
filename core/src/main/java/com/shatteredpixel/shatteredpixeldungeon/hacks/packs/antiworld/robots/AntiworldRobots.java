/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: the parts of the robots in the Library, and a rule that lets the machines of the dungeon leave them.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class AntiworldRobots extends ContentPack {

	public static final String ID = "antiworld_robots";

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new ItemSprite(RobotSheet.image(RobotRules.Part.BODY));
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Maker> basic = new ArrayList<>(), weapons = new ArrayList<>(), tools = new ArrayList<>();
		for (final RobotRules.Part p : RobotRules.Part.values()){
			(p.weapon() ? weapons : p.module() ? tools : basic).add(() -> new RobotPart(p));
		}
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_parts")
				.row(basic.toArray(new LibraryCatalog.Maker[0]))
				.row(weapons.toArray(new LibraryCatalog.Maker[0]))
				.row(tools.toArray(new LibraryCatalog.Maker[0])));
		return out;
	}

	@Override
	public ArrayList<ModRule> rules(){
		ArrayList<ModRule> out = new ArrayList<>();
		out.add(new MachineDiagnostics.Parts());
		return out;
	}

	//what the example program needs
	@Override
	public ArrayList<Item> kit(){
		ArrayList<Item> out = new ArrayList<>();
		out.add(new RobotPart(RobotRules.Part.BODY));
		out.add(new RobotPart(RobotRules.Part.WALK));
		out.add(new RobotPart(RobotRules.Part.BATTERY));
		out.add(new RobotPart(RobotRules.Part.ELECTRODE));
		return out;
	}
}
