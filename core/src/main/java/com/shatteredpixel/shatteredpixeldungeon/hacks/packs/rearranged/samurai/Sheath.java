/*
 * Shattered Lab, content pack "Re-ARranged: Samurai".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The samurai's sheath: using it sheathes the melee weapon, which makes the next attack more accurate and
 * likelier to be critical. The Master subclass gets the flash slash (a sheathed attack that takes no time
 * while it keeps landing critical hits) and the dash attack (an action button that blinks to an enemy).
 * The buffs of the samurai's critical hits live here too.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.utils.BArray;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class Sheath extends Item {

	public static final String AC_USE = "USE";

	{
		image = SamuraiSheet.SHEATH;
		defaultAction = AC_USE;

		unique = true;
		bones = false;
	}

	@Override
	public ArrayList<String> actions(Hero hero){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action){
		super.execute(hero, action);
		if (action.equals(AC_USE)){
			if (hero.belongings.weapon instanceof MeleeWeapon){
				if (hero.buff(Sheathing.class) != null){
					hero.buff(Sheathing.class).detach();
				} else {
					Buff.affect(hero, Sheathing.class);
				}
				hero.spendAndNext(Actor.TICK);
			} else {
				GLog.w(Messages.get(this, "no_weapon"));
			}
		}
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public int value(){
		return -1;
	}

	//the Master's flash slash: a sheathed attack while the flash slash isn't cooling down
	public static boolean isFlashSlash(Hero hero){
		return hero != null && hero.subClass == HeroSubClass.MASTER
				&& hero.buff(Sheathing.class) != null
				&& hero.buff(FlashSlashCooldown.class) == null
				&& hero.buff(DashAttackTracker.class) == null;
	}

	private static boolean canDash(Hero hero){
		return hero != null && hero.subClass == HeroSubClass.MASTER && hero.buff(DashAttackCooldown.class) == null;
	}

	public static class Sheathing extends Buff implements ActionIndicator.Action {

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		public int pos = -1;

		@Override
		public boolean attachTo(Char target){
			if (super.attachTo(target)){
				if (Party.isHero(target)){
					Dungeon.observe();
					if (canDash(Party.of(this))) ActionIndicator.setAction(this);
				}
				return true;
			} else {
				return false;
			}
		}

		@Override
		public void detach(){
			super.detach();
			if (Party.isHero(target)){
				Dungeon.observe();
				GameScene.updateFog();
			}
			ActionIndicator.clearAction(this);
		}

		@Override
		public boolean act(){
			Hero hero = target instanceof Hero ? (Hero) target : null;
			if (hero != null && hero.subClass == HeroSubClass.MASTER){
				if (canDash(hero)) ActionIndicator.setAction(this);
				else ActionIndicator.clearAction(this);
			}

			if (pos == -1) pos = target.pos;
			if (hero == null || pos != target.pos || !(hero.belongings.weapon instanceof MeleeWeapon)){
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public String actionName(){
			return Messages.get(this, "action");
		}

		@Override
		public int actionIcon(){
			return HeroIcon.PREPARATION;
		}

		@Override
		public int indicatorColor(){
			return 0x171717;
		}

		@Override
		public void doAction(){
			GameScene.selectCell(attack);
		}

		private static final String POS = "pos";

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(POS, pos);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			pos = bundle.getInt(POS);
		}

		@Override
		public int icon(){
			return BuffIndicator.PREPARATION;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0.6f, 0.8f, 1f);
		}

		public int blinkDistance(){
			return 500;
		}

		private void blinkTo(Hero hero, int dest, int facing){
			hero.pos = dest;
			Dungeon.level.occupyCell(hero);
			//prevents the hero from being interrupted by seeing new enemies
			Dungeon.observe();
			GameScene.updateFog();
			hero.checkVisibleMobs();

			hero.sprite.place(hero.pos);
			hero.sprite.turnTo(hero.pos, facing);
			CellEmitter.get(hero.pos).burst(Speck.factory(Speck.WOOL), 6);
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
		}

		//the Master's dash attack: blink next to an enemy and attack it, or to an empty cell (then the dash
		//cools down)
		private final CellSelector.Listener attack = new CellSelector.Listener(){
			@Override
			public void onSelect(Integer cell){
				Hero hero = Dungeon.hero();
				if (cell == null || hero == null) return;
				final Char enemy = Actor.findChar(cell);
				if (enemy != null){
					if (hero.isCharmedBy(enemy) || enemy instanceof NPC || enemy == hero){
						GLog.w(Messages.get(Sheathing.class, "no_target"));
					} else {
						//just attack them then!
						if (hero.canAttack(enemy)){
							hero.curAction = new HeroAction.Attack(enemy);
							hero.next();
							return;
						}

						PathFinder.buildDistanceMap(hero.pos, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null), blinkDistance());
						int dest = -1;
						for (int i : PathFinder.NEIGHBOURS8){
							//cannot blink into a cell that's occupied or impassable, only over them
							if (Actor.findChar(cell + i) != null) continue;
							if (!Dungeon.level.passable[cell + i] && !(hero.flying && Dungeon.level.avoid[cell + i])){
								continue;
							}

							if (dest == -1 || PathFinder.distance[dest] > PathFinder.distance[cell + i]){
								dest = cell + i;
							//if two cells have the same pathfinder distance, prioritize the one with the closest true distance to the hero
							} else if (PathFinder.distance[dest] == PathFinder.distance[cell + i]){
								if (Dungeon.level.trueDistance(hero.pos, dest) > Dungeon.level.trueDistance(hero.pos, cell + i)){
									dest = cell + i;
								}
							}
						}

						if (dest == -1 || PathFinder.distance[dest] == Integer.MAX_VALUE || hero.rooted){
							GLog.w(Messages.get(Sheathing.class, "cannot_dash"));
							if (hero.rooted) PixelScene.shake(1, 1f);
							return;
						}

						Buff.affect(hero, DashAttackTracker.class);
						if (hero.hasTalent(Talent.INNER_EYE)){
							Buff.affect(hero, DashAttackVision.class, 2f);
						}

						blinkTo(hero, dest, cell);

						hero.curAction = new HeroAction.Attack(enemy);
						hero.next();
					}
				} else {
					PathFinder.buildDistanceMap(hero.pos, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null), blinkDistance());
					if (!Dungeon.level.passable[cell] && !(hero.flying && Dungeon.level.avoid[cell])){
						GLog.w(Messages.get(Sheathing.class, "cannot_dash"));
						return;
					}
					if (PathFinder.distance[cell] == Integer.MAX_VALUE || hero.rooted){
						GLog.w(Messages.get(Sheathing.class, "cannot_dash"));
						if (hero.rooted) PixelScene.shake(1, 1f);
						return;
					}

					blinkTo(hero, cell, cell);

					hero.spendAndNext(Actor.TICK);

					GLog.w(Messages.get(Sheathing.class, "no_target"));
					Buff.prolong(hero, DashAttackCooldown.class, 100 - 10 * hero.pointsInTalent(Talent.DYNAMIC_PREPARATION));
					if (hero.buff(DashAttackAcceleration.class) != null){
						hero.buff(DashAttackAcceleration.class).detach();
					}
					ActionIndicator.clearAction(Sheathing.this);
				}
			}

			@Override
			public String prompt(){
				return Messages.get(SpiritBow.class, "prompt");
			}
		};
	}

	//the attack being made is a critical hit (set by the damage roll, cleared after the attack)
	public static class CriticalAttack extends Buff {}

	//the next hits are certain to be critical
	public static class CertainCrit extends Buff {

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		private int hitAmount = 0;

		public void set(int amount){
			hitAmount = amount;
		}

		public int left(){
			return hitAmount;
		}

		public void hit(){
			hitAmount--;
			if (hitAmount <= 0){
				detach();
			}
		}

		private static final String HIT_AMOUNT = "hitAmount";

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(HIT_AMOUNT, hitAmount);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			hitAmount = bundle.getInt(HIT_AMOUNT);
		}

		@Override
		public String iconTextDisplay(){
			return String.valueOf(hitAmount);
		}

		@Override
		public int icon(){
			return BuffIndicator.MARK;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(1f, 0.85f, 0.2f);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", hitAmount);
		}
	}

	public static class FlashSlashCooldown extends FlavourBuff {
		public int icon(){ return BuffIndicator.TIME; }
		public void tintIcon(Image icon){ icon.hardlight(0x586EDB); }
		public float iconFadePercent(){ return Math.max(0, visualcooldown() / 30); }
	}

	public static class DashAttackCooldown extends FlavourBuff {
		public int icon(){ return BuffIndicator.TIME; }
		public void tintIcon(Image icon){ icon.hardlight(0xFF7F00); }
		public float iconFadePercent(){ return Math.max(0, visualcooldown() / 100); }
	}

	//the attack being made is a dash attack
	public static class DashAttackTracker extends Buff {}

	//mind vision of the inner eye talent after a dash
	public static class DashAttackVision extends FlavourBuff {}

	public static class DashAttackAcceleration extends FlavourBuff {

		{
			type = buffType.POSITIVE;
			announced = false;
		}

		public static final float DURATION = 10f;

		float dmgMulti = 1;

		public void hit(Hero hero){
			dmgMulti += 0.05f;
			dmgMulti = Math.min(dmgMulti, 1 + 0.25f * hero.pointsInTalent(Talent.ACCELERATION));
		}

		public float getDmgMulti(){
			return dmgMulti;
		}

		@Override
		public float iconFadePercent(){
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}

		private static final String MULTI = "dmgMulti";

		@Override
		public void storeInBundle(Bundle bundle){
			super.storeInBundle(bundle);
			bundle.put(MULTI, dmgMulti);
		}

		@Override
		public void restoreFromBundle(Bundle bundle){
			super.restoreFromBundle(bundle);
			dmgMulti = bundle.getFloat(MULTI);
		}

		@Override
		public int icon(){
			return BuffIndicator.MOMENTUM;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(1f, 0.5f, 0f);
		}

		@Override
		public String desc(){
			return Messages.get(this, "desc", Messages.decimalFormat("#", dmgMulti * 100), dispTurns());
		}
	}
}
