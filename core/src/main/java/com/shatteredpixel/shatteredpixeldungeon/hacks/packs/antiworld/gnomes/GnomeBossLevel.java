/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeBossLevel: floor 15 of the rat route, the Gnome Wizard's arena. A 21x21 hall with four crystal clusters,
 * the stairs up in the south and the way on in the north, and the wizard near the north wall. 38 optics stand
 * in the hall at the start: a mirror that sends his beam from the wizard to the stairs up, then prisms and
 * mirrors on random free cells off that beam's path (one in five a prism; one in three aimed from the wizard to
 * the stairs, the others at random), none of them cutting a way. The floor seals when the wizard first acts
 * and opens when he dies. The way on in the north leads to depth 16 once a later part of the route adds it,
 * and shows the fork's "not yet open" message until then.
 * Changes from the fork: there the way on led to the Forge of Wishes (part 3 of the rat route, not here yet).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branches;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Set;

public class GnomeBossLevel extends Level implements Branches.LocalFall {

	{
		color1 = GnomeMines.COLOR1;
		color2 = GnomeMines.COLOR2;
	}

	public static final int W = 25;
	public static final int ENTRY = 12 + 21 * W, EXIT = 12 + 3 * W, WIZARD = 12 + 7 * W, FIRST_MIRROR = 17 + 14 * W;
	public static final int OPTICS = 38;

	//the wizard is dead: the floor is open (and he never comes back on it)
	private boolean beaten;

	public boolean beaten(){
		return beaten;
	}

	//Wizard.die
	public void bossDefeated(){
		beaten = true;
		unseal();
	}

	@Override
	public String tilesTex(){
		return GnomeSprites.DIR + "tiles_gnome_mines.png";
	}

	@Override
	public String waterTex(){
		return GnomeSprites.DIR + "water_gnome_mines.png";
	}

	@Override
	public void playLevelMusic(){
		GnomeMines.playMusic( locked );
	}

	@Override
	public void seal(){
		if (locked) return;
		super.seal();
		Game.runOnRenderThread( this::playLevelMusic );
	}

	@Override
	public void unseal(){
		if (!locked) return;
		super.unseal();
		Game.runOnRenderThread( this::playLevelMusic );
	}

	@Override
	protected boolean build(){
		feeling = Feeling.NONE;
		setSize( W, W );
		Painter.fill( this, 2, 2, 21, 21, Terrain.EMPTY );
		map[ENTRY] = Terrain.ENTRANCE;
		map[EXIT] = Terrain.EXIT;
		transitions.add( new LevelTransition( this, ENTRY, LevelTransition.Type.REGULAR_ENTRANCE ) );
		//the way further down the rat route
		transitions.add( new LevelTransition( this, EXIT, LevelTransition.Type.REGULAR_EXIT ) );
		for (int x : new int[]{ 5, 19 }){
			for (int y : new int[]{ 5, 19 }) Painter.fill( this, x - 1, y - 1, 2, 3, Terrain.MINE_CRYSTAL );
		}
		return true;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ){
		if (transition.type == LevelTransition.Type.REGULAR_EXIT){
			if (locked || !beaten) return false;
			if (!GnomeMines.continues()){
				GLog.i( Messages.get( GnomeBossLevel.class, "future" ) );
				return false;
			}
		}
		return super.activateTransition( hero, transition );
	}

	@Override
	protected void createMobs(){
		//a reset of the floor (a resurrection) never brings back a beaten boss and a second prism shard
		if (beaten) return;
		for (Mob m : mobs) if (m instanceof GnomeMobs.Wizard) return;
		GnomeMobs.Wizard w = new GnomeMobs.Wizard();
		w.pos = WIZARD;
		mobs.add( w );
		initialOptics( w );
	}

	private void initialOptics( GnomeMobs.Wizard w ){
		int m = FIRST_MIRROR;
		double a = GnomeOpticsRules.angle( w.pos, m, width() );
		double n = GnomeOpticsRules.aimNormal( a, GnomeOpticsRules.angle( m, entrance(), width() ) );
		GnomeOptics.place( this, m, false, n, 0, false, entrance(), w.pos );
		int[] kinds = new int[length()];
		double[] normals = new double[length()];
		boolean[] occ = new boolean[length()];
		kinds[m] = GnomeOpticsRules.MIRROR;
		normals[m] = n;
		occ[w.pos] = occ[entrance()] = true;
		Set<Integer> protectedRay = GnomeOpticsRules.trace( width(), height(), w.pos, a, false, solid, kinds, normals, occ ).cells;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int p = 0; p < length(); p++){
			if (!protectedRay.contains( p ) && insideMap( p ) && passable[p] && distance( p, w.pos ) > 2 && distance( p, entrance() ) > 2) cells.add( p );
		}
		Random.shuffle( cells );
		int count = 1;
		for (int p : cells){
			if (count >= OPTICS) break;
			boolean prism = count % 5 == 0;
			double normal = count % 3 == 0
					? GnomeOpticsRules.aimNormal( GnomeOpticsRules.angle( w.pos, p, width() ), GnomeOpticsRules.angle( p, entrance(), width() ) )
					: Random.Int( 180 );
			if (GnomeOptics.place( this, p, prism, normal, 0, false, entrance(), w.pos )) count++;
		}
	}

	@Override
	protected void createItems(){
		itemsToSpawn.clear();
	}

	@Override
	public Mob createMob(){
		return null;
	}

	@Override
	public int mobLimit(){
		return 0;
	}

	@Override
	public boolean spawnMob( int disLimit ){
		return false;
	}

	@Override
	public Actor addRespawner(){
		return null;
	}

	@Override
	public int fallCell( boolean fallIntoPit ){
		return entrance();
	}

	private static final String BEATEN = "wizard_beaten";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( BEATEN, beaten );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		beaten = bundle.getBoolean( BEATEN );
	}
}
