/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Therapist's first aid: a hit gives her an action button that heals 40% of the damage of the last hit
 * (taken before armor). After using it she must kill an enemy, or wait with the talent quick preparing.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicHooks;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class FirstAidBuff extends Buff implements ActionIndicator.Action {
	{
		type = buffType.POSITIVE;
	}

	int recentDamage = 0;

	public static final String RECENT_DAMAGE = "recentDamage";

	public void set(int damage) {
		ActionIndicator.setAction(this);
		this.recentDamage = damage;
	}

	@Override
	public boolean attachTo(Char target) {
		if (super.attachTo(target)){
			ActionIndicator.setAction(this);
			return true;
		} else {
			return false;
		}
	}

	@Override
	public void detach() {
		ActionIndicator.clearAction(this);
		super.detach();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(RECENT_DAMAGE, recentDamage);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		recentDamage = bundle.getInt(RECENT_DAMAGE);
	}

	@Override
	public String actionName() {
		return Messages.get(this, "action_name");
	}

	@Override
	public int actionIcon() {
		return MedicClass.ICONS + MedicSheet.ICON_FIRST_AID;
	}

	@Override
	public int indicatorColor() {
		return 0x00FA6C;
	}

	@Override
	public void doAction() {
		Hero hero = Party.of(this);
		if (hero.hasTalent(Talent.OINTMENT)) {
			float healPercent = 1f/(float)(1+hero.pointsInTalent(Talent.OINTMENT));
			Healing healing = Buff.affect(hero, Healing.class);
			healing.setHeal(healAmt(), healPercent, 0, true); //the fork's applyVialEffect()
		} else {
			MedicHooks.heal(hero, healAmt());
		}
		onHeal();
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		Buff.affect(hero, FirstAidBuffCooldown.class).set();

		detach();
	}

	@Override
	public Visual secondaryVisual() {
		int healAmt = healAmt();
		BitmapText txt = new BitmapText(PixelScene.pixelFont);
		txt.text( Integer.toString(healAmt) );
		txt.hardlight(CharSprite.POSITIVE);
		txt.measure();
		return txt;
	}

	public int healAmt() {
		if (Party.of(this).hasTalent(Talent.OINTMENT)) {
			return Math.max(1, Math.round(recentDamage * 0.4f * (1+0.25f*Party.of(this).pointsInTalent(Talent.OINTMENT))));
		} else {
			return Math.max(1, Math.round(recentDamage * 0.4f));
		}
	}

	public void onHeal() {
		Hero hero = Party.of(this);
		if (hero.hasTalent(Talent.COMPRESS_BANDAGE)) {
			Buff.prolong(hero, PainKiller.class, hero.pointsInTalent(Talent.COMPRESS_BANDAGE));
		}
		if (hero.hasTalent(Talent.ANTIBIOTICS)) {
			switch (hero.pointsInTalent(Talent.ANTIBIOTICS)) {
				case 3:
					Buff.prolong(hero, PotionOfCleansing.Cleanse.class, 2f);
				case 2:
					Buff.prolong(hero, BlobImmunity.class, 2f);
				case 1: default:
					for (Buff b : hero.buffs()){
						if (b.type == Buff.buffType.NEGATIVE
								&& !(b instanceof AllyBuff)
								&& !(b instanceof LostInventory)){
							b.detach();
						}
					}
			}
		}
		if (hero.hasTalent(Talent.SPLINT)) {
			Buff.affect(hero, GreaterHaste.class).set(Party.of(this).pointsInTalent(Talent.SPLINT));
		}
		if (hero.hasTalent(Talent.DEFIBRILLATOR)) {
			Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);

			ArrayList<Lightning.Arc> arcs = new ArrayList<>();
			ArrayList<Char> affected = new ArrayList<>();

			for (int c : PathFinder.NEIGHBOURS8) {
				Char enemy = findChar(hero.pos + c);
				if (enemy instanceof Mob) {
					Shocking.arc(hero, enemy, 2, affected, arcs);
				}
			}
			for (Char ch : affected) {
				if (ch.alignment != hero.alignment) {
					ch.damage(healAmt()*hero.pointsInTalent(Talent.DEFIBRILLATOR), hero);
				}
			}
			hero.sprite.parent.addToFront( new Lightning( arcs, null ) );
		}
	}

	//until it ends first aid cannot come back; a kill ends it (MedicHooks.onMobDeath)
	public static class FirstAidBuffCooldown extends Buff {
		private float coolDown;
		private int maxCoolDown;

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0x00FA6C);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (maxCoolDown - coolDown)/ maxCoolDown);
		}

		@Override
		public String iconTextDisplay() {
			if (coolDown <= 0) {
				return "";
			}
			return Messages.decimalFormat("#", coolDown);
		}

		public void kill() {
			detach();
			BuffIndicator.refreshHero();
		}

		public void set() {
			switch (Party.of(this).pointsInTalent(Talent.QUICK_PREPARE)) {
				case 0: default:
					maxCoolDown = -1;
					break;
				case 1:
					maxCoolDown = 50;
					break;
				case 2:
					maxCoolDown = 30;
					break;
				case 3:
					maxCoolDown = 20;
					break;
			}
			coolDown = maxCoolDown;
		}

		@Override
		public boolean act() {
			if (Party.of(this).hasTalent(Talent.QUICK_PREPARE)) {
				if ((coolDown -= TICK) <= 0) {
					detach();
				}
				spend(TICK);
				return true;
			} else {
				return super.act();
			}
		}

		@Override
		public String desc() {
			if (maxCoolDown == -1) {
				return Messages.get(this, "desc_kill");
			} else {
				return Messages.get(this, "desc", Messages.decimalFormat("#.##", coolDown));
			}
		}

		private static final String MAXCOOLDOWN = "maxCoolDown";
		private static final String COOLDOWN  = "cooldown";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(MAXCOOLDOWN, maxCoolDown);
			bundle.put(COOLDOWN, coolDown);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			maxCoolDown = bundle.getInt( MAXCOOLDOWN );
			coolDown = bundle.getFloat( COOLDOWN );
		}
	}
}
