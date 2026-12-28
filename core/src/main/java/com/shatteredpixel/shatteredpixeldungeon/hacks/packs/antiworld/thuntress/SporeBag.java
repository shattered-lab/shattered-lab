/* Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.thuntress;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SporeBag extends Item {
	public static final String SPRAY = "SPRAY", TOXIC = "TOXIC", PARALYTIC = "PARALYTIC",
			CORROSIVE = "CORROSIVE", DESTROY = "DESTROY_MUSHROOM";
	{ image = HuntressSheet.SPORE_BAG; unique = true; defaultAction = SPRAY; usesTargeting = true; }
	@Override public boolean isIdentified() { return true; }
	@Override public boolean isUpgradable() { return false; }

	@Override public ArrayList<String> actions(Hero hero) {
		ArrayList<String> out = super.actions(hero);
		if (!Colony.huntress(hero)) return out;
		out.add(SPRAY);
		if (hero.hasTalent(Talent.DESTROY_MUSHROOMS)) out.add(DESTROY);
		if (Colony.queen(hero)) {
			out.add(TOXIC);
			if (hero.lvl >= 20) out.add(PARALYTIC);
			if (hero.lvl >= 30) out.add(CORROSIVE);
		}
		return out;
	}

	private static boolean clear(int from, int to) {
		return from == to || new Ballistica(from, to, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos == to;
	}

	@Override public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!Colony.huntress(hero) || !actions(hero).contains(action)
				|| !(SPRAY.equals(action) || TOXIC.equals(action) || PARALYTIC.equals(action)
				|| CORROSIVE.equals(action) || DESTROY.equals(action))) return;
		GameScene.selectCell(new CellSelector.Listener() {
			@Override public String prompt() { return Messages.get(SporeBag.class, "prompt"); }

			@Override public void onSelect(Integer cell) {
				if (cell == null || !Party.isHero(hero) || !hero.ready || !hero.belongings.contains(SporeBag.this)) return;
				if (!Dungeon.level.insideMap(cell) || Dungeon.level.solid[cell] || Dungeon.level.distance(hero.pos, cell) > 6
						|| !clear(hero.pos, cell)) {
					GLog.w(Messages.get(SporeBag.class, "invalid"));
					return;
				}
				if (DESTROY.equals(action)) {
					Char ch = Actor.findChar(cell);
					if (!(ch instanceof Fungus) || (((Fungus) ch).kind() != 0 && ((Fungus) ch).kind() != 3)) return;
					ch.die(SporeBag.this);
				} else release(hero, cell, action);
				if (hero.sprite != null) hero.sprite.operate(cell);
				hero.spendAndNext(1f);
			}
		});
	}

	static void cloud(int cell, int turns) {
		for (int p = 0; p < Dungeon.level.length(); p++) {
			if (Dungeon.level.distance(p, cell) > 1 || Dungeon.level.solid[p] || !clear(cell, p)) continue;
			GameScene.add(Blob.seed(p, turns, SporeCloud.class));
			Colony.infect(Actor.findChar(p));
		}
	}

	public static void release(Hero hero, int cell, String action) {
		if (!Colony.huntress(hero)) return;
		int rank = hero.pointsInTalent(Talent.SPORE_POP);
		int damage = Colony.sporeDamage() + (rank == 0 ? 0 : Random.IntRange(0, rank));
		SporeBag bag = hero.belongings.getItem(SporeBag.class);
		if (bag == null) bag = new SporeBag();
		for (int p = 0; p < Dungeon.level.length(); p++) {
			if (Dungeon.level.distance(p, cell) > 1 || Dungeon.level.solid[p] || !clear(cell, p)) continue;
			GameScene.add(Blob.seed(p, hero.hasTalent(Talent.SPORE_SHIELD) ? 5 : 3, SporeCloud.class));
			Char ch = Actor.findChar(p);
			if (Colony.infectable(ch)) {
				Colony.infect(ch);
				ch.damage(damage, bag);
			}
			if (Colony.mother(hero)) {
				if (ch instanceof Fungus) ch.HP = Math.min(ch.HT, ch.HP + Math.max(1, ch.HT / 4));
				else if (ch == null && hero.lvl >= 20 && p == cell) Colony.spawn(p, 0, false);
			}
			int bomb = hero.pointsInTalent(Talent.BAG_BOMB);
			if (bomb > 0) GameScene.add(Blob.seed(p, 2 * bomb - 1, TalentPoisonCloud.class));
			if (TOXIC.equals(action)) GameScene.add(Blob.seed(p, 8, ToxicGas.class));
			if (PARALYTIC.equals(action)) GameScene.add(Blob.seed(p, 8, ParalyticGas.class));
			if (CORROSIVE.equals(action)) GameScene.add(Blob.seed(p, 8, CorrosiveGas.class).setStrength(3));
		}
	}
}
