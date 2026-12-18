/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * KingAxe: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder legend. A legendary tier 5 axe (library only). The fork's summoned dwarf soldier and its 30% damage-reduction buff are not ported; the sixth blow grants a shield instead.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;

public class KingAxe extends PackWeapon {

	private int blows = 0;

	{
		image = WeaponsBSheet.KING_AXE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.9f;

		tier = 5;
		ACC = 1.67f;
	}

	@Override
	public int min(int lvl) {
		return 4 + lvl*2;
	}

	@Override
	public int max(int lvl) {
		return 32 + lvl*6;
	}

	//every sixth blow is a fresh full roll with a quarter of it again as lightning, and shields the wielder
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		blows++;
		if (blows > 5) {
			blows = 0;
			int dmg = damageRoll(attacker);
			defender.damage(dmg / 4, new DM100.LightningBolt());
			damage = dmg;
			Buff.affect(attacker, Barrier.class).setShield(5 + buffedLvl());
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String desc() {
		return super.desc() + "\n\n" + Messages.get(this, "blows", blows);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		if (target == null || (target instanceof Mob && ((Mob) target).surprisedBy(hero))) return 1;
		return 2;
	}

	//heavy blow: 1.65x, cannot miss, and daze a survivor
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		strike(hero, target, (h, enemy) -> {
			if (h.attack(enemy, 1.65f, 0, Char.INFINITE_ACCURACY)) {
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				Wound.hit(enemy);
				if (enemy.isAlive()) Buff.affect(enemy, Daze.class, Daze.DURATION);
				else onAbilityKill(h, enemy);
			}
		});
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("blows", blows);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		blows = bundle.getInt("blows");
	}
}
