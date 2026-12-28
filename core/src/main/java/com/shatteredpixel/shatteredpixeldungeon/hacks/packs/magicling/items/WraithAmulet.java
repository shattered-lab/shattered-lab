/*
 * Shattered Lab, content pack "Magic Ling: items".
 * WraithAmulet: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//turns the wearer invisible, and with 6 charges strikes down an enemy within 3 cells by stepping to it (a
//boss loses a quarter of its health instead). Dropped from the fork: its girl-ghost curse buff and its
//checks for the fork's own bosses and settings. A cursed amulet hurts the wearer now and then.
public class WraithAmulet extends Artifact {

	private static final String AC_GHOST = "GHOST";
	private static final String AC_ASSASSINATE = "ASSASSINATE";

	{
		image = MLItemSheet.WRAITH_AMULET;
		levelCap = 10;
		chargeCap = 1;
		charge = 1;
		defaultAction = AC_GHOST;
	}

	@Override
	public Item upgrade() {
		chargeCap = Math.min(chargeCap + 1, 11);
		return super.upgrade();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed){
			actions.add(AC_GHOST);
			if (charge >= 6) actions.add(AC_ASSASSINATE);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (hero.buff(MagicImmune.class) != null) return;
		if (action.equals(AC_GHOST) || action.equals(AC_ASSASSINATE)){
			if (!isEquipped(hero)){
				GLog.i(Messages.get(this, "noequip"));
			} else if (cursed){
				GLog.i(Messages.get(this, "must_nocursed"));
			} else if (cooldown > 0){
				GLog.w(Messages.get(this, "cooldown"));
			} else if (charge <= 0 || (action.equals(AC_ASSASSINATE) && charge < 6)){
				GLog.i(Messages.get(this, "nocharge"));
			} else if (action.equals(AC_GHOST)){
				exp += level() > 5 ? 20 : 25;
				Buff.affect(hero, Invisibility.class, Invisibility.DURATION / 2);
				GLog.p(Messages.get(this, "ghost"));
				cooldown = Math.round(40 - level() * 1.65f);
				charge--;
				Talent.onArtifactUsed(hero);
				updateQuickslot();
			} else {
				GameScene.selectCell(striker);
			}
		}
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new WraithRecharge();
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isEquipped(Dungeon.hero()) && cursed) desc += "\n\n" + Messages.get(this, "cursed_desc");
		return desc;
	}

	public class WraithRecharge extends ArtifactBuff {

		@Override
		public boolean act() {
			LockedFloor lock = target.buff(LockedFloor.class);
			if (charge < chargeCap && !cursed && target.buff(MagicImmune.class) == null
					&& (lock == null || lock.regenOn())){
				partialCharge += RingOfEnergy.artifactChargeMultiplier(target) / (120f - (chargeCap - charge) * 4f);
				if (partialCharge >= 1){
					partialCharge--;
					charge++;
					if (charge == chargeCap) partialCharge = 0;
				}
			} else if (cursed){
				int lvl = Math.max(1, level());
				target.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(WraithAmulet.class, "cursed"));
				target.damage(Random.Int(2 * lvl, 4 * lvl), this);
				if (!target.isAlive()){
					Dungeon.fail(WraithAmulet.class);
					GLog.n(Messages.get(WraithAmulet.class, "ondeath"));
				}
				spend(90f);
			}
			if (exp > level() * 50 && level() < levelCap){
				exp = 0;
				upgrade();
				GLog.p(Messages.get(WraithAmulet.class, "ghoststong"));
			}
			if (cooldown > 0) cooldown--;
			updateQuickslot();
			spend(TICK);
			return true;
		}
	}

	private final CellSelector.Listener striker = new CellSelector.Listener() {

		@Override
		public void onSelect(Integer target) {
			if (target == null) return;
			Hero hero = Dungeon.hero();
			Char enemy = Actor.findChar(target);
			if (enemy == null || enemy == hero){
				GLog.w(Messages.get(WraithAmulet.this, "notthere"));
				return;
			}
			if (!(enemy instanceof Mob) || enemy.alignment != Char.Alignment.ENEMY){
				GLog.w(Messages.get(WraithAmulet.this, "notenemy"));
				return;
			}
			if (hero.rooted){
				GLog.n(Messages.get(WraithAmulet.this, "rooted"));
				return;
			}
			if (Dungeon.level.distance(hero.pos, target) >= 3){
				GLog.w(Messages.get(WraithAmulet.this, "far"));
				return;
			}
			QuickSlotButton.target(enemy);
			exp += 20;
			charge -= 6;
			cooldown = 150 / Math.max(1, level() / 2);
			if (enemy.properties().contains(Char.Property.BOSS) || enemy.properties().contains(Char.Property.MINIBOSS)){
				enemy.damage(enemy.HT / 4, WraithAmulet.this);
				GLog.i(Messages.get(WraithAmulet.this, "killboss"));
			} else {
				GLog.i(Messages.get(WraithAmulet.this, "killmobs"));
				enemy.die(WraithAmulet.this);
			}
			int dest = target;
			if (enemy.isAlive()){
				dest = hero.pos;
				float best = Float.MAX_VALUE;
				for (int i : PathFinder.NEIGHBOURS8){
					int c = target + i;
					if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && Actor.findChar(c) == null
							&& Dungeon.level.distance(hero.pos, c) < best){
						best = Dungeon.level.distance(hero.pos, c);
						dest = c;
					}
				}
			}
			if (dest != hero.pos) ScrollOfTeleportation.appear(hero, dest);
			Dungeon.observe();
			hero.sprite.emitter().start(ShadowParticle.UP, 0.05f, 10);
			Talent.onArtifactUsed(hero);
			updateQuickslot();
			hero.spendAndNext(1f);
		}

		@Override
		public String prompt() {
			return Messages.get(WraithAmulet.this, "selectkill");
		}
	};
}
