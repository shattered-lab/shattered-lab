/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RobotPart: one of the 19 parts a robot is built of. A stack holds one kind.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

import java.util.Locale;

public class RobotPart extends Item {

	private static final String PART = "robot_part";

	private RobotRules.Part kind;

	public RobotPart(){
		this(RobotRules.Part.BODY);
	}

	public RobotPart(RobotRules.Part kind){
		stackable = true;
		set(kind);
	}

	private void set(RobotRules.Part kind){
		this.kind = kind;
		image = RobotSheet.image(kind);
	}

	public RobotRules.Part kind(){
		return kind;
	}

	public static String name(RobotRules.Part kind){
		return Messages.get(RobotPart.class, kind.name().toLowerCase(Locale.ENGLISH));
	}

	@Override
	public String name(){
		return name(kind);
	}

	@Override
	public String desc(){
		String desc = Messages.get(this, "desc");
		if (kind.weapon()) desc += "\n\n" + Messages.get(this, "weapon", kind.min, kind.max, kind.range, kind.cooldown);
		else if (kind.module()) desc += "\n\n" + Messages.get(this, kind.name().toLowerCase(Locale.ENGLISH) + "_desc");
		return desc;
	}

	@Override
	public boolean isSimilar(Item item){
		return super.isSimilar(item) && ((RobotPart) item).kind == kind;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public int value(){
		return 8 * quantity;
	}

	@Override
	public void doDrop(Hero hero){
		int cell = hero.pos;
		Item part = detachAll(hero.belongings.backpack);
		if (part == null) return;
		Heap heap = Dungeon.level.drop(part, cell);
		if (heap.sprite != null) heap.sprite.drop(cell);
		RobotAssembly.check(cell);
		hero.spendAndNext(TIME_TO_DROP);
	}

	@Override
	protected void onThrow(int cell){
		super.onThrow(cell);
		RobotAssembly.check(cell);
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(PART, kind);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		set(bundle.getEnum(PART, RobotRules.Part.class));
	}
}
