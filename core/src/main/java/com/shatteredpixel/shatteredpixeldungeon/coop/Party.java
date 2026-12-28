/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * SPD Koop
 * Copyright (C) 2026 ceddie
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

package com.shatteredpixel.shatteredpixeldungeon.coop;

import com.shatteredpixel.shatteredpixeldungeon.coop.bot.BotPartner;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.PlayerPrompts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The group of heroes in a run. A solo run is a party of one hero.
 * Index 0 is player 1, the others are the partners (coop only).
 */
public class Party {

	public static final int MAX_HEROES = 4;

	public static final ArrayList<Hero> heroes = new ArrayList<>();

	//the hero whose turn is currently being processed (or who acted last)
	private static Hero acting;

	//the hero who most recently started waiting for input, the UI and camera show this hero
	private static Hero inputHero;

	//the hero who triggered the current level transition, the others are placed next to them
	public static Hero transitionLeader;

	public interface HeroCheck {
		boolean check( Hero h );
	}

	//java.util.function.Consumer needs Android 7
	public interface HeroAction {
		void accept( Hero h );
	}

	public static void reset(){
		heroes.clear();
		acting = null;
		inputHero = null;
		transitionLeader = null;
		CoopState.reset();
		EarlyChoice.reset();
	}

	public static void add( Hero hero ){
		if (!heroes.contains(hero)) heroes.add(hero);
	}

	//true while a run is loaded (in game or in the rankings)
	public static boolean inRun(){
		return !heroes.isEmpty();
	}

	public static boolean isCoop(){
		return heroes.size() > 1;
	}

	//SHD: a coop game is played, or prepared in the hero select
	public static boolean coopSetting(){
		return isCoop() || Net.isOnline() || HeroSelectScene.coopMode;
	}

	public static int size(){
		return heroes.size();
	}

	public static Hero get( int index ){
		return index >= 0 && index < heroes.size() ? heroes.get(index) : null;
	}

	public static Hero first(){
		return heroes.isEmpty() ? null : heroes.get(0);
	}

	/** The hero something without eyes (a clock of the level, a hazard) turns on: any of those who stand. */
	public static Hero anyone(){
		if (heroes.size() <= 1) return first();
		ArrayList<Hero> standing = standing();
		return standing.isEmpty() ? first() : Random.element( standing );
	}

	/** The hero who keeps the marks of the whole run (the state of a quest, a door which was opened): always the first. */
	public static Hero keeper(){
		return first();
	}

	public static int indexOf( Hero hero ){
		return heroes.indexOf(hero);
	}

	public static boolean isHero( Object o ){
		return o instanceof Hero && heroes.contains(o);
	}

	public static Hero acting(){
		Hero certain = about.get();
		if (certain != null) return certain;
		if (acting != null && heroes.contains(acting)) return acting;
		return first();
	}

	public static void setActing( Hero hero ){
		acting = hero;
	}

	public static void setInputHero( Hero hero ){
		inputHero = hero;
	}

	//SHD: the hero some code is about, whoever's turn it is and whichever device it runs on
	private static final ThreadLocal<Hero> about = new ThreadLocal<>();

	/** Runs code which was written for a single hero (the starting gear of a pack, a talent) for this one. */
	public static void about( Hero hero, Runnable action ){
		Hero before = about.get();
		about.set( hero );
		try {
			action.run();
		} finally {
			about.set( before );
		}
	}

	/** Runs code which was written for a single hero once for every hero of the party. */
	public static void forEach( HeroAction action ){
		for (final Hero h : heroes.toArray( new Hero[0] )) about( h, () -> action.accept( h ) );
	}

	//the hero controlled on this device. In hot-seat mode this is the hero waiting for input.
	public static Hero local(){
		Hero certain = about.get();
		if (certain != null) return certain;
		if (Net.isOnline()){
			//on the host, logic which runs for the remote player works with their hero (like hot-seat)
			Hero remote = PlayerPrompts.target();
			if (remote != null && heroes.contains(remote)) return remote;
			if (Net.localHeroIndex < heroes.size()) return heroes.get(Net.localHeroIndex);
		}
		if (inputHero != null && heroes.contains(inputHero)) return inputHero;
		return acting();
	}

	//the hero shown on this device (camera). Online always the own hero, even while the
	//logic works for the partner and local() returns their hero
	public static Hero viewer(){
		if (Net.isOnline() && Net.localHeroIndex < heroes.size()) return heroes.get(Net.localHeroIndex);
		return local();
	}

