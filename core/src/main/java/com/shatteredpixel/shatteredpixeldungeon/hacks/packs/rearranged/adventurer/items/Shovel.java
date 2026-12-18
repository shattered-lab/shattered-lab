/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * Adventurer's shovel: the Adventurer's starting weapon (tier 1). DIG turns the grass around the hero into
 * bare floor, with a 10% chance per tile to turn up a seed. The Researcher's talents let it leave tall
 * grass behind (rapid growth) and dig up water as well (water absorption).
 * Duelist ability (new, the fork had none): heavy blow, as the cudgel's.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.AdventurerSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Shovel extends MeleeWeapon {

	public static final String AC_DIG = "DIG";

	{
		defaultAction = AC_DIG;

		image = AdventurerSheet.SHOVEL;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 1;

		unique = true;
		bones = false;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_DIG);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_DIG)) {
			curUser = hero;
			dig(hero.pos);
		}
	}

	@Override
	public int max(int lvl) {
		return  5*(tier+1) +
				lvl*(tier+1);
	}

	//digs up the grass (and with water absorption the water) on the 3x3 tiles around pos
	public void dig(int pos) {
		Hero hero = curUser;
		ArrayList<Integer> tiles = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS9) {
			int tile = pos + i;
			if (Dungeon.level.map[tile] == Terrain.GRASS
					|| (Dungeon.level.map[tile] == Terrain.WATER && hero.hasTalent(Talent.WATER_ABSORB))) {
				tiles.add(tile);
			}
		}

		if (tiles.isEmpty()) {
			GLog.w(Messages.get(Shovel.class, "no_grass"));
			return;
		}

		for (int tile : tiles) {
			if (Dungeon.level.map[tile] == Terrain.GRASS) {
				if (hero.hasTalent(Talent.RAPID_GROWTH) && Random.Float() < 0.2f*hero.pointsInTalent(Talent.RAPID_GROWTH)) {
					Level.set(tile, Terrain.FURROWED_GRASS);
				} else {
					Level.set(tile, Terrain.EMPTY);
				}
				GameScene.updateMap(tile);
				CellEmitter.get(tile).burst( LeafParticle.LEVEL_SPECIFIC, 4 );
				if (Random.Float() < 0.1f) {
					Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.SEED), pos).sprite.drop(tile);
				}
			} else if (Dungeon.level.map[tile] == Terrain.WATER) {
				Level.set(tile, Terrain.EMPTY);
				GameScene.updateMap( tile );
				CellEmitter.get( tile ).burst( Speck.factory( Speck.STEAM ), 10 );
				if (Random.Float() < 0.05f*hero.pointsInTalent(Talent.WATER_ABSORB)) {
					Dungeon.level.drop(new Dewdrop(), tile).sprite.drop(tile);
				}
			}
		}

		hero.spend(Actor.TICK);
		hero.busy();
		Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 2, 1.1f);
		hero.sprite.operate(hero.pos);
	}

	//---------------- the Duelist's heavy blow ----------------

	protected int abilityBoost(int lvl){
		return 3 + Math.round(1.5f*lvl);
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(MeleeWeapon.class, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		Mace.heavyBlowAbility(hero, target, 1, augment.damageFactor(abilityBoost(buffedLvl())), this);
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = abilityBoost(levelKnown ? buffedLvl() : 0);
		if (levelKnown){
			return Messages.get(Shovel.class, "ability_desc", augment.damageFactor(min()+dmgBoost), augment.damageFactor(max()+dmgBoost));
		} else {
			return Messages.get(Shovel.class, "typical_ability_desc", min(0)+dmgBoost, max(0)+dmgBoost);
		}
	}

	@Override
	public String upgradeAbilityStat(int level){
		int dmgBoost = abilityBoost(level);
		return augment.damageFactor(min(level)+dmgBoost) + "-" + augment.damageFactor(max(level)+dmgBoost);
	}
}
