/*
 * Shattered Lab, content pack "Warped: melee weapons".
 * StoneCross: from Warped Pixel Dungeon (GabriWar, GPLv3), via Sprouted Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class StoneCross extends PackWeapon {

	{
		image = MeleeSheet.STONE_CROSS;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.9f;

		tier = 5;
		ACC = 0.8f; //0.8x accuracy
		DLY = 1.2f; //~0.83x speed
	}

	private static final int CHARGE_CAP = 20;
	private int charge = 0;

	@Override
	public int max(int lvl) {
		return  6*(tier+1) +    //36 base, up from 30
				lvl*(tier+1);   //scaling unchanged
	}

	@Override
	public int damageRoll(Char owner) {
		int damage = super.damageRoll(owner);
		if (charge >= CHARGE_CAP) {
			damage *= 5;
			SpatialSound.play(Assets.Sounds.HIT_STRONG, owner);
		}
		return damage;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (charge >= CHARGE_CAP) {
			charge = 0;
		}
		charge++;
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc") + " " + Messages.get(this, "charge", charge, CHARGE_CAP);
	}

	private static final String CHARGE = "charge";

	@Override
	public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CHARGE, charge);
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		charge = bundle.getInt(CHARGE);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target){
		return 2;
	}

	private int holyBoost(int level){
		return 8 + 2 * level;
	}

	private int blessTurns(int level){
		return 3 + level / 2;
	}

	private static boolean unholy(Char ch){
		return ch.properties().contains(Char.Property.UNDEAD) || ch.properties().contains(Char.Property.DEMONIC);
	}

	//a heavy blow, doubled against the undead and the demonic; the ground around it is hallowed
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		strike(hero, target, (h, enemy) -> {
			float multi = unholy(enemy) ? 2f : 1f;
			boolean killed = false;
			if (h.attack(enemy, multi, augment.damageFactor(holyBoost(buffedLvl())), Char.INFINITE_ACCURACY)){
				SpatialSound.play(Assets.Sounds.HIT_STRONG, enemy, 1f, 0.8f);
			}
			killed = !enemy.isAlive();
			SpatialSound.play(Assets.Sounds.CHARMS, enemy, 0.8f, 1.1f);
			int turns = blessTurns(buffedLvl());
			for (int n : PathFinder.NEIGHBOURS9){
				int c = enemy.pos + n;
				if (c < 0 || c >= Dungeon.level.length()) continue;
				if (Dungeon.level.heroFOV[c] && !Dungeon.level.solid[c]) CellEmitter.get(c).burst(Speck.factory(Speck.LIGHT), 2);
				Char ch = Actor.findChar(c);
				if (ch != null && ch.isAlive() && (ch == h || ch.alignment == Char.Alignment.ALLY)){
					Buff.prolong(ch, Bless.class, turns);
				}
			}
			if (killed) onAbilityKill(h, enemy);
		});
	}

	@Override
	public String abilityInfo() {
		return boostInfo(holyBoost(levelKnown ? buffedLvl() : 0), blessTurns(levelKnown ? buffedLvl() : 0));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat(level, holyBoost(level)) + ", " + blessTurns(level);
	}
}
