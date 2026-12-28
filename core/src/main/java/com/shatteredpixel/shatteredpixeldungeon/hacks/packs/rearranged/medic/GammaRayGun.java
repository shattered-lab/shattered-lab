/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Medic's gamma ray gun: a ray that poisons the first enemy on its path or heals the first ally. Using it
 * again while it is still hot poisons the Medic herself. The Savior's ray can also turn enemies into allies.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PoisonParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.abilities.AngelWing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs.RadioactiveMutation;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs.SaviorAllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs.StimPack;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GammaRayGun extends Item {

	private static final ItemSprite.Glowing WHITE_FAST = new ItemSprite.Glowing( 0xFFFFFF, 0.33f );
	private static final ItemSprite.Glowing WHITE_SLOW = new ItemSprite.Glowing( 0xFFFFFF, 1f );

	{
		image = MedicSheet.GAMMA_RAY_GUN;

		defaultAction = AC_USE;
		usesTargeting = true;

		bones = false;
		unique = true;
	}

	public static final String AC_USE = "USE";

	private static float powerMulti( Hero hero ) {
		float multi = 1f;
		if (hero.hasTalent(Talent.HIGH_POWER)) {
			multi += 0.25f * hero.pointsInTalent(Talent.HIGH_POWER);
		}
		if (hero.hasTalent(Talent.HEALING_WING) && hero.buff(AngelWing.AngelWingBuff.class) != null) {
			multi += hero.pointsInTalent(Talent.HEALING_WING);
		}
		return multi;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals(AC_USE)) {
			usesTargeting = true;
			curUser = hero;
			curItem = this;
			GameScene.selectCell(shooter);
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		Hero hero = Dungeon.hero();
		if (hero == null) return null;
		GammaRayWarning buff = hero.buff(GammaRayWarning.class);
		if (buff == null) return null;
		return buff.getDuration() > 7 + hero.pointsInTalent(Talent.HIGH_POWER) ? WHITE_FAST : WHITE_SLOW;
	}

	@Override
	public String info() {
		String info = super.info();

		Hero hero = Dungeon.hero();
		if (hero != null) {
			GammaRayWarning buff = hero.buff(GammaRayWarning.class);

			if (buff != null) {
				if (buff.getDuration() > 7 + hero.pointsInTalent(Talent.HIGH_POWER)) {
					info += "\n\n" + Messages.get(this, "warning_high");
				} else {
					info += "\n\n" + Messages.get(this, "warning_low");
				}
			} else {
				info += "\n\n" + Messages.get(this, "warning_none");
			}
		}

		return info;
	}

	//shoots the ray at a cell; split from the cell selector so tests can call it
	public static void shoot( Hero user, int target ) {
		if (target == user.pos) {
			GLog.w(Messages.get(GammaRayGun.class, "cannot_self"));
			return;
		}
		Ballistica beam = new Ballistica(user.pos, target, Ballistica.PROJECTILE);
		Char ch = Actor.findChar(beam.collisionPos);
		if (ch != null) {
			if (ch.alignment == Char.Alignment.ENEMY) {
				Buff.affect(ch, Poison.class).set( Math.round((3f + 2f*Dungeon.depth / 3f) * powerMulti(user)) );
				if (Dungeon.level.heroFOV[ch.pos]) {
					CellEmitter.center( ch.pos ).burst( PoisonParticle.SPLASH, 3 );
				}
				if (user.hasTalent(Talent.RADIATION)) {
					Buff.affect(ch, RadioactiveMutation.class).set(6 - user.pointsInTalent(Talent.RADIATION));
				}
				if (user.subClass == HeroSubClass.SAVIOR) {
					int allyNumber = 0;
					for (Char mob : Actor.chars()) {
						if (mob.buff(SaviorAllyBuff.class) != null) {
							allyNumber++;
						}
					}
					if (ch instanceof Mob
							&& allyNumber < 2 + user.pointsInTalent(Talent.RECRUIT)
							&& !ch.isImmune(SaviorAllyBuff.class)
							&& Random.Float() < (ch.HT - ch.HP + 5*(1+user.pointsInTalent(Talent.APPEASE))) / (float)ch.HT) {

						AllyBuff.affectAndLoot((Mob)ch, user, SaviorAllyBuff.class);

						//the new ally is cured of its debuffs and fed
						for (Buff b : ch.buffs()){
							if (b.type == Buff.buffType.NEGATIVE
									&& !(b instanceof AllyBuff)
									&& !(b instanceof LostInventory)){
								b.detach();
							}
							if (b instanceof Hunger){
								((Hunger) b).satisfy(Hunger.STARVING);
							}
						}

						//the fork cast 0.2*points to int before multiplying, which made this heal 0; heals the 20/40/60% its text promises
						if (user.hasTalent(Talent.DELAYED_HEALING)) {
							Buff.affect(ch, Healing.class).setHeal(Math.round(0.2f*user.pointsInTalent(Talent.DELAYED_HEALING)*ch.HT), 0, 1);
						}
					}
				}
			}
			if (ch.alignment == Char.Alignment.ALLY && ch != user) {
				int healAmt = Math.round((5f + user.lvl/2f) * powerMulti(user));
				if (user.hasTalent(Talent.MEDICAL_RAY)) {
					healAmt = Math.round(healAmt * (1f + 0.2f * user.pointsInTalent(Talent.MEDICAL_RAY)));
				}
				MedicHooks.heal(ch, healAmt);

				if (user.hasTalent(Talent.ADRENALINE)) {
					Buff.prolong(ch, Adrenaline.class, 3*user.pointsInTalent(Talent.ADRENALINE));
					Buff.affect(ch, Poison.class).set(3*user.pointsInTalent(Talent.ADRENALINE));
				}

				if (user.hasTalent(Talent.STIMPACK)) {
					Buff.prolong(ch, StimPack.class, user.pointsInTalent(Talent.STIMPACK));
				}
			}
		}
		if (user.sprite != null && user.sprite.parent != null) {
			user.sprite.zap(target);
			user.sprite.parent.add( new GreenRay(user.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(beam.collisionPos)) );
		}

		//a hot gun hurts its user
		if (user.buff(GammaRayCooldown.class) != null) {
			if (user.buff(Poison.class) != null) {
				Buff.affect(user, Poison.class).extend(5 + Math.round(user.lvl/2f));
			} else {
				Buff.affect(user, Poison.class).set(5 + Math.round(user.lvl/2f));
			}
			BuffIndicator.refreshHero();
			CellEmitter.center( user.pos ).burst( PoisonParticle.SPLASH, 3 );
		}
		int duration = Random.NormalIntRange(3, 5) + user.pointsInTalent(Talent.HIGH_POWER);
		if (Random.Float() < 0.5f) {
			Buff.affect(user, GammaRayCooldown.class).set(duration);
		}
		Buff.affect(user, GammaRayWarning.class).set(10 + user.pointsInTalent(Talent.HIGH_POWER));
		user.spendAndNext(Actor.TICK);
	}

	private final CellSelector.Listener shooter = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target != null) {
				shoot(curUser, target);
			}
		}
		@Override
		public String prompt() {
			return Messages.get(SpiritBow.class, "prompt");
		}
	};

	//how long ago the gun was used: its glow and info tell the player how risky the next shot is
	public static class GammaRayWarning extends Buff {

		private int duration;

		public void set( int time ) {
			duration = time;
		}

		public int getDuration() {
			return duration;
		}

		@Override
		public boolean act() {
			duration -= TICK;
			spend(TICK);
			Item.updateQuickslot();
			if (duration <= 0) {
				detach();
			}
			return true;
		}

		private static final String DURATION = "duration";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(DURATION, duration);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			duration = bundle.getInt( DURATION );
		}
	}

	//while it lasts the gun is hot: the next shot poisons the Medic
	public static class GammaRayCooldown extends Buff {

		private int duration;

		public void set( int time ) {
			duration = time;
		}

		@Override
		public boolean act() {
			duration -= TICK;
			spend(TICK);
			if (duration <= 0) {
				detach();
			}
			return true;
		}

		private static final String DURATION = "duration";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(DURATION, duration);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			duration = bundle.getInt( DURATION );
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return -1;
	}
}
