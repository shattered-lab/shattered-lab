/*
 * Shattered Lab, content pack "Antiworld: Mirror".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * Mirror: the rules shared by the floors of the Mirror (the fork's MirrorRules, the static parts of its
 * MirrorLevel and the helpers of its DifficultyAPI it uses, in their normal mode): the look, the music, the
 * room and monster counts, the extra loot and how You changes form.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mirror;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public final class Mirror {

	private Mirror(){}

	public static final int COLOR1 = 0x586d86, COLOR2 = 0x9bb9c7;

	public static final String ENV_DIR = "environment/packs/antiworld_mirror/";
	public static final String TILES = ENV_DIR + "tiles_mirror.png";
	public static final String WATER = ENV_DIR + "water_mirror.png";

	public static final String MUSIC_DIR = "music/packs/antiworld_mirror/";
	public static final String MUSIC_ROOM = MUSIC_DIR + "apd_mirror_room.ogg";
	public static final String MUSIC_YOU_1 = MUSIC_DIR + "apd_you_phase1.ogg";
	public static final String MUSIC_YOU_2 = MUSIC_DIR + "apd_you_phase2.ogg";

	public static void playMusic( String track ){
		Music.INSTANCE.play( track, true );
	}

	// ===== the floors =====

	//rooms of floors 21 to 24: the entrance, the exit, 18 standard rooms (every fourth a chasm bridge),
	//9 to 18 special rooms and 5 to 12 secret rooms
	public static final int STANDARD_ROOMS = 18;
	public static final int SPECIAL_MIN = 9, SPECIAL_MAX = 18;
	public static final int SECRET_MIN = 5, SECRET_MAX = 12;
	//floor 25: the entrance, You's room and 24 empty rooms
	public static final int BOSS_FLOOR_ROOMS = 24;
	public static final int ARENA_MIN = 13, ARENA_MAX = 15;

	//the fork gives up on a floor plan after this many tries of the builder and starts over with new rooms
	public static final int BUILD_ATTEMPTS = 80;

	//monsters start this far or further from the stairs up
	public static final int SPAWN_DISTANCE = 8;

	//monsters at once: 30, 32, 34 and 36 on floors 21 to 24
	public static int mobLimit( int depth ){
		return 28 + (depth - MirrorBranch.FIRST + 1) * 2;
	}

	//they come back twice as fast, and at least every 12 turns
	public static float respawnCooldown( float base ){
		return Math.min( 12f, base * .5f );
	}

	// ===== the extra loot =====

	//15 to 30 extra items per floor; one standard room in 8 is a rich room with 4 to 9 more
	public static final int EXTRA_MIN = 15, EXTRA_MAX = 30;
	public static final int RICH_ROOM_CHANCE = 8, RICH_ROOM_MIN = 4, RICH_ROOM_MAX = 9;

	//shares of an extra item, in percent: upgrade scroll, strength potion, trinket, artifact; the rest any item
	public static final int UPGRADE = 6, STRENGTH = 6, TRINKET = 6, ARTIFACT = 6;

	public static Item loot(){
		int roll = Random.Int( 100 );
		Item item;
		if (roll < UPGRADE) item = new ScrollOfUpgrade();
		else if (roll < UPGRADE + STRENGTH) item = new PotionOfStrength();
		else if (roll < UPGRADE + STRENGTH + TRINKET) item = Generator.random( Generator.Category.TRINKET );
		else if (roll < UPGRADE + STRENGTH + TRINKET + ARTIFACT) item = artifact();
		else item = Generator.random();
		//an item the hero's class can't use (the tainted warrior's) is rolled again, up to 8 times, then gold
		for (int i = 0; i < 8 && PackClasses.itemBlocked( item ); i++) item = Generator.random();
		return PackClasses.itemBlocked( item ) ? Generator.random( Generator.Category.GOLD ) : item;
	}

	//an artifact of the run's deck, or once the deck is empty any artifact by the game's weights
	public static Item artifact(){
		Item item = Generator.randomArtifact();
		if (item != null) return item;
		Generator.Category cat = Generator.Category.ARTIFACT;
		int i = Random.chances( cat.defaultProbs );
		if (i < 0) return Generator.randomUsingDefaults( Generator.Category.RING );
		return ((Item) Reflection.newInstance( cat.classes[i] )).random();
	}

	// ===== You =====

	public static final int FORMS = 6, FORM_TURNS = 4;

	//the next form after `current`; a draw of 0 to 4 gives each of the five other forms once
	public static int nextForm( int current, int draw ){
		if (current < 0 || current >= FORMS || draw < 0 || draw >= FORMS - 1) throw new IllegalArgumentException();
		return (current + 1 + draw) % FORMS;
	}

	// ===== the fork's DifficultyAPI helpers =====

	//free cells within `radius` of `center`, shuffled: no wall, chasm, trap, creature or stairs
	public static ArrayList<Integer> freeCells( int center, int radius ){
		ArrayList<Integer> cells = new ArrayList<>();
		Level l = Dungeon.level;
		for (int p = 0; p < l.length(); p++){
			if (l.insideMap( p ) && l.passable[p] && !l.pit[p] && !l.solid[p] && l.traps.get( p ) == null
					&& Actor.findChar( p ) == null && l.getTransition( p ) == null && l.distance( center, p ) <= radius){
				cells.add( p );
			}
		}
		Random.shuffle( cells );
		return cells;
	}

	//a monster that joins the fight at once
	public static void spawn( Mob m, int cell ){
		m.pos = cell;
		m.state = m.HUNTING;
		GameScene.add( m );
		Dungeon.level.occupyCell( m );
	}
}
