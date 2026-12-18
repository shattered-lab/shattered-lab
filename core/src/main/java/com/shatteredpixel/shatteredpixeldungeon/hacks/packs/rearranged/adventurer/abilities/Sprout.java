/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Armor ability: the Adventurer scatters grass seeds around him. Each open floor tile within 4 tiles has a
 * 20% chance to grow tall grass (talents: more tiles, a higher chance, now and then a random plant).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.abilities;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerClass;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class Sprout extends ArmorAbility {

	{
		baseChargeUse = 35f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {
		//a full circle around the hero, aimed at a neighbouring tile so the cone has a direction
		Ballistica aim;
		if (hero.pos % Dungeon.level.width() > 10){
			aim = new Ballistica(hero.pos, hero.pos - 1, Ballistica.WONT_STOP);
		} else {
			aim = new Ballistica(hero.pos, hero.pos + 1, Ballistica.WONT_STOP);
		}

		int aoeSize = 4 + hero.pointsInTalent(Talent.FOREST);
		int projectileProps = Ballistica.STOP_SOLID | Ballistica.STOP_TARGET;
		ConeAOE aoe = new ConeAOE(aim, aoeSize, 360, projectileProps);

		final float effectMulti = 0.1f*hero.pointsInTalent(Talent.JUNGLE);
		for (int cell : aoe.cells) {
			int t = Dungeon.level.map[cell];
			if (Random.Float() < 0.2f+effectMulti) {
				if ((t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMBERS
						|| t == Terrain.GRASS || t == Terrain.FURROWED_GRASS)
						&& Dungeon.level.plants.get(cell) == null) {
					if (hero.hasTalent(Talent.REGROWTH) && Random.Int(20) < hero.pointsInTalent(Talent.REGROWTH)) {
						Dungeon.level.plant((Plant.Seed) Generator.randomUsingDefaults(Generator.Category.SEED), cell);
						CellEmitter.get( cell ).burst( LeafParticle.LEVEL_SPECIFIC, 8 );
					} else {
						Level.set(cell, Terrain.HIGH_GRASS);
						CellEmitter.get( cell ).burst( LeafParticle.LEVEL_SPECIFIC, 4 );
					}
					GameScene.updateMap(cell);
				}
			}
		}
		Dungeon.observe();

		hero.spendAndNext(Actor.TICK);
		hero.sprite.operate( hero.pos );
		Invisibility.dispel();
		hero.busy();

		armor.charge -= chargeUse(hero);
		armor.updateQuickslot();
		Sample.INSTANCE.play( Assets.Sounds.TRAMPLE );
	}

	@Override
	public int icon() {
		return AdventurerClass.ICONS + AdventurerSheet.ICON_SPROUT;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.JUNGLE, Talent.FOREST, Talent.REGROWTH, Talent.HEROIC_ENERGY};
	}
}
