/*
 * Shattered Lab, content pack "Antiworld: heretic".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 *
 * The anarchist's cookbook, the heretic's spellbook. It starts with 4 charges and gets one back every 30 turns,
 * up to 4 + (level - 1) / 5, at most 10. Choosing a spell never spends a charge: the charges go when the cast
 * is sure. The spells (cost; talent that opens them):
 *  0 curse (2): curses a piece of gear or a wand;               1 venom (1): a random harmless cursed wand effect;
 *  2 devour (1): damage by hunger (2-5, 5-10, 10-20);           3 cursed charms (1; cursed charms): 30 turns;
 *  4 cursed luck (1; blight): 20 turns;                         5 bloody light (1; bloody light): 3 self hits, 10 turns;
 *  6 exsanguination (3; exsanguination): doom on an enemy;      7 liberation (2; doomed, liberation);
 *  8 devouring (3; beggar, devouring): an adjacent enemy is gone.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.heretic;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class AnarchistCookbook extends Item {

	public static final String AC_CAST = "CAST";

	public static final int CURSE = 0, VENOM = 1, DEVOUR = 2, CHARMS = 3, LUCK = 4, LIGHT = 5, EXSANGUINATION = 6,
			LIBERATION = 7, DEVOURING = 8;
	public static final int[] COST = {2, 1, 1, 1, 1, 1, 3, 2, 3};
	private static final Talent[] TALENT = {null, null, null, Talent.CURSED_CHARMS, Talent.BLIGHT, Talent.BLOODY_LIGHT,
			Talent.EXSANGUINATION, Talent.LIBERATION, Talent.BEGGAR_DEVOUR};
	public static final float RECHARGE = 30f;

	private int charges = 4;
	private float progress;

	{
		image = HereticSheet.ANARCHIST_BOOK;
		unique = true;
		defaultAction = AC_CAST;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	public int charges(){
		return charges;
	}

	//the hero editor's new book has no charges yet
	void empty(){
		charges = 0;
		progress = 0;
	}

	@Override
	public String status(){
		return charges + "/" + HereticRules.capacity(Dungeon.hero() == null ? 1 : Dungeon.hero().lvl);
	}

	@Override
	public ArrayList<String> actions(Hero h){
		ArrayList<String> a = super.actions(h);
		if (HereticClass.heretic(h)) a.add(AC_CAST);
		return a;
	}

	public void recharge(Hero h, float time){
		int cap = HereticRules.capacity(h.lvl);
		if (charges >= cap){
			progress = 0;
			return;
		}
		progress += time;
		while (progress >= RECHARGE && charges < cap){
			progress -= RECHARGE;
			charges++;
		}
		updateQuickslot();
	}

	public static boolean spellAllowed(Hero h, int id){
		if (id == LIBERATION && !HereticClass.doomed(h) || id == DEVOURING && !HereticClass.beggar(h)) return false;
		return TALENT[id] == null || h.hasTalent(TALENT[id]);
	}

	private boolean valid(Hero h, int id){
		return Party.isHero(h) && h.isAlive() && h.ready && h.belongings.contains(this) && HereticClass.heretic(h)
				&& charges >= COST[id] && spellAllowed(h, id);
	}

	public static Image icon(int id){
		return new Image(HereticSheet.SPELL_ICONS, 16 * id, 0, 16, 16);
	}

	@Override
	public void execute(final Hero h, String action){
		super.execute(h, action);
		if (!AC_CAST.equals(action) || !HereticClass.heretic(h) || !h.belongings.contains(this)) return;
		final ArrayList<Integer> ids = new ArrayList<>();
		ArrayList<String> labels = new ArrayList<>();
		for (int id = 0; id < COST.length; id++){
			if (!spellAllowed(h, id)) continue;
			ids.add(id);
			labels.add(Messages.get(this, "spell" + id) + " (" + COST[id] + ")");
		}
		GameScene.show(new WndOptions(name(), status(), labels.toArray(new String[0])){
			@Override
			protected boolean enabled(int i){
				return charges >= COST[ids.get(i)];
			}

			@Override
			protected boolean hasIcon(int i){
				return true;
			}

			@Override
			protected Image getIcon(int i){
				return icon(ids.get(i));
			}

			@Override
			protected boolean hasInfo(int i){
				return true;
			}

			//the information never casts the spell, spends a charge or closes the list
			@Override
			protected void onInfo(int i){
				int id = ids.get(i);
				GameScene.show(new WndTitledMessage(icon(id), Messages.get(AnarchistCookbook.this, "spell" + id),
						Messages.get(AnarchistCookbook.this, "spell" + id + "_desc") + "\n\n"
								+ Messages.get(AnarchistCookbook.this, "spell_cost", COST[id])));
			}

			@Override
			protected void onSelect(int i){
				castSpell(h, ids.get(i));
			}
		});
	}

	private void pay(int id){
		charges -= COST[id];
		updateQuickslot();
	}

	private static void finish(Hero h){
		if (h.isAlive()){
			if (h.sprite != null) h.sprite.operate(h.pos);
			h.spendAndNext(1f);
		}
	}

	//the spells that need no choice: cursed charms, cursed luck, bloody light
	public void cast(Hero h, int id){
		if (!valid(h, id)) return;
		pay(id);
		if (id == CHARMS) Buff.prolong(h, HereticBuffs.Charms.class, 30);
		else if (id == LUCK) Buff.affect(h, HereticBuffs.CursedLuck.class).reset();
		else if (id == LIGHT){
			for (int n = 0; n < 3 && h.isAlive(); n++) h.damage(1, this);
			if (h.isAlive()) Buff.prolong(h, HereticBuffs.BloodyLight.class, 10);
		}
		finish(h);
	}

	//curse: the chosen item
	public boolean castCurse(Hero h, Item i){
		if (i == null || !valid(h, CURSE) || !HereticClass.curse(h, i)) return false;
		pay(CURSE);
		finish(h);
		return true;
	}

	//liberation: all curses of the chosen kind off the item
	public boolean castLiberation(Hero h, Item i, Class<?> type){
		if (!valid(h, LIBERATION) || !HereticClass.liberate(h, i, type)) return false;
		pay(LIBERATION);
		finish(h);
		return true;
	}

	//devouring: the enemy on the chosen cell
	public boolean castDevouring(Hero h, int cell){
		if (!valid(h, DEVOURING) || !Dungeon.level.insideMap(cell) || !Dungeon.level.heroFOV[cell]) return false;
		Char enemy = Actor.findChar(cell);
		if (!HereticClass.canDevour(h, enemy)) return false;
		pay(DEVOURING);
		HereticClass.devour(h, enemy);
		finish(h);
		return true;
	}

	//venom, devour, exsanguination: a visible cell on a clear path, an enemy there for the last two
	public boolean castAt(final Hero h, final int id, int cell){
		if (!valid(h, id) || !Dungeon.level.insideMap(cell) || cell == h.pos || !Dungeon.level.heroFOV[cell]) return false;
		final Ballistica ray = new Ballistica(h.pos, cell, Ballistica.PROJECTILE);
		if (ray.collisionPos != cell) return false;
		Char enemy = Actor.findChar(cell);
		if (id != VENOM && (enemy == null || enemy.alignment != Char.Alignment.ENEMY)) return false;
		pay(id);
		if (id == VENOM){
			final CursedWand.CursedEffect effect = CursedWand.randomValidEffect(this, h, ray, true);
			if (h.sprite == null || h.sprite.parent == null){
				effect.effect(this, h, ray, true);
				finish(h);
				return true;
			}
			h.busy();
			h.sprite.zap(cell);
			effect.FX(this, h, ray, new Callback(){
				@Override
				public void call(){
					effect.effect(AnarchistCookbook.this, h, ray, true);
					finish(h);
				}
			});
			return true;
		}
		if (id == DEVOUR) enemy.damage(HereticClass.hungerDamage(h), this);
		else Buff.affect(enemy, Doom.class);
		finish(h);
		return true;
	}

	private void castSpell(final Hero h, final int id){
		if (!valid(h, id)) return;
		if (id == CURSE){
			GameScene.selectItem(new WndBag.ItemSelector(){
				@Override
				public String textPrompt(){
					return Messages.get(AnarchistCookbook.class, "choose_item");
				}

				@Override
				public boolean itemSelectable(Item i){
					return HereticClass.canCurse(h, i);
				}

				@Override
				public void onSelect(Item i){
					castCurse(h, i);
				}
			});
			return;
		}
		if (id == LIBERATION){
			GameScene.selectItem(new WndBag.ItemSelector(){
				@Override
				public String textPrompt(){
					return Messages.get(AnarchistCookbook.class, "choose_item");
				}

				@Override
				public boolean itemSelectable(Item i){
					return !HereticClass.removableCurses(h, i).isEmpty();
				}

				@Override
				public void onSelect(final Item i){
					if (i == null || !valid(h, id)) return;
					final ArrayList<Class<?>> types = HereticClass.removableCurses(h, i);
					if (types.isEmpty()) return;
					String[] labels = new String[types.size()];
					for (int n = 0; n < labels.length; n++) labels[n] = HereticClass.curseName(i, types.get(n));
					GameScene.show(new WndOptions(Messages.get(AnarchistCookbook.class, "spell7"),
							Messages.get(AnarchistCookbook.class, "choose_curse"), labels){
						@Override
						protected void onSelect(int n){
							castLiberation(h, i, types.get(n));
						}
					});
				}
			});
			return;
		}
		if (id == DEVOURING || id == VENOM || id == DEVOUR || id == EXSANGUINATION){
			GameScene.selectCell(new CellSelector.Listener(){
				@Override
				public String prompt(){
					return Messages.get(AnarchistCookbook.class, "choose_target");
				}

				@Override
				public void onSelect(Integer cell){
					if (cell == null) return;
					if (id == DEVOURING) castDevouring(h, cell);
					else castAt(h, id, cell);
				}
			});
			return;
		}
		cast(h, id);
	}

	//the bloodletting crown ability: every spell at once on a cell, no charges spent
	public void crownAll(Hero h, int cell){
		ArrayList<Item> candidates = new ArrayList<>();
		for (Item i : h.belongings) if (HereticClass.canCurse(h, i)) candidates.add(i);
		if (!candidates.isEmpty()) HereticClass.curse(h, Random.element(candidates));
		Char enemy = Actor.findChar(cell);
		if (enemy != null && enemy.alignment == Char.Alignment.ENEMY){
			Buff.affect(enemy, Doom.class);
			enemy.damage(HereticClass.hungerDamage(h), h);
		}
		Buff.prolong(h, HereticBuffs.Charms.class, 30);
		Buff.affect(h, HereticBuffs.CursedLuck.class).reset();
		for (int n = 0; n < 3 && h.isAlive(); n++) h.damage(1, this);
		if (!h.isAlive()) return;
		Buff.prolong(h, HereticBuffs.BloodyLight.class, 10);
		Ballistica ray = new Ballistica(h.pos, cell, Ballistica.STOP_TARGET);
		CursedWand.CursedEffect effect = CursedWand.randomValidEffect(this, h, ray, true);
		effect.effect(this, h, ray, true);
	}

	@Override
	public void storeInBundle(Bundle b){
		super.storeInBundle(b);
		b.put("charges", charges);
		b.put("progress", progress);
	}

	@Override
	public void restoreFromBundle(Bundle b){
		super.restoreFromBundle(b);
		charges = b.getInt("charges");
		progress = b.getFloat("progress");
	}
}
