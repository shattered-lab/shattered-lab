/*
 * Shattered Lab, content pack "Sprouted: loose items".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * Sprouted's loose items: the moon berry and the full moon berry (Moon Fury: four times the damage of the next
 * hit), the grain of magic rice (rice balls and dumpling bombs), the turrets Mr Destructo and Mr Destructo 2.0
 * (thrown, they fire death rays that also hurt the hero), the seeking bombs (thrown, they hunt monsters) and
 * the auto potion charm (it drinks a potion of healing when the hero is nearly dead). Also the rat boss, a
 * rare floor 1 rat with the "pack monsters" rule, and the rule "Monster meat" (MeatDrops).
 * The items drop with the "pack loot" rule (Mr Destructo from floor 3, and from Goo half the time). The moon
 * berry also lies on floor 1 with Dew Draw (sprouted_dew), the rice in the Fortress (sprouted_keys), and the
 * key levels and the bandit king give the berries (sprouted_keys, sprouted_bosses), each only while this pack
 * is on. The Warped pantry's well of transmutation recharges and upgrades Mr Destructo.
 * The golden skeleton key, the towel, the whistle and the steel honeypot of the fork's loose items are in
 * sprouted_bosses and sprouted_pets.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedHooks;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class SproutedItems extends ContentPack {

	public static final String ID = "sprouted_items";

	//F Bestiary depth 1: rat 1, brown bat 1, grey rat 1, rat boss 0.02, so 0.02 / 3.02 of the floor's monsters.
	//The game's floor 1 rotation is 3 rats and a snake, and the pack monsters rule lets at most one place of the
	//4 change, so each rat place turns with the chance that gives that share: 1 - (1 - 4 x share)^(1/3).
	public static final float RAT_BOSS_SHARE = 0.02f / 3.02f;
	public static final float RAT_BOSS_CHANCE = 1 - (float) Math.pow( 1 - 4 * RAT_BOSS_SHARE, 1 / 3.0 );

	@Override
	public String id() {
		return ID;
	}

	public static boolean on() {
		return SproutedHooks.on( ID );
	}

	@Override
	public Image icon() {
		return new ItemSprite( ItemSheet.ACTIVE_MR_DESTRUCTO );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_food" )
				.rowOf( Moonberry.class, FullMoonberry.class, Rice.class ) );
		out.add( new LibraryCatalog.Section( "sec_bombs" )
				.rowOf( SeekingBombItem.class, SeekingClusterBombItem.class ) );
		out.add( new LibraryCatalog.Section( "sec_allies" )
				.rowOf( ActiveMrDestructo.class, InactiveMrDestructo.class, ActiveMrDestructo2.class, InactiveMrDestructo2.class ) );
		out.add( new LibraryCatalog.Section( "sec_artifacts" )
				.rowOf( AutoPotion.class ) );
		return out;
	}

	//weight 1 is about one kind of potion: the berries and bombs are common, the rare finds of the fork
	//(night rewards, the Fortress, the Sokoban charm) are rare
	@Override
	public ArrayList<Loot> loot() {
		ArrayList<Loot> out = new ArrayList<>();
		out.add( Loot.anywhere( Moonberry.class, 0.5f ) );
		out.add( Loot.anywhere( FullMoonberry.class, 0.1f ) );
		out.add( Loot.anywhere( Rice.class, 0.1f ) );
		out.add( Loot.anywhere( ActiveMrDestructo.class, 0.2f ).from( 3 ) );
		out.add( Loot.anywhere( SeekingBombItem.class, 0.3f ) );
		out.add( Loot.anywhere( SeekingClusterBombItem.class, 0.1f ) );
		out.add( Loot.anywhere( AutoPotion.class, 0.05f ) );
		return out;
	}

	@Override
	public ArrayList<Class<? extends Mob>> mobs() {
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( RatBoss.class );
		return out;
	}

	@Override
	public ArrayList<Spawn> spawns() {
		ArrayList<Spawn> out = new ArrayList<>();
		out.add( new Spawn( RatBoss.class, Rat.class, 1, 1, RAT_BOSS_CHANCE ) );
		return out;
	}

	@Override
	public ArrayList<ModRule> rules() {
		ArrayList<ModRule> out = new ArrayList<>();
		out.add( new MeatDrops() );
		return out;
	}

	@Override
	public ArrayList<Item> kit() {
		ArrayList<Item> k = new ArrayList<>();
		k.add( new ActiveMrDestructo().quantity( 2 ) );
		k.add( new ActiveMrDestructo2() );
		k.add( new SeekingBombItem().quantity( 3 ) );
		k.add( new SeekingClusterBombItem().quantity( 2 ) );
		k.add( new Moonberry().quantity( 3 ) );
		k.add( new FullMoonberry() );
		k.add( new Rice() );
		k.add( new AutoPotion() );
		return k;
	}
}
