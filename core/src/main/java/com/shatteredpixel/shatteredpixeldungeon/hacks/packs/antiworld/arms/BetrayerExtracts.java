/*
 * Shattered Lab, content pack "Antiworld: arms".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The betrayer's six extracts, brewed in the alchemy pot (14 energy each):
 * - darkness (thrown; from a potion of shrouding fog): smoke over every open cell of the floor;
 * - extract of extract (drunk; from 3 infernal brews): a supernova, like the cursed wand's;
 * - nightmare (drunk; from scrolls of terror and psionic blast): every enemy on the floor is terrified and
 *   thrown as far from the hero as can be;
 * - dreams (drunk; from a potion of healing and a scroll of lullaby): full health, negative effects gone;
 * - leaping (drunk; from an elixir of feather fall): 30 turns of two-cell jumps;
 * - pain (thrown; from potions of toxic, paralytic and corrosive gas): 60 + 4 x depth physical damage to the
 *   one hit, and a cloud of pain around.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.arms;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShroudingFog;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BetrayerExtracts {

	public static final int ENERGY = 14;

	public abstract static class Drinkable extends Elixir {

		protected abstract int icon();

		{
			image = icon();
		}

		@Override
		public void reset(){
			super.reset();
			image = icon();
		}

		@Override
		public int energyVal(){
			return quantity * ENERGY;
		}
	}

	public abstract static class Thrown extends Brew {

		protected abstract int icon();

		{
			image = icon();
		}

		@Override
		public void reset(){
			super.reset();
			image = icon();
		}

		@Override
		public int energyVal(){
			return quantity * ENERGY;
		}
	}

	public static class Darkness extends Thrown {

		@Override
		protected int icon(){
			return ArmsSheet.EXTRACT_DARKNESS;
		}

		@Override
		public void shatter( int cell ){
			SmokeScreen fog = null;
			for (int p = 0; p < Dungeon.level.length(); p++){
				if (Dungeon.level.insideMap( p ) && !Dungeon.level.solid[p]) fog = Blob.seed( p, 180, SmokeScreen.class );
			}
			if (fog != null) GameScene.add( fog );
		}
	}

	public static class ExtractOfExtract extends Drinkable {

		@Override
		protected int icon(){
			return ArmsSheet.EXTRACT_EXTRACT;
		}

		@Override
		public void apply( Hero hero ){
			new CursedWand.SuperNova().effect( this, hero, new Ballistica( hero.pos, hero.pos, Ballistica.STOP_TARGET ), false );
		}
	}

	public static class Nightmare extends Drinkable {

		@Override
		protected int icon(){
			return ArmsSheet.EXTRACT_NIGHTMARE;
		}

		@Override
		public void apply( Hero hero ){
			for (Mob mob : new ArrayList<>( Dungeon.level.mobs )){
				if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY) continue;
				if (!mob.isImmune( Terror.class )) Buff.prolong( mob, Terror.class, Terror.DURATION ).object = hero.id();
				teleportFar( hero, mob );
			}
		}
	}

	public static class Dreams extends Drinkable {

		@Override
		protected int icon(){
			return ArmsSheet.EXTRACT_DREAMS;
		}

		@Override
		public void apply( Hero hero ){
			for (Buff buff : hero.buffs()){
				if (buff.type == Buff.buffType.NEGATIVE && !(buff instanceof LostInventory) && !(buff instanceof AllyBuff)) buff.detach();
			}
			hero.HP = hero.HT;
		}
	}

	public static class Jumping extends Drinkable {

		@Override
		protected int icon(){
			return ArmsSheet.EXTRACT_JUMPING;
		}

		@Override
		public void apply( Hero hero ){
			Buff.prolong( hero, BetrayerJump.class, BetrayerJump.DURATION );
		}
	}

	public static class Pain extends Thrown {

		@Override
		protected int icon(){
			return ArmsSheet.EXTRACT_PAIN;
		}

		@Override
		public void shatter( int cell ){
			Char ch = Actor.findChar( cell );
			if (ch != null){
				ch.damage( Math.max( 0, 60 + Dungeon.scalingDepth() * 4 - ch.drRoll() ), this );
				if (Party.isHero(ch) && !ch.isAlive()){
					Dungeon.fail( this );
					GLog.n( Messages.get( this, "ondeath" ) );
				}
			}
			PainCloud cloud = null;
			for (int p = 0; p < Dungeon.level.length(); p++){
				if (Dungeon.level.insideMap( p ) && !Dungeon.level.solid[p] && Dungeon.level.distance( cell, p ) <= 1){
					cloud = Blob.seed( p, 80, PainCloud.class );
				}
			}
			if (cloud != null) GameScene.add( cloud );
		}
	}

	//the nightmare: to one of the cells farthest from the hero that the creature could walk to
	public static boolean teleportFar( Hero hero, Char target ){
		Level level = Dungeon.level;
		ArrayList<Integer> candidates = new ArrayList<>();
		int farthest = level.distance( hero.pos, target.pos );
		PathFinder.buildDistanceMap( target.pos, BArray.or( level.passable, level.avoid, null ) );
		for (int p = 0; p < level.length(); p++){
			if (PathFinder.distance[p] == Integer.MAX_VALUE || !level.insideMap( p ) || !level.passable[p] || level.pit[p]
					|| p == hero.pos || Actor.findChar( p ) != null || level.getTransition( p ) != null) continue;
			int distance = level.distance( hero.pos, p );
			if (distance < farthest) continue;
			if (distance > farthest){
				candidates.clear();
				farthest = distance;
			}
			candidates.add( p );
		}
		while (!candidates.isEmpty()){
			int cell = candidates.remove( Random.Int( candidates.size() ) );
			if (ScrollOfTeleportation.teleportToLocation( target, cell ) && target.pos == cell) return true;
		}
		return false;
	}

	//exact classes only, so an exotic or a variant is not taken for the plain ingredient
	public static class ExtractRecipe extends Recipe.SimpleRecipe {

		@SafeVarargs
		public ExtractRecipe( Class<? extends Item> result, int[] amounts, Class<? extends Item>... types ){
			output = result;
			outQuantity = 1;
			cost = ENERGY;
			inputs = types;
			inQuantity = amounts;
		}

		@Override
		public boolean testIngredients( ArrayList<Item> ingredients ){
			for (Item item : ingredients){
				boolean matches = false;
				for (Class<?> type : inputs) if (item.getClass() == type) matches = true;
				if (!matches) return false;
			}
			return super.testIngredients( ingredients );
		}
	}

	public static List<Recipe> recipes(){
		return Arrays.<Recipe>asList(
				new ExtractRecipe( Darkness.class, new int[]{1}, PotionOfShroudingFog.class ),
				new ExtractRecipe( ExtractOfExtract.class, new int[]{3}, InfernalBrew.class ),
				new ExtractRecipe( Nightmare.class, new int[]{1, 1}, ScrollOfTerror.class, ScrollOfPsionicBlast.class ),
				new ExtractRecipe( Dreams.class, new int[]{1, 1}, PotionOfHealing.class, ScrollOfLullaby.class ),
				new ExtractRecipe( Jumping.class, new int[]{1}, ElixirOfFeatherFall.class ),
				new ExtractRecipe( Pain.class, new int[]{1, 1, 1}, PotionOfToxicGas.class, PotionOfParalyticGas.class, PotionOfCorrosiveGas.class )
		);
	}
}