	//above zero while the scene updates the dungeon itself (sprites, missiles, effects) and not the interface:
	//callbacks of animations continue the turn of whoever acts, they are not about the hero shown on this device
	private static int worldUpdate = 0;

	public static void beginWorldUpdate(){
		worldUpdate++;
	}

	public static void endWorldUpdate(){
		worldUpdate--;
	}

	/**
	 * The hero that code written for a single hero (the content packs) is about. Alone this is always the hero.
	 * With two heroes it depends on what runs right now:
	 * - the turn of a hero, or of a buff on a hero: that hero
	 * - the turn of an ally somebody called: whoever called it
	 * - the turn of anything else: the hero it fights, or else the nearest one
	 * - the interface: the hero of the player on this device
	 */
	public static Hero current(){
		if (heroes.size() <= 1) return first();
		Hero certain = about.get();
		if (certain != null) return certain;
		if (!Actor.onActorThread() && worldUpdate == 0) return local();

		Actor actor = Actor.currentActor();
		if (actor instanceof Buff && ((Buff) actor).target != null) actor = ((Buff) actor).target;
		if (actor instanceof Hero && heroes.contains(actor)) return (Hero) actor;
		if (actor instanceof Mob){
			Hero owner = ((Mob) actor).alignment == Char.Alignment.ALLY ? byId( ((Mob) actor).summonerId ) : null;
			if (owner != null) return owner;
			Char enemy = ((Mob) actor).coopEnemy();
			return enemy instanceof Hero && heroes.contains(enemy) ? (Hero) enemy : nearestOrFirst( ((Mob) actor).pos );
		}
		if (actor instanceof Char) return nearestOrFirst( ((Char) actor).pos );
		return acting();
	}

	//online: true if this hero is controlled by the player on the other device
	public static boolean isRemote( Hero hero ){
		return Net.isHost() && hero != null && indexOf(hero) != Net.localHeroIndex;
	}

	//true if the player on this device can choose an action: it is their turn, or both heroes have it at the same time
	public static boolean canAct(){
		Hero hero = local();
		return hero != null && (hero.ready || EarlyChoice.open( hero ));
	}

	//everybody else, in the order of the players
	public static ArrayList<Hero> partnersOf( Hero hero ){
		ArrayList<Hero> result = new ArrayList<>( heroes );
		result.remove( hero );
		return result;
	}

	/** The partner who is closest, somebody on their feet if there is anyone. Null alone. */
	public static Hero partnerNear( Hero hero ){
		Hero result = null;
		int dist = Integer.MAX_VALUE;
		for (Hero h : heroes){
			if (h == hero) continue;
			int d = Dungeon.level != null ? Dungeon.level.distance( hero.pos, h.pos ) : 0;
			if (!isStanding( h )) d += 100000;
			if (d < dist){
				dist = d;
				result = h;
			}
		}
		return result;
	}

	public static Hero leader(){
		if (transitionLeader != null && heroes.contains(transitionLeader)) return transitionLeader;
		return acting();
	}

	public static boolean isStanding( Hero h ){
		return h != null && h.isAlive() && !h.isDowned();
	}

	//interrupts every hero, e.g. when something dangerous happens
	public static void interruptAll(){
		for (Hero h : heroes){
			h.interrupt();
		}
	}

	public static boolean anyHero( HeroCheck check ){
		for (Hero h : heroes){
			if (check.check(h)) return true;
		}
		return false;
	}

	/** A hero this is true for (the one the code runs for comes first), or null. */
	public static Hero one( HeroCheck check ){
		Hero current = current();
		if (current == null || check.check( current )) return current;
		for (Hero h : heroes){
			if (check.check(h)) return h;
		}
		return null;
	}

	/** The zone of a boss arena: the fight starts once every hero stands in it. */
	public static boolean allStanding( HeroCheck check ){
		//(a test's second hero who only stands around isn't waited for)
		return allHeroes( h -> isStanding(h) && check.check(h) || BotPartner.IDLE && h != first() );
	}

	public static boolean allHeroes( HeroCheck check ){
		for (Hero h : heroes){
			if (!check.check(h)) return false;
		}
		return !heroes.isEmpty();
	}

	//helpful effects of an item reach the user and, in coop, the partner who is on their feet
	public static ArrayList<Hero> withPartner( Hero user ){
		ArrayList<Hero> result = standing();
		result.remove( user );
		result.add( 0, user );
		return result;
	}

