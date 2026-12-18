/*
 * Shattered Lab, content pack "Re-ARranged: Adventurer".
 * Ported from Re-ARranged Pixel Dungeon by Hoto-Mocha (GPLv3), based on ARranged Pixel Dungeon by the same
 * author; both extend Shattered Pixel Dungeon by Evan Debenham, itself based on Pixel Dungeon by Watabou.
 *
 * The Adventurer's code inside the game's classes (the fork's hunks in KindOfWeapon, Char, Hero, HighGrass,
 * Talent, Potion, Waterskin, Heap, Gold, Plant and Level). Each game file calls one of these methods from a
 * single line marked //SHD. Every method does nothing, and draws no random number, unless the hero is an
 * Adventurer with the talent or subclass in question, so other heroes play exactly as before.
 * The machete hooks are called from the machete of the pack rearranged_extras.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AdrenalineSurge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ToxicImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.abilities.TreasureMap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.engineer.WatchTower;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.adventurer.items.Rope;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Berry;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Fadeleaf;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class AdventurerHooks {

	private static boolean isAdventurer(Char ch){
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.ADVENTURER;
	}

	private static boolean isSub(Char ch, HeroSubClass sub){
		return ch instanceof Hero && ((Hero) ch).subClass == sub;
	}

	//---------------- the Explorer's rope reach (KindOfWeapon.canReach, Char.attack) ----------------

	private static int ropes(Hero hero){
		int n = 0;
		for (Rope r : hero.belongings.getAllItems(Rope.class)) n += r.quantity();
		return n;
	}

	//extra reach of an Explorer's weapon: one tile per vine rope he carries
	public static int ropeReach(Char owner){
		if (!isSub(owner, HeroSubClass.EXPLORER)) return 0;
		return ropes((Hero) owner);
	}

	//an Explorer's melee attack from beyond his weapon's reach uses up a rope per extra tile
	public static void ropeAttack(Char attacker, Char enemy){
		if (enemy == null || !isSub(attacker, HeroSubClass.EXPLORER)) return;
		Hero hero = (Hero) attacker;
		KindOfWeapon wep = hero.belongings.attackingWeapon();
		int ropes = ropes(hero);
		if (ropes <= 0 || !(wep instanceof MeleeWeapon)) return;

		int weaponReach = wep.reachFactor(hero);
		int attackReach = weaponReach + ropes;

		boolean[] passable = BArray.not(Dungeon.level.solid, null);
		for (Char ch : Actor.chars()) {
			if (ch != hero) passable[ch.pos] = false;
		}
		PathFinder.buildDistanceMap(enemy.pos, passable, attackReach);

		if (PathFinder.distance[hero.pos] > weaponReach && PathFinder.distance[hero.pos] != Integer.MAX_VALUE) {
			int ropeUse = PathFinder.distance[hero.pos] - weaponReach;
			if (hero.hasTalent(Talent.DURABLE_ROPE)) {
				ropeUse = (int)(ropeUse*(0.9f-0.1f*hero.pointsInTalent(Talent.DURABLE_ROPE)));
			}
			for (Rope rope : hero.belongings.getAllItems(Rope.class)){
				if (ropeUse <= 0) break;
				int take = Math.min(ropeUse, rope.quantity());
				rope.quantity(rope.quantity() - take);
				ropeUse -= take;
				if (rope.quantity() <= 0) {
					rope.detachAll(hero.belongings.backpack);
				}
			}
			Item.updateQuickslot();
		}
	}

	//---------------- speed (Char.speed, Hero.speed) ----------------

	//sticky ooze: enemies in caustic ooze move slower
	public static float stickyOoze(Char ch){
		Hero hero = Dungeon.hero;
		if (hero == null || ch.alignment == Char.Alignment.ALLY || !hero.hasTalent(Talent.STICKY_OOZE)) return 1f;
		if (ch.buff(Ooze.class) == null) return 1f;
		return 1 - 0.1f*hero.pointsInTalent(Talent.STICKY_OOZE);
	}

	//jungle exploration: faster through grass the hero walks without trampling
	public static float jungleSpeed(Hero hero){
		if (!hero.hasTalent(Talent.JUNGLE_EXPLORE) || Dungeon.level == null) return 1f;
		if (Dungeon.level.map[hero.pos] != Terrain.FURROWED_GRASS) return 1f;
		return (float)Math.pow(1.2f, hero.pointsInTalent(Talent.JUNGLE_EXPLORE));
	}

	//---------------- tall grass (HighGrass.trample) ----------------

	//the Adventurer walks through tall grass without trampling it, as the Huntress does
	public static boolean treadsLightly(Char ch){
		return isAdventurer(ch);
	}

	//bio energy: tall grass the hero walks through charges his artifacts
	public static void bioEnergy(Char ch){
		if (!(ch instanceof Hero) || !((Hero) ch).hasTalent(Talent.BIO_ENERGY)) return;
		Hero hero = (Hero) ch;
		for (Buff b : hero.buffs()){
			if (b instanceof Artifact.ArtifactBuff && !((Artifact.ArtifactBuff) b).isCursed() ) {
				((Artifact.ArtifactBuff) b).charge(hero, 0.2f*hero.pointsInTalent(Talent.BIO_ENERGY));
			}
		}
	}

	//---------------- potions (Potion.drink, Talent.onPotionUsed) ----------------

	//safe potion: drinking an unknown potion, or at +2 a harmful one, gives 3 turns of purification
	public static void beforeDrink(Hero hero, boolean known, boolean mustThrow){
		if (!hero.hasTalent(Talent.SAFE_POTION)) return;
		if (!known) {
			Buff.affect(hero, BlobImmunity.class, 3f);
		}
		if (mustThrow && hero.pointsInTalent(Talent.SAFE_POTION) > 1) {
			Buff.affect(hero, BlobImmunity.class, 3f);
		}
	}

	//pharmaceutics: potions heal the hero
	public static void onPotionUsed(Hero hero, float factor){
		if (hero.hasTalent(Talent.PHARMACEUTICS)) {
			int healing = Math.min(hero.HT - hero.HP, Math.round(factor*(2+3*hero.pointsInTalent(Talent.PHARMACEUTICS))));
			if (healing > 0 && hero.isAlive()) {
				hero.HP += healing;
				hero.sprite.emitter().start( Speck.factory( Speck.HEALING ), 0.4f, 1 );
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healing), FloatingText.HEALING);
			}
		}
	}

	//---------------- herb extraction (Waterskin.execute) ----------------

	private static boolean extracting = false;

	private static int volume(Waterskin skin){
		Bundle b = new Bundle();
		skin.storeInBundle(b);
		return b.getInt("volume");
	}

	//an Adventurer with herb extraction picks a seed before drinking from the waterskin. Returns true when
	//the waterskin must wait for that choice.
	public static boolean herbExtraction(final Waterskin skin, final Hero hero){
		if (extracting || !hero.hasTalent(Talent.HERB_EXTRACTION)) return false;
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get(AdventurerHooks.class, "seed");
			}

			@Override
			public Class<? extends Bag> preferredBag() {
				return VelvetPouch.class;
			}

			@Override
			public boolean itemSelectable(Item item) {
				return item instanceof Plant.Seed;
			}

			@Override
			public void onSelect(Item item) {
				if (!(item instanceof Plant.Seed)) return;
				extract(skin, hero, (Plant.Seed) item);
				extracting = true;
				try {
					skin.execute(hero, "DRINK");
				} finally {
					extracting = false;
				}
			}
		});
		return true;
	}

	//the seed's effect, stronger the more dew is in the waterskin
	public static void extract(Waterskin skin, Hero hero, Plant.Seed seed){
		int volume = volume(skin);
		boolean isMastered = hero.pointsInTalent(Talent.HERB_EXTRACTION) == 2;
		boolean consume = true;
		if (seed instanceof Blindweed.Seed) {
			Buff.affect(hero, Invisibility.class, volume*2);
		} else if (seed instanceof Earthroot.Seed) {
			Buff.affect(hero, Barkskin.class).set(Math.round((hero.lvl*volume)/20f + (Dungeon.depth*volume)/4f), 1);
		} else if (seed instanceof Fadeleaf.Seed) {
			Buff.affect(hero, MindVision.class, volume);
		} else if (seed instanceof Firebloom.Seed) {
			Buff.affect(hero, FireImbue.class).set(volume/4f);
		} else if (seed instanceof Icecap.Seed) {
			Buff.affect(hero, FrostImbue.class, Math.round(volume/2f));
		} else if (seed instanceof Mageroyal.Seed) {
			Buff.affect(hero, BlobImmunity.class, volume*2);
		} else if (seed instanceof Rotberry.Seed) {
			//the rotberry seed is never used up
			Buff.affect(hero, AdrenalineSurge.class).reset(1, (AdrenalineSurge.DURATION/20)*volume);
			consume = false;
		} else if (seed instanceof Sorrowmoss.Seed) {
			Buff.affect(hero, ToxicImbue.class).set(volume/2f);
		} else if (seed instanceof Starflower.Seed) {
			Buff.affect(hero, Bless.class, volume*3);
		} else if (seed instanceof Stormvine.Seed) {
			Buff.affect(hero, Levitation.class, volume*2);
		} else if (seed instanceof Sungrass.Seed) {
			Buff.affect(hero, Healing.class).setHeal((hero.HT/10)*volume, 0, 1);
		} else if (seed instanceof Swiftthistle.Seed) {
			Buff.affect(hero, Haste.class, volume*2);
		} else {
			//a seed the fork doesn't know (another pack's): no effect, and it is kept
			consume = false;
		}
		if (consume && !(isMastered && Random.Int(2) < 1)) {
			seed.detach(hero.belongings.backpack);
		}
	}

	//---------------- fire (Heap.burn) ----------------

	//firewatch +2: scrolls on the floor don't burn
	public static boolean scrollsFireproof(){
		return Dungeon.hero != null && Dungeon.hero.pointsInTalent(Talent.FIREWATCH) >= 2;
	}

	//firewatch: dew on the floor doesn't evaporate
	public static boolean dewFireproof(){
		return Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.FIREWATCH);
	}

	//---------------- gold (Gold.doPickUp) ----------------

	//gold hunter: gold picked up while lucky makes the next attack stronger
	public static void goldPickedUp(Hero hero){
		if (hero.buff(TreasureMap.LuckTracker.class) != null && hero.hasTalent(Talent.GOLD_HUNTER)) {
			Buff.affect(hero, TreasureMap.GoldTracker.class);
		}
	}

	//---------------- plants (Plant.trigger, Plant.desc, Plant.Seed.desc, Level.plant) ----------------

	//the Researcher gets the Warden's extra effects from plants
	public static boolean wardenLike(){
		return Dungeon.hero != null && Dungeon.hero.subClass == HeroSubClass.RESEARCHER;
	}

	//activates a plant someone stepped on: weakening poison on enemies, and a Researcher stepping on it
	//counts as a Warden while it takes effect
	public static void activatePlant(Plant plant, Char ch){
		if (ch instanceof Mob && Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.WEAKENING_POISON)) {
			Buff.affect(ch, Weakness.class, 1f+2*Dungeon.hero.pointsInTalent(Talent.WEAKENING_POISON));
			Buff.affect(ch, Vulnerable.class, 1f+2*Dungeon.hero.pointsInTalent(Talent.WEAKENING_POISON));
		}
		if (isSub(ch, HeroSubClass.RESEARCHER)) {
			Hero hero = (Hero) ch;
			hero.subClass = HeroSubClass.WARDEN;
			try {
				plant.activate(ch);
			} finally {
				hero.subClass = HeroSubClass.RESEARCHER;
			}
		} else {
			plant.activate(ch);
		}
	}

	//rooted: a plant that grows under an enemy roots it
	public static void plantGrown(int pos){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.hasTalent(Talent.ROOT)) return;
		Char enemy = Actor.findChar(pos);
		if (enemy != null && enemy.alignment == Char.Alignment.ENEMY) {
			Buff.affect(enemy, Roots.class, 1+hero.pointsInTalent(Talent.ROOT));
		}
	}

	//---------------- watchtowers (Level.updateFieldOfView) ----------------

	//the hero sees what the Engineer's watchtowers see
	public static void towerVision(Level level, boolean[] heroMindFov){
		for (Mob m : level.mobs){
			if (m instanceof WatchTower){
				if (m.fieldOfView == null || m.fieldOfView.length != level.length()){
					((WatchTower) m).updateFOV();
				}
				BArray.or(heroMindFov, m.fieldOfView, heroMindFov);
			}
		}
	}

	//---------------- the machete (pack rearranged_extras) ----------------

	//long machete: the Adventurer's machete reaches farther
	public static int macheteReach(Char owner){
		if (!isAdventurer(owner)) return 0;
		return ((Hero) owner).pointsInTalent(Talent.LONG_MACHETE);
	}

	private static int slashRopes = 0;

	//an Adventurer's machete cut down the grass on cell: half the time it gives a vine rope, and with
	//berry harvesting it may turn up a berry
	public static void grassCut(Hero hero, int cell){
		if (hero.heroClass != HeroClass.ADVENTURER) return;

		float chance = 0.5f;
		if (hero.hasTalent(Talent.ROPE_COLLECTOR)) {
			chance *= 1+0.2f * hero.pointsInTalent(Talent.ROPE_COLLECTOR);
		}
		if (Random.Float() < chance) {
			slashRopes++;
		}

		//berries try to drop on floors 2/3/4/6/7/8, to a max of 4/6
		if (hero.hasTalent(Talent.HARVEST_BERRY)){
			int berriesAvailable = 2 + 2*hero.pointsInTalent(Talent.HARVEST_BERRY);

			AdventurerTalents.HarvestBerriesDropped dropped = Buff.affect(hero, AdventurerTalents.HarvestBerriesDropped.class);
			berriesAvailable -= dropped.count();

			if (berriesAvailable > 0) {
				int targetFloor = 2 + 2 * hero.pointsInTalent(Talent.HARVEST_BERRY);
				targetFloor -= berriesAvailable;
				targetFloor += (targetFloor >= 5) ? 3 : 2;

				//If we're behind: 1/10, if we're on page: 1/30, if we're ahead: 1/90
				boolean droppingBerry = false;
				if (Dungeon.depth > targetFloor) droppingBerry = Random.Int(10) == 0;
				else if (Dungeon.depth == targetFloor) droppingBerry = Random.Int(30) == 0;
				else if (Dungeon.depth < targetFloor) droppingBerry = Random.Int(90) == 0;

				if (droppingBerry) {
					dropped.countUp(1);
					Dungeon.level.drop(new Berry(), cell).sprite.drop();
				}
			}
		}
	}

	//after a slash: the ropes the cut grass gave go to the backpack
	public static void afterSlash(Hero hero){
		int count = slashRopes;
		slashRopes = 0;
		if (count <= 0) return;
		Rope rope = new Rope(count);
		if (rope.doPickUp( hero )) {
			GLog.i( Messages.get(hero, "you_now_have", rope.name() ));
			hero.spend(-rope.pickupDelay());
		} else {
			Dungeon.level.drop( rope, hero.pos ).sprite.drop();
		}
	}
}
