/*
 * Shattered Lab, content pack "Re-ARranged: firearms".
 * The Gunner's talents and subclasses where they act on guns, from Re-ARranged Pixel Dungeon by Hoto-Mocha
 * (GPLv3): the fork had them in Gun, Gun.Bullet, MissileWeapon.throwPos, BulletBelt and the Outlaw's case
 * of Hero.attackProc. The gun pack was ported without them; the pack rearranged_gunner needs them back, and
 * Gun calls these hooks at the fork's places.
 *
 * Every hook first checks the hero's talents, subclass, class or a buff only the Gunner gets, and draws no
 * random number otherwise: for every other hero, and with the gunner pack off, guns work as before.
 *
 * Changes from the fork:
 * - a reload with too few bullets does nothing (the fork ran its reload effects first, so an empty reload
 *   gave the "safer reload" shield and the elemental bullet roll for free, as often as it was tapped);
 * - "ranged sniping" multiplies the damage once (the fork applied its multiplier twice, up to x6.25
 *   instead of the +150% its text gives);
 * - a step loads a round with "rolling" and "quick reload" for one bullet from the pack (the fork's global
 *   bullet counter is a stack of BulletItem here);
 * - an invisible Specialist's shot is silent, as the fork's text says: the fork checked after the hit, when
 *   the shot had already dispelled his invisibility, and its exact-class lookup missed his cloak; the shot
 *   now remembers whether he was unseen when he fired.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.guns;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.ElectroBullet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.FireBullet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.FrostBullet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.GunnerClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.InfiniteBullet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.RouletteOfDeath;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.gunner.abilities.Riot;
import com.watabou.utils.Random;

public class GunTalents {

	private static Hero hero(Char c){
		return c instanceof Hero ? (Hero) c : null;
	}

	//---------------- the gun ----------------

	//Gun.onReload, before the magazine changes: the elemental bullets of the last magazine are gone,
	//"safer reload" shields, "elemental bullets" may load new ones into an empty magazine
	public static void onReload(Gun gun){
		Hero hero = Dungeon.hero();
		if (hero == null) return;
		Buff.detach(hero, FrostBullet.class);
		Buff.detach(hero, FireBullet.class);
		Buff.detach(hero, ElectroBullet.class);

		if (hero.hasTalent(Talent.SAFE_RELOAD)){
			Buff.affect(hero, Barrier.class).setShield(1 + 2 * hero.pointsInTalent(Talent.SAFE_RELOAD));
		}

		if (hero.hasTalent(Talent.ELEMENTAL_BULLET) && gun.round() == 0){
			int point = hero.pointsInTalent(Talent.ELEMENTAL_BULLET);
			switch (Random.Int(6)){
				case 0:
					if (point >= 1) Buff.affect(hero, FrostBullet.class, FrostBullet.DURATION);
					break;
				case 1:
					if (point >= 2) Buff.affect(hero, FireBullet.class, FireBullet.DURATION);
					break;
				case 2:
					if (point >= 3) Buff.affect(hero, ElectroBullet.class, ElectroBullet.DURATION);
					break;
				default:
					break;
			}
		}
	}

	//"larger magazine": more rounds in every gun
	public static int maxRoundBonus(Gun gun){
		Hero hero = Party.holder(gun);
		return hero == null ? 0 : hero.pointsInTalent(Talent.LARGER_MAGAZINE);
	}

	//"fast reload", and the Gunner's own turn less
	public static float reloadTime(Char user, float time){
		if (user != null && Party.isHero(user)){
			Hero hero = (Hero) user;
			time -= hero.pointsInTalent(Talent.FAST_RELOAD);
			if (hero.heroClass == HeroClass.GUNNER){
				time -= 1;
			}
		}
		return time;
	}

	//"close combat": the gun hits harder as a club
	public static int meleeMaxBonus(Gun gun){
		Hero hero = Party.holder(gun);
		return hero != null && hero.hasTalent(Talent.CLOSE_COMBAT) ? 2 * hero.pointsInTalent(Talent.CLOSE_COMBAT) : 0;
	}

	//a bullet belt opened by the Gunner holds up to 20 more bullets
	public static int beltBonus(Hero hero){
		return hero != null && hero.heroClass == HeroClass.GUNNER ? Random.IntRange(0, 20) : 0;
	}

	//---------------- the shot ----------------

	//Bullet.proc after the bullet modifications: elemental bullets, "ranged sniping"
	public static int bulletProc(Char attacker, Char defender, int damage){
		Hero hero = hero(attacker);
		if (hero == null) return damage;

		FrostBullet frost = hero.buff(FrostBullet.class);
		if (frost != null) frost.proc(defender);
		FireBullet fire = hero.buff(FireBullet.class);
		if (fire != null) fire.proc(defender);
		ElectroBullet electro = hero.buff(ElectroBullet.class);
		if (electro != null) electro.proc(defender);

		int sniping = hero.pointsInTalent(Talent.RANGED_SNIPING);
		if (sniping > 0){
			int distance = Dungeon.level.distance(attacker.pos, defender.pos) - 1; //0 when adjacent
			float multiplier = Math.min(2.5f, (float) Math.pow(1 + 0.025f * sniping, distance));
			damage = Math.round(damage * multiplier);
		}
		return damage;
	}

	//Bullet.proc after the spread: "concentrated shot" may extend the riot
	public static void bulletHit(Char attacker){
		Hero hero = hero(attacker);
		if (hero == null) return;
		Riot.RiotTracker riot = hero.buff(Riot.RiotTracker.class);
		if (riot != null && hero.hasTalent(Talent.SHOT_CONCENTRATION)){
			riot.extend(hero);
		}
	}

	private static boolean strong(Char enemy){
		return Char.hasProp(enemy, Char.Property.BOSS) || Char.hasProp(enemy, Char.Property.MINIBOSS);
	}

	//the Outlaw's bullets, after all other effects of the hit (the fork's case OUTLAW in Hero.attackProc):
	//headshot, honorable shot, and the roulette of death
	public static int outlaw(Char attacker, Char enemy, int damage){
		Hero hero = hero(attacker);
		if (hero == null || hero.subClass != HeroSubClass.OUTLAW) return damage;

		if (hero.hasTalent(Talent.HEADSHOT) && Random.Float() < 0.01f * hero.pointsInTalent(Talent.HEADSHOT)){
			if (!strong(enemy) && enemy.alignment == Char.Alignment.ENEMY){
				damage = enemy.HP;
			} else {
				damage = (int) (damage * 1.2f);
			}
			if (enemy.sprite != null) enemy.sprite.emitter().burst(ShadowParticle.UP, 5);
		}

		GunnerClass.HonorableShotTracker honor = hero.buff(GunnerClass.HonorableShotTracker.class);
		if (honor != null && (enemy.HP / (float) enemy.HT) <= 0.4f * hero.pointsInTalent(Talent.HONORABLE_SHOT) / 3f){
			if (!strong(enemy)){
				damage = enemy.HP;
			} else {
				damage = (int) (damage * 1.2f);
			}
			if (enemy.sprite != null) enemy.sprite.emitter().burst(ShadowParticle.UP, 5);
			honor.detach();
		}

		RouletteOfDeath roulette = hero.buff(RouletteOfDeath.class);
		if (roulette == null || !roulette.timeToDeath()){
			Buff.affect(hero, RouletteOfDeath.class).hit();
		} else {
			if (!strong(enemy)){
				damage = enemy.HP;
				if (hero.belongings.weapon instanceof Gun){
					((Gun) hero.belongings.weapon).quickReload();
				}
				if (hero.hasTalent(Talent.BULLET_TIME)){
					for (Char ch : Actor.chars()){
						if (Dungeon.level.heroFOV[ch.pos] && ch != hero && ch.alignment == Char.Alignment.ENEMY){
							Buff.affect(ch, Slow.class, 4 * hero.pointsInTalent(Talent.BULLET_TIME));
						}
					}
				}
			} else {
				damage = (int) (damage * 1.2f);
			}
			if (enemy.sprite != null) enemy.sprite.emitter().burst(ShadowParticle.UP, 5);
			roulette.detach();
		}
		return damage;
	}

	//"riot": shots take half the time
	public static float bulletDelay(Char user, float delay){
		if (user != null && user.buff(Riot.RiotTracker.class) != null){
			delay *= 0.5f;
		}
		return delay;
	}

	//the Gunslinger's shot right after a step takes no time
	public static boolean freeShot(Char user){
		Hero hero = hero(user);
		return hero != null && hero.subClass == HeroSubClass.GUNSLINGER && GunnerClass.justMoved(hero);
	}

	//"inevitable death": a full roulette makes the next shots more accurate
	public static float bulletAccuracy(Char owner, float acc){
		Hero hero = hero(owner);
		if (hero != null && hero.hasTalent(Talent.INEVITABLE_DEATH)){
			RouletteOfDeath roulette = hero.buff(RouletteOfDeath.class);
			if (roulette != null && roulette.timeToDeath()){
				acc *= 1 + hero.pointsInTalent(Talent.INEVITABLE_DEATH);
			}
		}
		return acc;
	}

	//"street battle": a shot at a free cell this close goes through walls
	public static boolean throughWalls(Hero user, int dst){
		int points = user == null ? 0 : user.pointsInTalent(Talent.STREET_BATTLE);
		return points > 0
				&& (Dungeon.level.passable[dst] || Dungeon.level.avoid[dst])
				&& Dungeon.level.distance(user.pos, dst) <= 1 + points;
	}

	//Bullet.onShoot, before the round is spent: "rolling" starts
	public static void beforeRound(Hero user){
		if (user != null && user.hasTalent(Talent.ROLLING)){
			Buff.prolong(user, GunnerClass.RollingTracker.class, user.pointsInTalent(Talent.ROLLING));
		}
	}

	//false if the shot spends no round: infinite bullets, or "round preserve" during a riot
	public static boolean usesRound(Hero user){
		if (user == null) return true;
		if (user.buff(InfiniteBullet.class) != null) return false;
		if (user.buff(Riot.RiotTracker.class) != null
				&& Random.Float() < 0.1f * user.pointsInTalent(Talent.ROUND_PRESERVE)) return false;
		return true;
	}

	//after the round is spent: "improvisation" shields when the magazine runs dry
	public static void afterRound(Hero user, Gun gun){
		if (user != null && gun.round() == 0 && user.hasTalent(Talent.IMPROVISATION)){
			Buff.affect(user, Barrier.class).setShield(8 * user.pointsInTalent(Talent.IMPROVISATION));
		}
	}

	//true if the shot makes no noise: "stealth master", or an invisible Specialist. The fork asked for the
	//Invisibility buff by its exact class, which missed his own cloak; any invisibility counts here
	public static boolean silent(Hero user){
		if (user == null) return false;
		return user.subClass == HeroSubClass.SPECIALIST && user.invisible > 0
				|| user.hasTalent(Talent.STEALTH_MASTER);
	}
}
