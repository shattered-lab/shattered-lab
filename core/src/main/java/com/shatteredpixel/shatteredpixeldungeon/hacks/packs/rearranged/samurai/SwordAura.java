/*
 * Shattered Lab, content pack "Re-ARranged: Samurai".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Slasher's sword energy: his hits store their damage, and the action button releases it as a sword
 * wave that hits every enemy in a line for the stored amount.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.samurai;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Projecting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SwordAura extends Buff implements ActionIndicator.Action {

	{
		type = buffType.NEUTRAL;
		announced = false;
	}

	public static final int BASE_MAX = 60;

	//the wave stops at its target cell or at a wall, flying through characters
	private static final int DASH = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;

	private static Image cross;

	private int damage = 0;

	//the shooter is waiting for a cell (the fork asked the scene; we keep our own flag)
	private boolean aiming = false;

	public int damageUse(){
		return damage;
	}

	private int points(Talent t){
		return hero() == null ? 0 : hero().pointsInTalent(t);
	}

	private float storeMulti(){
		return 1 + points(Talent.MIND_FOCUSING) / 3f;
	}

	public int maxDamage(){
		return BASE_MAX + 30 * points(Talent.STORED_POWER);
	}

	public void hit(int damage){
		this.damage += Math.round(damage * storeMulti());
		this.damage = Math.min(this.damage, maxDamage());
		ActionIndicator.setAction(this);
		if (this.damage <= 0) detach();
	}

	public void use(){
		use(0);
	}

	public void use(int recoverAmt){
		damage -= Math.round(damageUse() * (1 - 0.1f * (1 + points(Talent.ENERGY_SAVING)))) - recoverAmt;
		if (damage <= 0){
			detach();
		}
	}

	@Override
	public void detach(){
		super.detach();
		ActionIndicator.clearAction(this);
	}

	private static final String DAMAGE = "damage";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(DAMAGE, damage);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		damage = bundle.getInt(DAMAGE);
		ActionIndicator.setAction(this);
	}

	@Override
	public int icon(){
		return BuffIndicator.IMBUE;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(0xFF2A00);
	}

	@Override
	public float iconFadePercent(){
		return Math.max(0, (maxDamage() - damage) / (float) maxDamage());
	}

	@Override
	public String iconTextDisplay(){
		return Integer.toString(damage);
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", damage, maxDamage(), damageUse());
	}

	@Override
	public String actionName(){
		return Messages.get(this, "action");
	}

	@Override
	public int actionIcon(){
		return SamuraiClass.ICONS + SamuraiSheet.ICON_SWORD_AURA;
	}

	@Override
	public int indicatorColor(){
		return 0xFF2A00;
	}

	@Override
	public void doAction(){
		Hero hero = hero();
		if (hero == null) return;
		Char lastTarget = QuickSlotButton.lastTarget;
		if (aiming){
			//second press: fire at the last target
			if (canAutoAim(lastTarget)){
				int cell = QuickSlotButton.autoAim(lastTarget, knockAura());
				if (cell == -1) return;
				GameScene.cancelCellSelector();
				knockAura().cast(hero, cell);
			}
		} else {
			if (canAutoAim(lastTarget)){
				removeCross();
				cross = Icons.TARGET.get();
				lastTarget.sprite.parent.addToFront(cross);
				cross.point(lastTarget.sprite.center(cross));
			}
			aiming = true;
			GameScene.selectCell(shooter);
		}
	}

	private static void removeCross(){
		if (cross != null){
			cross.killAndErase();
			cross = null;
		}
	}

	private boolean canAutoAim(Char lastTarget){
		return lastTarget != null && lastTarget.isAlive() && lastTarget.isActive()
				&& lastTarget.alignment != Char.Alignment.ALLY
				&& hero().fieldOfView != null && hero().fieldOfView[lastTarget.pos];
	}

	public Aura knockAura(){
		return new Aura();
	}

	//the sword wave: a thrown "weapon" that hits everything on its path for the stored energy
	//(a throwing knife underneath only so that it flies without spinning)
	public class Aura extends ThrowingKnife {

		{
			image = SamuraiSheet.SWORD_AURA;
			hitSound = Assets.Sounds.HIT_SLASH;
			tier = 1;
		}

		@Override
		public float accuracyFactor(Char owner, Char target){
			return super.accuracyFactor(owner, target) * Char.INFINITE_ACCURACY;
		}

		@Override
		public int max(){
			return SwordAura.this.damageUse();
		}

		@Override
		public int max(int lvl){
			return SwordAura.this.damageUse();
		}

		@Override
		public int damageRoll(Char owner){
			return SwordAura.this.damageUse();
		}

		//no damage bonus for excess strength
		@Override
		public int STRReq(int lvl){
			return hero() == null ? 10 : hero().STR();
		}

		@Override
		public Item split(int amount){
			return this;
		}

		@Override
		public int proc(Char attacker, Char defender, int damage){
			int dmg = super.proc(attacker, defender, damage);
			Hero hero = hero();
			if (hero != null && hero.hasTalent(Talent.ARCANE_POWER) && hero.belongings.weapon != null
					&& Random.Float() < hero.pointsInTalent(Talent.ARCANE_POWER) / 3f){
				dmg = hero.belongings.weapon.proc(attacker, defender, dmg);
			}
			return dmg;
		}

		//the wave flies through characters and stops at walls; with arcane power and a projecting weapon it
		//can sometimes reach through them
		@Override
		public int throwPos(Hero user, int dst){
			if (user.hasTalent(Talent.ARCANE_POWER)
					&& user.belongings.weapon instanceof MeleeWeapon
					&& ((Weapon) user.belongings.weapon).hasEnchant(Projecting.class, user)
					&& Random.Float() < user.pointsInTalent(Talent.ARCANE_POWER) / 3f){
				if ((Dungeon.level.passable[dst] || Dungeon.level.avoid[dst] || Actor.findChar(dst) != null)
						&& Dungeon.level.distance(user.pos, dst) <= Math.round(3 * Weapon.Enchantment.genericProcChanceMultiplier(user))){
					return dst;
				}
				return new Ballistica(user.pos, dst, Ballistica.PROJECTILE).collisionPos;
			}
			return new Ballistica(user.pos, dst, DASH).collisionPos;
		}

		@Override
		protected void onThrow(int cell){
			Hero hero = hero();
			int hitChar = 0;
			if (cell != hero.pos){
				Ballistica aim = new Ballistica(hero.pos, cell, DASH);
				ArrayList<Char> chars = new ArrayList<>();
				for (int c : aim.subPath(1, aim.dist)){
					Char ch = Actor.findChar(c);
					if (ch != null && !com.shatteredpixel.shatteredpixeldungeon.coop.CoopRules.spared(hero, ch)) chars.add(ch);
				}
				//a wave that went through a wall (arcane power with projecting) also hits its target
				Char target = Actor.findChar(cell);
				if (target != null && target != hero && !chars.contains(target)) chars.add(target);
				for (Char ch : chars){
					if (curUser.shoot(ch, this)){
						hitChar++;
						if (hero.hasTalent(Talent.WIND_BLAST) && ch.isAlive()){
							ch.damage(5 * hero.pointsInTalent(Talent.WIND_BLAST), new MagicDamage());
						}
					}
				}
			}
			if (hero.hasTalent(Talent.ENERGY_COLLECT)){
				SwordAura.this.use(hitChar * Math.round(damageUse() / (float) (7 - hero.pointsInTalent(Talent.ENERGY_COLLECT))));
			} else {
				SwordAura.this.use();
			}

			Invisibility.dispel();
			if (hero.buff(Sheath.Sheathing.class) != null){
				hero.buff(Sheath.Sheathing.class).detach();
			}
		}

		@Override
		public void throwSound(){
			Sample.INSTANCE.play(Assets.Sounds.MISS);
		}
	}

	private final CellSelector.Listener shooter = new CellSelector.Listener(){
		@Override
		public void onSelect(Integer target){
			aiming = false;
			Hero hero = hero();
			if (target != null && hero != null){
				if (target == hero.pos){
					GLog.w(Messages.get(SwordAura.class, "cannot_hero"));
				} else {
					knockAura().cast(hero, target);
				}
			}
			removeCross();
		}

		@Override
		public String prompt(){
			return Messages.get(SpiritBow.class, "prompt");
		}
	};

	//the extra magic damage of the wind blast talent
	public static class MagicDamage {}

	static {
		//magic damage for anti-magic, magic immunity and elemental resistance, as in the fork
		AntiMagic.RESISTS.add(MagicDamage.class);
	}
}
