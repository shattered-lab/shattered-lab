/*
 * Shattered Lab
 * The mutation buff of the MutatedCreatures rule. Ported from Magic Ling Pixel Dungeon (LingASDJ, GPLv3);
 * the six kinds and their numbers come from that challenge's description. All hooks are static and do
 * nothing for a character without the buff.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Mutation extends Buff {

	public enum Kind {
		FAILED   (0x8F8F8F, 1.30f, 0.65f),
		EXPLOSIVE(0x005826, 0.50f, 0.70f),
		COMPLETE (0xFF8000, 1.50f, 1.25f),
		DANGEROUS(0xE61739, 1.00f, 1.20f),
		SMOKE    (0x7799AA, 1.00f, 0.90f),
		PHASE    (0xB085D5, 1.00f, 1.00f);

		public final int color;
		public final float speed, attack;

		Kind(int color, float speed, float attack){
			this.color = color;
			this.speed = speed;
			this.attack = attack;
		}

		public String key(){
			return name().toLowerCase();
		}
	}

	{
		type = buffType.NEGATIVE;
		revivePersists = true;
	}

	public Kind kind = Kind.FAILED;
	//phase: hits landed so far (it teleports after each of the first 4) and the regeneration counter
	public int hits = 0;
	private int regen = 0;

	public static final int PHASE_TELEPORTS = 4;

	//explosive 5%, the five others share the rest
	public static Kind roll(){
		if (Random.Float() < 0.05f) return Kind.EXPLOSIVE;
		Kind[] rest = {Kind.FAILED, Kind.COMPLETE, Kind.DANGEROUS, Kind.SMOKE, Kind.PHASE};
		return Random.element(rest);
	}

	public static Mutation give(Char ch){
		Mutation m = new Mutation();
		m.kind = roll();
		m.attachTo(ch);
		return m;
	}

	// ---------------------------------------------------------- buff

	@Override
	public int icon(){
		return BuffIndicator.CORRUPT;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(kind.color);
	}

	@Override
	public void fx(boolean on){
		if (on) target.sprite.aura(kind.color, 3);
		else target.sprite.clearAura();
	}

	@Override
	public String name(){
		return Messages.get(this, "name_" + kind.key());
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc_" + kind.key());
	}

	@Override
	public boolean act(){
		//phase: slowly mends while the hero can't see it
		if (kind == Kind.PHASE && target.isAlive() && target.HP < target.HT
				&& Dungeon.level != null && !Dungeon.level.heroFOV[target.pos]){
			if (++regen >= 3){
				regen = 0;
				target.HP++;
			}
		}
		spend(TICK);
		return true;
	}

	private static final String KIND = "kind";
	private static final String HITS = "hits";
	private static final String REGEN = "regen";

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(KIND, kind.name());
		bundle.put(HITS, hits);
		bundle.put(REGEN, regen);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		try {
			kind = Kind.valueOf(bundle.getString(KIND));
		} catch (Exception e){
			kind = Kind.FAILED;
		}
		hits = bundle.getInt(HITS);
		regen = bundle.getInt(REGEN);
	}

	// ---------------------------------------------------------- hooks (//SHD in Char, Mob)

	private static Mutation of(Char ch){
		return ch == null ? null : ch.buff(Mutation.class);
	}

	//multiplier of speed()
	public static float speedFactor(Char ch){
		Mutation m = of(ch);
		return m == null ? 1f : m.kind.speed;
	}

	//multiplier of the damage a character deals in melee
	public static float attackFactor(Char ch){
		Mutation m = of(ch);
		return m == null ? 1f : m.kind.attack;
	}

	//multiplier of the damage a character takes
	public static float damageTakenFactor(Char ch){
		Mutation m = of(ch);
		float f = m != null && m.kind == Kind.COMPLETE ? 0.9f : 1f;
		//the Boss Rush Easy tier blessing (Magic Ling BlessBossRushLow): 20% less damage taken
		return f * com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.RushBuffs.damageTakenFactor(ch);
	}

	//the character hit an enemy
	public static void onAttack(Char ch, Char enemy){
		Mutation m = of(ch);
		if (m == null || enemy == null) return;
		switch (m.kind){
			case DANGEROUS:
				if (Random.Float() < 0.10f) Buff.affect(enemy, Bleeding.class).set(5);
				break;
			case SMOKE:
				if (Random.Float() < 0.10f) Buff.prolong(enemy, Vertigo.class, 4f);
				break;
			case PHASE:
				if (m.hits < PHASE_TELEPORTS){
					m.hits++;
					if (ch.isAlive()) ScrollOfTeleportation.teleportChar(ch, Mutation.class);
				}
				break;
			default:
		}
	}

	//smoke: attacks from 2 tiles away along a clear line
	public static boolean reach(Char ch, Char enemy){
		Mutation m = of(ch);
		if (m == null || m.kind != Kind.SMOKE) return false;
		return ch.fieldOfView != null && ch.fieldOfView[enemy.pos]
				&& Dungeon.level.distance(ch.pos, enemy.pos) <= 2
				&& new Ballistica(ch.pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
	}

	//the character died: explosive blows up, dangerous may raise the alarm
	public static void onDeath(Mob mob){
		Mutation m = of(mob);
		if (m == null || Dungeon.level == null) return;
		if (m.kind == Kind.EXPLOSIVE){
			new Bomb().explode(mob.pos);
		} else if (m.kind == Kind.DANGEROUS && Random.Float() < 0.05f){
			AlarmTrap alarm = new AlarmTrap();
			alarm.pos = mob.pos;
			alarm.activate();
		}
	}
}
