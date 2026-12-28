/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Medic's code that the fork had in the game's own classes, called by one-line //SHD hooks there
 * (Hero, Char, Mob, Regeneration, Hunger, Potion). Each does nothing and draws no random number unless the
 * hero has the matching Medic talent, subclass or buff.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.Pill;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfAcceleration;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfAntibiotics;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfAwakening;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfFlame;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfMindFocus;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfParalysis;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfToxin;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills.PillOfVitamin;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.abilities.AngelWing;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs.Command;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs.FirstAidBuff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs.FirstAidTreatCooldown;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.buffs.PainKiller;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.HashMap;

public class MedicHooks {

	//---------------- Hero ----------------

	//talent breakthrough: with any debuff the hero dodges as if her base evasion counted (1.2/1.5 times) more
	public static float evasion( Hero hero, float evasion, int baseEvasion ){
		if (!hero.hasTalent(Talent.BREAKTHROUGH)) return evasion;
		for (Buff b : hero.buffs()) {
			if (isDebuff(b)) {
				return evasion + baseEvasion * (0.9f + 0.3f*hero.pointsInTalent(Talent.BREAKTHROUGH));
			}
		}
		return evasion;
	}

	//the Therapist gets first aid when she is hit (the fork's Hero.defenseProc)
	public static void firstAid( Hero hero, int damage ){
		if (hero.subClass == HeroSubClass.THERAPIST && hero.buff(FirstAidBuff.FirstAidBuffCooldown.class) == null) {
			Buff.affect(hero, FirstAidBuff.class).set(damage);
		}
	}

	//talent first aid treat (the fork's Talent.onDefenseProc)
	public static void firstAidTreat( Hero hero, int damage ){
		if (hero.hasTalent(Talent.FIRST_AID_TREAT) && hero.buff(FirstAidTreatCooldown.class) == null
				&& damage > (11 - 3*hero.pointsInTalent(Talent.FIRST_AID_TREAT))) {
			heal(hero, 3);
			Buff.affect(hero, FirstAidTreatCooldown.class, FirstAidTreatCooldown.DURATION);
		}
	}

	//resistance to pain also halves damage that does not come from a character
	public static float painKiller( Char ch ){
		return ch.buff(PainKiller.class) != null ? 0.5f : 1f;
	}

	public static float speed( Hero hero ){
		return hero.buff(AngelWing.AngelWingBuff.class) != null ? 3f : 1f;
	}

	//---------------- buffs of the hero ----------------

	//talent strong healpower: natural regeneration x1.1/x1.2
	public static float regenFactor( Char target ){
		if (target instanceof Hero && ((Hero) target).hasTalent(Talent.STRONG_HEALPOWER)) {
			return 1f + 0.1f*((Hero) target).pointsInTalent(Talent.STRONG_HEALPOWER);
		}
		return 1f;
	}

	//talent diet: hunger grows 20%/40% slower
	public static float hungerFactor( Char target ){
		if (target instanceof Hero && ((Hero) target).hasTalent(Talent.DIET)) {
			return 5f / (5f - ((Hero) target).pointsInTalent(Talent.DIET));
		}
		return 1f;
	}

	//---------------- Mob ----------------

	public static void onMobDeath( Mob mob, Object cause ){
		Hero causer = Party.causer(cause);
		Party.forEach(hero -> onMobDeath(hero, mob, cause, causer));
	}

	private static void onMobDeath( Hero hero, Mob mob, Object cause, Hero causer ){
		//any death lets the Therapist use first aid again
		FirstAidBuff.FirstAidBuffCooldown cooldown = hero.buff(FirstAidBuff.FirstAidBuffCooldown.class);
		if (cooldown != null) {
			cooldown.kill();
		}

		if (hero.subClass != HeroSubClass.MEDICALOFFICER) return;

		//a non-ally killed by her, her wands or allies gives her command authority
		if (mob.alignment != Char.Alignment.ALLY && (cause == hero || causer == hero && (cause instanceof Wand || cause instanceof DirectableAlly))) {
			Buff.affect(hero, Command.class).kill();
		}
		//a kill by her air strike or explosive gives authority even past the maximum
		if (cause instanceof Command.CASBomb && causer == hero) {
			Buff.affect(hero, Command.class).kill(true);
		}
	}

