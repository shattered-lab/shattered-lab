/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.coop.PartnerInfo;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

public class GamesInProgress {
	
	public static final int MAX_SLOTS = 6; //SHD: was HeroClass.values().length, kept at the game's 6 classes so pack classes don't add save slots

	//Solo runs live in the slots 1..MAX_SLOTS as always. Coop runs have their own slots, so neither ever
	//touches the other: every coop run has an autosave slot (from AUTO_SLOT on) that every automatic save goes to,
	//and the numbered coop slots (from COOP_SLOT on) only change when the player saves into one of them
	//(WndSaveSlot). Loading one of them copies it into the autosave slot of its run first, so a defeat or an
	//autosave never touches it.
	public static final int COOP_SLOT = 51;
	public static final int MAX_COOP_SLOTS = 20;
	public static final int AUTO_SLOT = 100;
	private static final int MAX_AUTO_SLOTS = 100;
	//the numbered slot the running coop game was loaded from or last saved into, -1 if none
	public static int loadedSlot = -1;

	public static boolean isAutoSlot( int slot ){
		return slot >= AUTO_SLOT;
	}

	//the number shown to the player for a slot
	public static int slotNumber( int slot ){
		return slot >= COOP_SLOT ? slot - COOP_SLOT + 1 : slot;
	}

	public static boolean sameRun( Info a, Info b ){
		if (a == null || b == null) return false;
		//(games from before the runs had a number are told apart by their dungeon)
		return a.run != 0 && b.run != 0 ? a.run == b.run : a.seed == b.seed && a.customSeed.equals( b.customSeed );
	}

	//a slot no run uses, or the one which wasn't played for the longest time if there is none left
	private static int freeAutoSlot(){
		Info oldest = null;
		for (int i = AUTO_SLOT; i < AUTO_SLOT + MAX_AUTO_SLOTS; i++){
			Info info = check( i );
			if (info == null && !gameExists( i )) return i;
			if (info != null && (oldest == null || info.lastPlayed < oldest.lastPlayed)) oldest = info;
		}
		return oldest == null ? AUTO_SLOT : oldest.slot;
	}

	private static int autoSlotOf( Info game ){
		for (int i = AUTO_SLOT; i < AUTO_SLOT + MAX_AUTO_SLOTS; i++){
			if (sameRun( game, check( i ) )) return i;
		}
		return freeAutoSlot();
	}

	//off for the test stand, which loads its games from the slots it has chosen
	public static boolean autoSlots = true;

	//called when a run starts or is continued: a coop game is saved in its autosave slot only from now on,
	//a solo game stays in the slot it is in
	public static void useAutoSlot( boolean continuing ){
		if (!autoSlots) return;
		if (continuing){
			Info game = check( curSlot );
			if (game == null || !game.isCoop() || isAutoSlot( curSlot )){
				loadedSlot = -1;
				return;
			}
			int auto = autoSlotOf( game );
			if (!com.shatteredpixel.shatteredpixeldungeon.coop.CoopSaves.copySlot( curSlot, auto )){
				//could not copy: keep playing in the loaded slot rather than losing the game
				return;
			}
			loadedSlot = curSlot;
			curSlot = auto;
		} else if (!partners.isEmpty()){
			//a new run: what a former run may have left in this slot is removed
			curSlot = freeAutoSlot();
			if (FileUtils.dirExists( gameFolder( curSlot ) )) Dungeon.deleteGame( curSlot, true );
			loadedSlot = -1;
		} else {
			loadedSlot = -1;
		}
	}
	
	//null means we have loaded info and it is empty, no entry means unknown.
	private static HashMap<Integer, Info> slotStates = new HashMap<>();
	public static int curSlot;
	
	public static HeroClass selectedClass;
	//classes of the other players when starting a coop run, empty for solo runs
	public static final ArrayList<HeroClass> partners = new ArrayList<>();
	public static boolean randomizedClass = false;
	
	private static final String GAME_FOLDER = "game%d";
	private static final String GAME_FILE	= "game.dat";
	private static final String DEPTH_FILE	= "depth%d.dat";
	private static final String DEPTH_BRANCH_FILE	= "depth%d-branch%d.dat";
	
	public static boolean gameExists( int slot ){
		return FileUtils.dirExists(gameFolder(slot))
				&& FileUtils.fileLength(gameFile(slot)) > 1;
	}
	
	public static String gameFolder( int slot ){
		return Messages.format(GAME_FOLDER, slot);
	}
	
	public static String gameFile( int slot ){
		return gameFolder(slot) + "/" + GAME_FILE;
	}
	
	public static String depthFile( int slot, int depth, int branch ) {
		if (branch == 0) {
			return gameFolder(slot) + "/" + Messages.format(DEPTH_FILE, depth);
		} else {
			return gameFolder(slot) + "/" + Messages.format(DEPTH_BRANCH_FILE, depth, branch);
		}
	}
	
