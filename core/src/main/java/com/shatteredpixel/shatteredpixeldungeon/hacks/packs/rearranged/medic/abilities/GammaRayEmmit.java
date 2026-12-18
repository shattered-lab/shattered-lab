/*
 * Shattered Lab, content pack "Re-ARranged: Medic".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability gamma ray emission: turns an enemy into a random monster of one of the dungeon's regions.
 * Labs enemies are available while the Labs pack is enabled.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.abilities;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.labs.*;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Acidic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bandit;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CausticSlime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM201;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Senior;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.SpectralNecromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.medic.MedicSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class GammaRayEmmit extends ArmorAbility {

	{
		baseChargeUse = 50f;
	}

	//the monsters of each region, as the fork lists them
	@SuppressWarnings("unchecked")
	public static final Class<? extends Mob>[][] TIERS = new Class[][]{
			{Rat.class, Albino.class, Snake.class, Gnoll.class, Swarm.class, Crab.class, Slime.class, CausticSlime.class},
			{Skeleton.class, Thief.class, Bandit.class, DM100.class, Guard.class, Necromancer.class, SpectralNecromancer.class},
			{Bat.class, Brute.class, Shaman.RedShaman.class, Shaman.BlueShaman.class, Shaman.PurpleShaman.class,
					Spinner.class, DM200.class, DM201.class},
			{Elemental.FireElemental.class, Elemental.FrostElemental.class, Elemental.ShockElemental.class,
					Elemental.ChaosElemental.class, Warlock.class, Ghoul.class, Monk.class, Senior.class, Golem.class},
			{Succubus.class, Eye.class, Scorpio.class, Acidic.class},
			{Soldier.class, SWAT.class, Researcher.class, Medic.class, Suppression.class, Tank.class}
	};

	//Remaining rolls go to the Labs, or the Halls when the pack is off.
	private static final int[][] CHANCES = {
			{ 2,  5, 10, 20, 50},
			{ 5, 11, 20, 35, 60},
			{ 8, 17, 30, 50, 70},
			{11, 23, 40, 65, 80},
			{14, 29, 50, 80, 90}
	};

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	//the region (0-5) a roll of 0-99 gives
	public static int tier( int bias, int roll ) {
		int[] bounds = CHANCES[Math.max(0, Math.min(bias, CHANCES.length - 1))];
		for (int i = 0; i < bounds.length; i++) {
			if (roll < bounds[i]) return i;
		}
		return Packs.enabled(Packs.byId("rearranged_labs")) ? 5 : 4;
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {

		if (target == null){
			return;
		}

		Char ch = Actor.findChar(target);

		if (ch == null) {
			GLog.w(Messages.get(this, "no_target"));
			return;
		} else if (ch == hero){
			GLog.w(Messages.get(this, "self_target"));
			return;
		} else if (ch.alignment != Char.Alignment.ENEMY || !(ch instanceof Mob)){
			GLog.w(Messages.get(this, "cant_transform"));
			return;
		} else if (Char.hasProp(ch, Char.Property.MINIBOSS) || Char.hasProp(ch, Char.Property.BOSS)){
			GLog.w(Messages.get(this, "too_strong"));
			return;
		} else {
			int enemyproc = Random.Int(100);
			Mob enemy = Reflection.newInstance(Random.element(TIERS[tier(hero.pointsInTalent(Talent.TRANSMOG_BIAS), enemyproc)]));
			if (hero.hasTalent(Talent.SHEEP_TRANSMOG)) {
				if (Random.Int(100) < hero.pointsInTalent(Talent.SHEEP_TRANSMOG)) {
					enemy = new Sheep();
				}
			}
			enemy.pos = ch.pos;

			Actor.remove( ch );
			ch.sprite.killAndErase();
			Dungeon.level.mobs.remove(ch);

			GameScene.add(enemy);

			TargetHealthIndicator.instance.target(null);
			CellEmitter.get(enemy.pos).burst(Speck.factory(Speck.WOOL), 4);
			Sample.INSTANCE.play(Assets.Sounds.PUFF);

			Dungeon.level.occupyCell(enemy);
			if (hero.hasTalent(Talent.IMPRINTING_EFFECT)) {
				if (Random.Int(10) < hero.pointsInTalent(Talent.IMPRINTING_EFFECT) && !(enemy instanceof Sheep)) {
					AllyBuff.affectAndLoot(enemy, hero, ScrollOfSirensSong.Enthralled.class);
				}
			}
		}

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public int icon() {
		return MedicClass.ICONS + MedicSheet.ICON_GAMMA_EMIT;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.TRANSMOG_BIAS, Talent.IMPRINTING_EFFECT, Talent.SHEEP_TRANSMOG, Talent.HEROIC_ENERGY};
	}
}