	//---------------- Potion ----------------

	//the pill that talent potion recycling makes from each potion
	private static final HashMap<Class<? extends Potion>, Class<? extends Pill>> PILLS = new HashMap<>();
	static {
		PILLS.put(PotionOfInvisibility.class, PillOfInvisibility.class);
		PILLS.put(PotionOfPurity.class,       PillOfAntibiotics.class);
		PILLS.put(PotionOfParalyticGas.class, PillOfParalysis.class);
		PILLS.put(PotionOfMindVision.class,   PillOfMindFocus.class);
		PILLS.put(PotionOfLiquidFlame.class,  PillOfFlame.class);
		PILLS.put(PotionOfFrost.class,        PillOfFrost.class);
		PILLS.put(PotionOfStrength.class,     PillOfAwakening.class);
		PILLS.put(PotionOfToxicGas.class,     PillOfToxin.class);
		PILLS.put(PotionOfExperience.class,   PillOfVitamin.class);
		PILLS.put(PotionOfLevitation.class,   PillOfLevitation.class);
		PILLS.put(PotionOfHealing.class,      PillOfHealing.class);
		PILLS.put(PotionOfHaste.class,        PillOfAcceleration.class);
	}

	public static Class<? extends Pill> pillOf( Potion potion ){
		return PILLS.get(potion.getClass());
	}

	//talent potion recycling: drinking or throwing a regular potion gives 0-1 (+1) or 1-2 (+2) of its pill.
	//Strength potions and alchemy potions give none; neither do potions with no pill.
	public static void recycle( Hero hero, Potion potion ){
		if (hero == null || !hero.hasTalent(Talent.RECYCLING) || potion instanceof PotionOfStrength) return;
		Class<? extends Pill> cls = pillOf(potion);
		if (cls == null) return;
		int amount = Random.IntRange(hero.pointsInTalent(Talent.RECYCLING) - 1, hero.pointsInTalent(Talent.RECYCLING));
		//the fork picked up a stack of 0 pills on a roll of 0
		if (amount <= 0) return;
		Pill pill = Reflection.newInstance(cls);
		if (pill == null) return;
		pill.quantity(amount);
		if (pill.collect()) {
			GLog.i( Messages.get(Hero.class, "you_now_have", pill.name()) );
		} else {
			Dungeon.level.drop( pill, hero.pos ).sprite.drop();
		}
	}

	//---------------- helpers ----------------

	//the fork's Char.heal: restores up to the maximum, with the healing sparkles and number
	public static void heal( Char ch, int amount ){
		amount = Math.min( amount, ch.HT - ch.HP );
		if (amount > 0 && ch.isAlive()) {
			ch.HP += amount;
			if (ch.sprite != null) {
				ch.sprite.emitter().start( Speck.factory( Speck.HEALING ), 0.4f, 1 );
				ch.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.HEALING );
			}
		}
	}

	//the fork's TargetedCell(pos, color): a red target mark that fades
	public static void markCell( Char owner, int cell ){
		if (owner.sprite == null || owner.sprite.parent == null) return;
		TargetedCell tc = new TargetedCell();
		tc.reset( cell, 0 );
		tc.hardlight( 0xFF0000 );
		owner.sprite.parent.add( tc );
	}

	//the fork's Buff.isDebuff
	public static boolean isDebuff( Buff b ){
		return b.type == Buff.buffType.NEGATIVE
				&& !(b instanceof AllyBuff)
				&& !(b instanceof LostInventory);
	}
}