	public static int firstEmpty(){
		for (int i = 1; i <= MAX_SLOTS; i++){
			if (check(i) == null) return i;
		}
		return -1;
	}
	
	//the solo games
	public static ArrayList<Info> checkAll(){
		return sorted( gamesIn( 1, MAX_SLOTS ) );
	}

	//the coop games: the autosaves are always listed first, the one played last at the top
	public static ArrayList<Info> checkCoop(){
		ArrayList<Info> result = gamesIn( AUTO_SLOT, MAX_AUTO_SLOTS );
		Collections.sort( result, lastPlayedComparator );
		result.addAll( sorted( gamesIn( COOP_SLOT, MAX_COOP_SLOTS ) ) );
		return result;
	}

	private static ArrayList<Info> gamesIn( int first, int count ){
		ArrayList<Info> result = new ArrayList<>();
		for (int i = first; i < first + count; i++){
			Info curr = check(i);
			if (curr != null) result.add(curr);
		}
		return result;
	}

	private static ArrayList<Info> sorted( ArrayList<Info> games ){
		switch (SPDSettings.gamesInProgressSort()){
			case "level": default:
				Collections.sort(games, levelComparator);
				break;
			case "last_played":
				Collections.sort(games, lastPlayedComparator);
				break;
		}
		return games;
	}
	
	public static Info check( int slot ) {
		
		if (slotStates.containsKey( slot )) {
			
			return slotStates.get( slot );
			
		} else if (!gameExists( slot )) {
			
			slotStates.put(slot, null);
			return null;
			
		} else {
			
			Info info;
			try {
				
				Bundle bundle = FileUtils.bundleFromFile(gameFile(slot));

				if (bundle.getInt( "version" ) < ShatteredPixelDungeon.v3_1_1) {
					info = null;
				} else {

					info = new Info();
					info.slot = slot;
					Dungeon.preview(info, bundle);
				}

			} catch (IOException e) {
				info = null;
			} catch (Exception e){
				ShatteredPixelDungeon.reportException( e );
				info = null;
			}
			
			slotStates.put( slot, info );
			return info;
			
		}
	}

	public static void set(int slot) {
		Info info = new Info();
		info.slot = slot;

		info.lastPlayed = Dungeon.lastPlayed;
		info.run = Dungeon.run;
		info.title = Dungeon.title;
		
		info.depth = Dungeon.depth;
		info.challenges = Dungeon.challenges;

		info.seed = Dungeon.seed;
		info.customSeed = Dungeon.customSeedText;
		info.daily = Dungeon.daily;
		info.dailyReplay = Dungeon.dailyReplay;
		
		info.level = Party.first().lvl;
		info.str = Party.first().STR;
		info.strBonus = Party.first().STR() - Party.first().STR;
		info.exp = Party.first().exp;
		info.hp = Party.first().HP;
		info.ht = Party.first().HT;
		info.shld = Party.first().shielding();
		info.heroClass = Party.first().heroClass;
		info.subClass = Party.first().subClass;
		info.armorTier = Party.first().tier();

		info.partners = PartnerInfo.ofParty();
		
		info.goldCollected = Statistics.goldCollected;
		info.maxDepth = Statistics.deepestFloor;

		slotStates.put( slot, info );
	}
	
	public static void setUnknown( int slot ) {
		slotStates.remove( slot );
	}
	
	public static void setAllUnknown() {
		slotStates.clear();
	}
	
	public static void delete( int slot ) {
		slotStates.put( slot, null );
	}
	
	public static class Info {
		public int slot;

		//the number of the run, and the title the player gave this game (may be empty)
		public long run;
		public String title = "";

		public int depth;
		public int version;
		public int challenges;

		public long seed;
		public String customSeed;
		public boolean daily;
		public boolean dailyReplay;
		public long lastPlayed;

		public int level;
		public int str;
		public int strBonus;
		public int exp;
		public int hp;
		public int ht;
		public int shld;
		public HeroClass heroClass;
		public HeroSubClass subClass;
		public int armorTier;

		//the partners in a coop run, empty for solo runs
		public ArrayList<PartnerInfo> partners = new ArrayList<>();

		public boolean isCoop(){
			return !partners.isEmpty();
		}
		
		public int goldCollected;
		public int maxDepth;
	}
	
	public static final Comparator<GamesInProgress.Info> levelComparator = new Comparator<GamesInProgress.Info>() {
		@Override
		public int compare(GamesInProgress.Info lhs, GamesInProgress.Info rhs ) {
			if (rhs.level != lhs.level){
				return (int)Math.signum( rhs.level - lhs.level );
			} else {
				return lastPlayedComparator.compare(lhs, rhs);
			}
		}
	};

	public static final Comparator<GamesInProgress.Info> lastPlayedComparator = new Comparator<GamesInProgress.Info>() {
		@Override
		public int compare(GamesInProgress.Info lhs, GamesInProgress.Info rhs ) {
			return (int)Math.signum( rhs.lastPlayed - lhs.lastPlayed );
		}
	};
}
