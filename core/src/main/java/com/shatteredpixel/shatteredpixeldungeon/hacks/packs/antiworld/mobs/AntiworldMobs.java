/*
 * Shattered Lab, content pack "Antiworld: monsters".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * AntiworldMobs: the fork's monsters that are not tied to one of its regions: the "hard" bestiary
 * (HardMobs, HardBestiary) and the prison reward monsters (PrisonRewardMobs, PrisonRewards), plus the
 * destroyer piranha.
 *
 * In the fork each monster a floor spawns may be replaced, per monster: in the prison by a sleeping guard
 * (12%) or a chain of gnoll convicts (12%), in the caves by a piper (3.5%) or a trumpeter (12%), in the
 * city by a bearded elder (3.5%) or a flaming assassin (12%), in the halls by an ordinary demon (12%);
 * before that roll the reward monsters take their place: a happy clown (3.5% in the prison), a steel eagle
 * (10% in the caves), a crab gnoll (15% of gnolls) and a zombie (every ghoul). Here that is a rare variant
 * (a Spawn with a parent) of each regular monster of the region, with the same chance per place. The
 * jack-in-the-box, which the fork lets out of 20% of the chests opened in the halls, is a plain spawn of
 * the halls.
 * The rest is placed when a floor is generated (afterGeneration, a //SHD hook in Level.create): a
 * convict chain gets its two other members, each locked special room of the sewers has a 30% chance of a
 * nightmare ant, and 5% of the piranhas become destroyers.
 * Not here: the snail (neutral; it comes with the Settling Tanks), the eternal sleeper (immortal), the
 * mad copy and the regional monsters of the fork's region variants.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PhantomPiranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.Packs;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.PackMobs;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class AntiworldMobs extends ContentPack {

	public static final String ID = "antiworld_mobs";

	//HardBestiaryRules: the chances per monster
	public static final float COMMON = .12f, RARE = .035f, ANT = .30f;
	//PrisonRewards and Piranha.random
	public static final float CLOWN = .035f, EAGLE = .10f, CRAB = .15f, ZOMBIE = 1f, DESTROYER = .05f;

	//the regular monsters of each region's spawn rotations (rotations, their rare additions, shaman and
	//elemental kinds), as the parents the fork's per-monster replacements stand in for. Ghouls are left
	//out: in the fork every ghoul becomes a zombie.
	@SuppressWarnings("unchecked")
	static final Class<? extends Mob>[] PRISON = new Class[]{ Skeleton.class, Thief.class, Swarm.class, DM100.class,
			Guard.class, Necromancer.class, Bat.class };
	@SuppressWarnings("unchecked")
	static final Class<? extends Mob>[] CAVES = new Class[]{ Bat.class, Brute.class, Shaman.RedShaman.class,
			Shaman.BlueShaman.class, Shaman.PurpleShaman.class, Spinner.class, DM200.class };
	@SuppressWarnings("unchecked")
	static final Class<? extends Mob>[] CITY = new Class[]{ Elemental.FireElemental.class,
			Elemental.FrostElemental.class, Elemental.ShockElemental.class, Elemental.ChaosElemental.class,
			Warlock.class, Monk.class, Golem.class, Succubus.class };
	@SuppressWarnings("unchecked")
	static final Class<? extends Mob>[] HALLS = new Class[]{ Succubus.class, Eye.class, Scorpio.class };

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new Image( AntiMobSprites.DIR + "hard_gnoll_convict.png", 0, 0, 16, 16 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		return new ArrayList<>();
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( NightmareAnt.class );
		out.add( CrabGnoll.class );
		out.add( GnollConvict.class );
		out.add( SleepingGuard.class );
		out.add( HappyClown.class );
		out.add( Trumpeter.class );
		out.add( Piper.class );
		out.add( SteelEagle.class );
		out.add( FlamingAssassin.class );
		out.add( BeardedElder.class );
		out.add( PrisonZombie.class );
		out.add( HostileHand.class );
		out.add( OrdinaryDemon.class );
		out.add( JackInTheBox.class );
		out.add( Destroyer.class );
		return out;
	}

	//The fork rolls each monster once: the reward monsters first, then the rare one, then the common one
	//on what is left (roll < rare: rare, roll < rare + common: common). The variants below roll one after
	//the other on the places still held by the parent, so the later ones get their chance divided by what
	//the earlier ones left.
	@Override
	public ArrayList<Spawn> spawns(){
		ArrayList<Spawn> out = new ArrayList<>();
		//sewers: the crab gnoll in place of a gnoll
		out.add( new Spawn( CrabGnoll.class, Gnoll.class, 2, 4, CRAB ) );
		//prison: the clown, then the sleeping guard (rolled as the rare one, with the common chance) and the convicts
		variants( out, HappyClown.class, PRISON, 6, 9, CLOWN );
		variants( out, SleepingGuard.class, PRISON, 6, 9, COMMON );
		variants( out, GnollConvict.class, PRISON, 6, 9, COMMON / (1 - COMMON) );
		//caves: the eagle, then the piper and the trumpeter
		variants( out, SteelEagle.class, CAVES, 11, 14, EAGLE );
		variants( out, Piper.class, CAVES, 11, 14, RARE );
		variants( out, Trumpeter.class, CAVES, 11, 14, COMMON / (1 - RARE) );
		//city: the elder and the assassin; then every ghoul (also the caves' rare one) is a zombie, as far
		//as the cap allows (last, so the zombies do not take the places of the others)
		variants( out, BeardedElder.class, CITY, 16, 19, RARE );
		variants( out, FlamingAssassin.class, CITY, 16, 19, COMMON / (1 - RARE) );
		out.add( new Spawn( PrisonZombie.class, Ghoul.class, 14, 19, ZOMBIE ) );
		//halls
		variants( out, OrdinaryDemon.class, HALLS, 21, 24, COMMON );
		out.add( new Spawn( JackInTheBox.class, 21, 24, COMMON ) );
		return out;
	}

	private static void variants( ArrayList<Spawn> out, Class<? extends Mob> mob, Class<? extends Mob>[] parents,
	                              int min, int max, float chance ){
		for (Class<? extends Mob> p : parents) out.add( new Spawn( mob, p, min, max, chance ) );
	}

	//------------------------------------------------------------ placed with the floor

	public static boolean active(){
		ContentPack p = Packs.byId( ID );
		return p != null && Packs.enabled( p ) && (ModRules.on( PackMobs.ID )
				|| ModRules.on(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules.AntiworldRules.HARD));
	}

	//Called by Level.create (//SHD hook) after the floor's monsters and items are placed. Does nothing and
	//draws no random number without the pack or the "pack monsters" rule.
	public static void afterGeneration( Level l ){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot.AntiworldTarot.afterGeneration( l ); //the tarot pack's cards
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.thief.MagicLingThief.afterGeneration( l );
		if (!active()) return;
		convicts( l );
		destroyers( l );
		ants( l );
	}

	//the level's monsters of these classes, in a fixed order (the level keeps them in a hash set)
	private static ArrayList<Mob> sorted( Level l, Class<?>... classes ){
		ArrayList<Mob> out = new ArrayList<>();
		for (Mob m : l.mobs){
			for (Class<?> c : classes) if (m.getClass() == c) out.add( m );
		}
		Collections.sort( out, new Comparator<Mob>(){
			@Override
			public int compare( Mob a, Mob b ){
				return Integer.compare( a.pos, b.pos );
			}
		} );
		return out;
	}

	//HardBestiary.completeGroups: a convict alone gets its chain, or a skeleton takes its place
	static void convicts( Level l ){
		for (Mob m : sorted( l, GnollConvict.class )){
			GnollConvict c = (GnollConvict) m;
			if (!GnollConvict.complete( l, c, false )){
				l.mobs.remove( c );
				Skeleton fallback = new Skeleton();
				fallback.pos = c.pos;
				l.mobs.add( fallback );
			}
			c.grouped = true;
		}
	}

	//Piranha.random: 5% of the piranhas a floor puts in its water are destroyers
	static void destroyers( Level l ){
		for (Mob m : sorted( l, Piranha.class, PhantomPiranha.class )){
			if (Random.Float() < DESTROYER){
				Destroyer d = new Destroyer();
				d.pos = m.pos;
				l.mobs.remove( m );
				l.mobs.add( d );
			}
		}
	}

	//HardBestiary.afterGeneration: a nightmare ant in 30% of the sewers' special rooms behind a locked door
	static void ants( Level l ){
		if (!(l instanceof SewerLevel) || l instanceof SewerBossLevel || !(l instanceof RegularLevel)) return;
		if (Dungeon.branch != 0 || Dungeon.depth < 1 || Dungeon.depth > 4) return;
		for (Room r : ((RegularLevel) l).rooms()){
			if (!(r instanceof SpecialRoom)) continue;
			boolean locked = false;
			for (Room.Door d : r.connected.values()){
				if (d != null && l.map[d.x + d.y * l.width()] == Terrain.LOCKED_DOOR){
					locked = true;
					break;
				}
			}
			if (!locked || Random.Float() >= ANT) continue;
			ArrayList<Integer> cells = new ArrayList<>();
			for (int y = r.top + 1; y < r.bottom; y++){
				for (int x = r.left + 1; x < r.right; x++){
					int c = x + y * l.width();
					if (HardMob.free( l, c, false )) cells.add( c );
				}
			}
			if (!cells.isEmpty()){
				NightmareAnt ant = new NightmareAnt();
				ant.pos = Random.element( cells );
				l.mobs.add( ant );
			}
		}
	}
}
