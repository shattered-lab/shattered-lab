/*
 * Shattered Lab, content pack "Magic Ling: items".
 * MagneticCrown: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

//drags a creature in sight to a chosen cell. Enemies in range are dragged first. The fork levelled the crown
//on triggered traps (a hook in the trap code); here every use gives experience instead
public class MagneticCrown extends Artifact {

	public static final String AC_ACTIVATE = "ACTIVATE";

	{
		image = MLItemSheet.MAGNETIC_CROWN;

		levelCap = 10;
		charge = 3;
		chargeCap = 3;

		defaultAction = AC_ACTIVATE;
	}

	private int range(){
		return (int) (3 + level() * 0.5f);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && charge > 0 && !cursed){
			actions.add(AC_ACTIVATE);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (hero.buff(MagicImmune.class) != null) return;
		if (action.equals(AC_ACTIVATE)){
			if (!isEquipped(hero)){
				GLog.w(Messages.get(this, "no_equip"));
			} else if (cursed){
				GLog.w(Messages.get(this, "cursed"));
			} else if (charge <= 0){
				GLog.w(Messages.get(this, "no_charge"));
			} else {
				GameScene.selectCell(selector);
			}
		}
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Recharge();
	}

	@Override
	public String desc() {
		String desc = Messages.get(this, "desc");
		if (isEquipped(Dungeon.hero())){
			if (cursed) desc += "\n\n" + Messages.get(this, "desc_cursed");
			else desc += "\n\n" + Messages.get(this, "desc_range", range());
		}
		return desc;
	}

	@Override
	public String status() {
		if (cursed || !isEquipped(Dungeon.hero())) return null;
		return Messages.format("%d/%d", charge, chargeCap);
	}

	private int priority(Char ch){
		if (ch.alignment == Char.Alignment.ENEMY) return 3;
		else if (Party.isHero(ch)) return 2;
		else if (ch.alignment == Char.Alignment.ALLY) return 1;
		else return 0;
	}

	private final CellSelector.Listener selector = new CellSelector.Listener() {

		@Override
		public void onSelect(Integer target) {
			if (target == null) return;
			Hero hero = Dungeon.hero();
			if (!Dungeon.level.heroFOV[target]){
				GLog.w(Messages.get(MagneticCrown.this, "no_vision"));
				return;
			}
			int range = range();
			boolean enemyNear = false;
			for (Char ch : Actor.chars()){
				if (Dungeon.level.heroFOV[ch.pos] && ch.alignment == Char.Alignment.ENEMY
						&& !ch.properties().contains(Char.Property.IMMOVABLE)
						&& Dungeon.level.distance(hero.pos, ch.pos) <= range){
					enemyNear = true;
					break;
				}
			}
			Char nearest = null;
			float minDist = Float.MAX_VALUE;
			for (Char ch : Actor.chars()){
				if (!Dungeon.level.heroFOV[ch.pos]) continue;
				if (ch.properties().contains(Char.Property.IMMOVABLE)) continue;
				if (enemyNear ? ch.alignment != Char.Alignment.ENEMY
						: ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC) continue;
				float dist = Dungeon.level.distance(target, ch.pos);
				if (dist > range) continue;
				Ballistica path = new Ballistica(ch.pos, target, Ballistica.PROJECTILE);
				if (path.collisionPos != target && Dungeon.level.solid[path.collisionPos]) continue;
				if (nearest == null || dist < minDist || (dist == minDist && priority(ch) > priority(nearest))){
					minDist = dist;
					nearest = ch;
				}
			}
			if (nearest == null){
				GLog.w(Messages.get(MagneticCrown.this, enemyNear ? "no_enemy_in_range" : "no_target"));
				return;
			}

			charge--;
			gainExp();
			Talent.onArtifactUsed(hero);

			Ballistica trajectory = new Ballistica(nearest.pos, target, Ballistica.PROJECTILE);
			int newPos = trajectory.collisionPos;
			if (Dungeon.level.solid[newPos] || (Actor.findChar(newPos) != null && newPos != nearest.pos)){
				int bestPos = nearest.pos;
				float bestDist = Float.MAX_VALUE;
				for (int i : PathFinder.NEIGHBOURS8){
					int check = newPos + i;
					if (check >= 0 && check < Dungeon.level.length() && Dungeon.level.passable[check]
							&& Actor.findChar(check) == null){
						float dist = Dungeon.level.distance(target, check);
						if (dist < bestDist){
							bestDist = dist;
							bestPos = check;
						}
					}
				}
				newPos = bestPos;
			}
			if (newPos != nearest.pos){
				Actor.add(new Pushing(nearest, nearest.pos, newPos));
				nearest.pos = newPos;
				Dungeon.level.occupyCell(nearest);
				if (nearest != hero) Buff.affect(nearest, Roots.class, 1f);
				else Dungeon.observe();
			}
			CellEmitter.get(nearest.pos).burst(ShadowParticle.UP, 5);
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			updateQuickslot();
			hero.spendAndNext(1f);
		}

		@Override
		public String prompt() {
			return Messages.get(MagneticCrown.this, "prompt");
		}
	};

	private void gainExp(){
		exp += 10;
		int needed = 50 + 7 * level();
		while (exp >= needed && level() < levelCap){
			exp -= needed;
			upgrade();
			GLog.p(Messages.get(this, "levelup"));
			needed = 50 + 7 * level();
		}
	}

	@Override
	public Item upgrade() {
		super.upgrade();
		chargeCap = Math.min(10, chargeCap + 1);
		charge = chargeCap;
		return this;
	}

	@Override
	public void charge(Hero target, float amount) {
		if (cursed || target.buff(MagicImmune.class) != null) return;
		if (charge < chargeCap){
			if (!isEquipped(target)) amount *= 0.75f;
			partialCharge += 0.25f * amount;
			while (partialCharge >= 1f){
				charge++;
				partialCharge--;
			}
			if (charge >= chargeCap){
				partialCharge = 0;
				charge = chargeCap;
			}
			updateQuickslot();
		}
	}

	public class Recharge extends ArtifactBuff {

		@Override
		public boolean act() {
			LockedFloor lock = target.buff(LockedFloor.class);
			if (charge < chargeCap && !cursed && target.buff(MagicImmune.class) == null
					&& (lock == null || lock.regenOn())){
				partialCharge += RingOfEnergy.artifactChargeMultiplier(target) / (50f - level());
				while (partialCharge >= 1f){
					charge++;
					partialCharge -= 1f;
					if (charge >= chargeCap){
						partialCharge = 0;
						break;
					}
				}
			}
			updateQuickslot();
			spend(TICK);
			return true;
		}
	}
}
