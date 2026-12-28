/* Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Fungus extends Mob {
	private int dance;
	boolean fragile, thorns;
	{
		alignment = Alignment.ALLY;
		state = PASSIVE;
		EXP = 0;
		lootChance = 0;
		HP = HT = 22;
		spriteClass = FungalSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	public boolean dancing() {
		return dance > 0;
	}

	@Override public void beckon(int cell) {
		super.beckon(cell);
		if (kind() == 0 || kind() == 3) dance = 6;
	}

	@Override public boolean isImmune(Class effect) {
		return ToxicGas.class.isAssignableFrom(effect) || super.isImmune(effect);
	}

	public int kind() {
		return 0;
	}

	public void scale() {
		if (fragile) {
			HT = 1;
			HP = Math.min(HP, 1);
			return;
		}
		Hero h = Dungeon.hero();
		int lvl = Colony.huntress(h) ? h.lvl : 1;
		int kind = kind();
		int ht = kind == 0 ? 22 + 2 * (lvl - 1) : kind == 1 ? 16
				: kind == 2 ? 16 + 2 * Math.max(0, lvl - 10) : 40;
		if (Colony.mother(h)) ht *= lvl >= 30 ? 7 : 2;
		if (Colony.huntress(h) && (kind == 0 || kind == 3) && Dungeon.level != null) {
			int rank = h.pointsInTalent(Talent.MUSHROOM_STRENGTH);
			if (rank > 0) for (Mob mob : Dungeon.level.mobs) {
				if (mob == this || !(mob instanceof Fungus) || !mob.isAlive()) continue;
				int other = ((Fungus) mob).kind();
				if ((other == 0 || other == 3) && Dungeon.level.adjacent(mob.pos, pos)) {
					ht += 1 << (rank - 1);
					break;
				}
			}
		}
		if (Dungeon.level != null && MetalFloor.covered(Dungeon.level, pos)) ht = Math.max(1, ht / 2);
		if (ht != HT) {
			HP = Math.max(1, Math.min(ht, HP + ht - HT));
			HT = ht;
		}
	}

	@Override protected boolean act() {
		if (dance > 0) dance--;
		scale();
		return super.act();
	}

	@Override public void damage(int amount, Object source) {
		if (thorns && amount >= 0 && source instanceof Char && ((Char) source).alignment == Alignment.ENEMY)
			Buff.affect((Char) source, Poison.class).set(5f);
		super.damage(amount, source);
	}

	@Override public int damageRoll() { return 0; }
	@Override public boolean reset() { return true; }

	@Override public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("dance", dance);
		bundle.put("fragile", fragile);
		bundle.put("thorns", thorns);
	}

	@Override public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		dance = bundle.getInt("dance");
		fragile = bundle.getBoolean("fragile");
		thorns = bundle.getBoolean("thorns");
	}

	public static class RatForm extends Fungus {
		{
			HP = HT = 16;
			state = WANDERING;
			properties.remove(Property.IMMOVABLE);
			spriteClass = FungalSprite.Rat.class;
			defenseSkill = 5;
		}
		@Override public int kind() { return 1; }
		@Override public int damageRoll() { return Random.IntRange(1, 2); }
		@Override public int attackSkill(Char target) { return 10; }
	}

	public static class GnollForm extends RatForm {
		{ spriteClass = FungalSprite.Gnoll.class; intelligentAlly = true; }
		@Override public int kind() { return 2; }
		@Override public int damageRoll() {
			int bonus = Math.max(0, (Dungeon.hero().lvl - 10) / 2);
			return Random.IntRange(1 + bonus, 2 + bonus);
		}
		@Override public int attackSkill(Char target) { return 10 + Math.max(0, Dungeon.hero().lvl - 10); }
	}

	public static class Large extends Fungus {
		{ HP = HT = 40; spriteClass = FungalSprite.Special.class; }
		@Override public int kind() { return 3; }
	}

	public static boolean spawnBee(int cell) {
		for (int p = 0; p < Dungeon.level.length(); p++) {
			if (Dungeon.level.distance(p, cell) > 1 || !Colony.growthCell(Dungeon.level, p)
					|| Actor.findChar(p) != null || Dungeon.level.findMob(p) != null) continue;
			SporeBee bee = new SporeBee();
			bee.pos = p;
			GameScene.add(bee);
			return true;
		}
		return false;
	}
}