	public static ArrayList<Hero> standing(){
		ArrayList<Hero> result = new ArrayList<>();
		for (Hero h : heroes){
			if (isStanding(h)) result.add(h);
		}
		return result;
	}

	public static boolean anyDowned(){
		for (Hero h : heroes){
			if (h.isDowned()) return true;
		}
		return false;
	}

	//true if no hero is able to act anymore. This ends the game.
	public static boolean allDowned(){
		for (Hero h : heroes){
			if (h.isAlive()) return false;
		}
		return true;
	}

	//nearest standing hero to a cell, by path-independent distance
	public static Hero nearest( int pos ){
		Hero result = null;
		int dist = Integer.MAX_VALUE;
		for (Hero h : heroes){
			if (!isStanding(h)) continue;
			int d = Dungeon.level != null ? Dungeon.level.distance(pos, h.pos) : 0;
			if (d < dist){
				dist = d;
				result = h;
			}
		}
		return result;
	}

	//nearest standing hero, falling back to the first hero, never null if a run is active
	public static Hero nearestOrFirst( int pos ){
		Hero h = nearest(pos);
		return h != null ? h : first();
	}

	/** The time until every standing hero has had a turn: how long a warned attack waits at least. */
	public static float cooldown(){
		float result = 0;
		for (Hero h : heroes){
			if (isStanding(h) || heroes.size() == 1) result = Math.max( result, h.cooldown() );
		}
		return result;
	}

	/** The most points any hero has in a talent, for effects which nobody in particular causes anymore. */
	public static int talent( Talent talent ){
		int points = 0;
		for (Hero h : heroes) points = Math.max( points, h.pointsInTalent( talent ) );
		return points;
	}

	public static Hero heroAt( int pos ){
		for (Hero h : heroes){
			if (h.pos == pos) return h;
		}
		return null;
	}

	public static Hero byId( int id ){
		for (Hero h : heroes){
			if (h.id() == id) return h;
		}
		return null;
	}

	//returns the hero who owns an item (inventory or equipped), or null
	public static Hero ownerOf( Item item ){
		if (item == null) return null;
		for (Hero h : heroes){
			if (h.belongings == null) continue;
			//direct iteration, so that items hidden by lost inventory are still found
			for (Item i : h.belongings){
				if (i == item) return h;
			}
		}
		return null;
	}

	/**
	 * Resolves the source of damage/effects to the hero who caused it, or null.
	 */
	/** The hero an item is about: whoever carries it, or else the hero the code runs for. */
	public static Hero holder( Item item ){
		if (heroes.size() <= 1) return first();
		Hero owner = ownerOf( item );
		return owner != null ? owner : current();
	}

	/** The hero a buff is on, or else (a buff on a monster) the hero the code runs for. */
	public static Hero of( Buff buff ){
		return buff.target instanceof Hero ? (Hero) buff.target : current();
	}

	/** How many copies of a reward meant for every hero (a crown, a mask) are dropped: one for each this is true for, at least one. */
	public static int copies( HeroCheck check ){
		int copies = 0;
		for (Hero h : heroes){
			if (check.check(h)) copies++;
		}
		return Math.max( 1, copies );
	}

	/** The hero who may act right now, or null: online both players may have their turn at the same time. */
	public static Hero waiting(){
		if (heroes.size() <= 1){
			Hero h = first();
			return h != null && h.isAlive() && h.ready && Actor.isCurrentOrIdle( h ) ? h : null;
		}
		for (Hero h : heroes){
			if (isStanding(h) && h.ready && Actor.isCurrentOrIdle( h )) return h;
		}
		return null;
	}

	/** Who caused the death of a mob or an effect on it, or else the hero the code runs for. */
	public static Hero causer( Object src ){
		Hero source = heroes.size() <= 1 ? null : sourceHero( src );
		return source != null ? source : current();
	}

	public static Hero sourceHero( Object src ){
		return CoopState.sourceHero(src);
	}

	//if a level is sealed or similar, positions which are adjacent are preferred
	public static boolean isAdjacentTo( Hero a, Hero b ){
		return a != null && b != null && Dungeon.level.adjacent(a.pos, b.pos);
	}

	//standing distance check, used e.g. for stairs
	public static boolean partnerWithin( Hero hero, int cell, int dist ){
		for (Hero h : heroes){
			if (h == hero) continue;
			if (Dungeon.level.distance(h.pos, cell) > dist) return false;
		}
		return true;
	}
}
