// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's buff interfaces (tcpd/actors/buffs/Interfaces.kt): the hub (TooCruel) asks the buffs of a char for
// them where the fork's hooks in Char, Hero and Dungeon did. Only the interfaces that have buffs are here; later
// parts of the port add theirs.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

public final class TcBuffs {

	private TcBuffs(){}

	//the damage the char takes is multiplied (Char.damage)
	public interface DamageAmplification {
		float damageMultiplier(Object source);
	}

	//the damage of the char's attacks (Char.attack): multiplied, then a flat bonus added
	public interface AttackAmplification {
		default float attackMultiplier(){
			return 1f;
		}

		default float flatAttackBonusPostMult(){
			return 0f;
		}
	}

	//the experience the hero earns is multiplied (Hero.earnExp)
	public interface XpMultiplier {
		float xpMultiplier(Class<?> source);
	}

	//a boss died (GameScene.bossSlain)
	public interface OnBossSlain {
		void onBossSlain();
	}

	//the hero arrived on a level (Dungeon.switchLevel)
	public interface SwitchLevel {
		void onSwitchLevel();
	}

	//the char's speed is multiplied (Char.speed)
	public interface Timescale {
		float speedFactor();
	}

	//the char can't be hurt by this effect (Char.isInvulnerable)
	public interface Invulnerability {
		boolean isInvulnerable(Class<?> effect);
	}

	//the char's defense roll is multiplied (Char.hit)
	public interface DefSkillChange {
		float defRollMultiplier(Char attacker);
	}

	//the char's damage reduction roll (Char.drRoll): a flat bonus, and a multiplier of the whole roll
	public interface DrRoll {
		int drRollBonus();

		default float verySketchyDrMultBonus(){
			return 1f;
		}
	}

	//the char died (Char.die)
	public interface OnDeathEffect {
		void onDeathProc();
	}

	//the char took damage (Char.damage, once HP is lowered)
	public interface OnDamageTaken {
		void onDamageTaken(int damage, Object src);
	}

	//the char resists an effect (Char.resist): the damage of that effect is multiplied
	public interface Resistance {
		float resist(Class<?> effect);
	}

	//the char hit an enemy (Char.attackProc), after the game's own procs
	public interface AttackProc {
		void attackProc(Char enemy, int damage);
	}

	//the char was hit (Char.defenseProc), after the game's own procs
	public interface DefenseProc {
		void defenseProc(Char enemy, int damage);
	}

	//a buff that a holder passes on to what comes out of it when it dies (Holder Mimics: size, Extermination's mark)
	public interface PersistHeapNesting {
		void applyNestingEffect(Char target);
	}
}
