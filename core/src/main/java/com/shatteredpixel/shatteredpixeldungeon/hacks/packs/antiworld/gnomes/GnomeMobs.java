/*
 * Shattered Lab, content pack "Antiworld: Gnome Mines".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * GnomeMobs: the gnomes of the mines (the fork's GnomeMobs, on the parts of its DinosaurMob they use).
 * Scurrying gnome: 24 HP, 5-10, heals 1 HP every 4 turns and runs for 4 turns (at double speed) when hurt.
 * Fat gnome: 95 HP, 2-6, heals 3 HP a turn. Gnome tamer: 38 HP, never attacks; keeps a bat (it comes with one),
 * heals it by 5 every second turn, sets it on the hero, keeps 6 cells away from the hero, and finds another bat
 * when its own dies. Optical crystal: a mirror or a prism, an immovable object that nothing can harm, the Gnome
 * Wizard's and the prism shard's. Gnome Wizard, the boss of depth 15: 525 HP, 6-13 armor; he keeps away from
 * the hero and fires light beams (20 damage) along the optics, choosing bounced shots, every second turn (one
 * turn of warning on the beam's path); every 28 turns he teleports away; at 40% health and below half his beams
 * are disintegration beams (34 damage, through creatures) and every 7 turns he puts up a new mirror or prism.
 * Killed, he opens the floor and drops the prism shard.
 * Changes from the fork: the hard and Ragnarok branches are cut; the wizard and the tamer, who act on their own
 * and never let the game's monster logic run, now note whether they see the hero as every monster does (in the
 * fork they never did, so every hit on them was a surprise attack and the wizard's evasion never worked); away
 * from his arena (summoned from the bestiary) the wizard fights but does not seal the floor.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.gnomes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class GnomeMobs {

	private GnomeMobs(){}

	//the parts of the fork's DinosaurMob the gnomes use, and its Gnome helpers
	public static abstract class Gnome extends Mob {

		protected int low = 3, high = 7, accuracy = 18, turns;

		{
			HP = HT = 40;
			EXP = 8;
			maxLvl = 18;
			defenseSkill = 15;
		}

		@Override
		public int damageRoll(){
			return Random.NormalIntRange( low, high );
		}

		@Override
		public int attackSkill( Char target ){
			return accuracy;
		}

		@Override
		public boolean reset(){
			return true;
		}

		protected boolean seesHero(){
			return Dungeon.hero() != null && Dungeon.hero().isAlive() && inRange( Dungeon.hero().pos, 8 );
		}

		protected boolean inRange( int p, int d ){
			return Dungeon.level.distance( pos, p ) <= d && new Ballistica( pos, p, Ballistica.PROJECTILE ).collisionPos == p;
		}

		protected boolean stepToward( int p ){
			int old = pos;
			if (getCloser( p )){
				spend( 1f / speed() );
				return moveSprite( old, pos );
			}
			spend( TICK );
			return true;
		}

		//a free cell next to the gnome farther from the hero, or its own cell
		protected int retreatCell(){
			if (Dungeon.hero() == null || rooted) return pos;
			Level l = Dungeon.level;
			int old = pos, best = old;
			int distance = l.distance( old, Dungeon.hero().pos );
			for (int off : PathFinder.NEIGHBOURS8){
				int p = old + off;
				if (l.insideMap( p ) && l.passable[p] && !l.pit[p] && Actor.findChar( p ) == null && l.distance( p, Dungeon.hero().pos ) > distance){
					best = p;
					distance = l.distance( p, Dungeon.hero().pos );
				}
			}
			return best;
		}

		protected boolean fleeTo( int p, float time ){
			int old = pos;
			move( p, true );
			spend( time );
			return moveSprite( old, p );
		}

		protected void updateFov(){
			if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) fieldOfView = new boolean[Dungeon.level.length()];
			Dungeon.level.updateFieldOfView( this, fieldOfView );
		}

		//a gnome that acts on its own notes whether it sees the hero, as the game's monster logic does
		protected void lookForHero(){
			updateFov();
			enemySeen = Dungeon.hero() != null && Dungeon.hero().isAlive() && Dungeon.hero().invisible <= 0 && fieldOfView[Dungeon.hero().pos];
		}

		//a monster put on a free cell within 2 of center; the cell, or -1
		public static int spawnNear( Level l, int center, Mob mob, boolean live ){
			ArrayList<Integer> cells = new ArrayList<>();
			for (int p = 0; p < l.length(); p++){
				if (l.insideMap( p ) && l.distance( p, center ) <= 2 && l.passable[p] && !l.pit[p] && l.findMob( p ) == null
						&& p != l.entrance() && p != l.exit() && (!live || Actor.findChar( p ) == null)
						&& (!mob.properties().contains( Property.LARGE ) || l.openSpace[p])) cells.add( p );
			}
			if (cells.isEmpty()) return -1;
			int p = Random.element( cells );
			mob.pos = p;
			if (live) GameScene.add( mob );
			else l.mobs.add( mob );
			return p;
		}

		private static final String TURNS = "dino_turns";

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( TURNS, turns );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			turns = b.getInt( TURNS );
		}
	}

	public static class Scurrying extends Gnome {

		private int flee;

		{
			spriteClass = GnomeSprites.Scurrying.class;
			HP = HT = 24;
			low = 5;
			high = 10;
			EXP = 7;
		}

		@Override
		public void damage( int n, Object src ){
			super.damage( n, src );
			if (n > 0 && isAlive()) flee = 4;
		}

		@Override
		protected boolean act(){
			if (++turns % 4 == 0) HP = Math.min( HT, HP + 1 );
			if (flee > 0 && paralysed == 0){
				flee--;
				int p = retreatCell();
				if (p != pos) return fleeTo( p, .5f );
			}
			return super.act();
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "flee", flee );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			flee = b.getInt( "flee" );
		}
	}

	public static class Fat extends Gnome {

		{
			spriteClass = GnomeSprites.Fat.class;
			HP = HT = 95;
			low = 2;
			high = 6;
			EXP = 10;
		}

		@Override
		protected boolean act(){
			HP = Math.min( HT, HP + 3 );
			return super.act();
		}
	}

	public static class Tamer extends Gnome {

		private int batId = -1;
		private boolean paired;

		{
			spriteClass = GnomeSprites.Tamer.class;
			HP = HT = 38;
			low = 0;
			high = 0;
			EXP = 9;
		}

		public void pair( Bat bat ){
			batId = bat.id();
			paired = true;
		}

		public Bat bat(){
			Actor a = Actor.findById( batId );
			return a instanceof Bat && ((Bat) a).isAlive() && Dungeon.level.mobs.contains( a ) ? (Bat) a : null;
		}

		@Override
		protected boolean act(){
			if (paralysed > 0) return super.act();
			lookForHero();
			Bat b = bat();
			if (!paired){
				Bat fresh = new Bat();
				if (spawnNear( Dungeon.level, pos, fresh, true ) >= 0){
					pair( fresh );
					b = fresh;
				}
			}
			if (b == null){
				int best = 999;
				for (Mob m : Dungeon.level.mobs){
					if (m instanceof Bat && m.isAlive() && !claimed( m.id(), this )){
						int d = Dungeon.level.distance( pos, m.pos );
						if (d < best){
							best = d;
							b = (Bat) m;
						}
					}
				}
				if (b != null){
					if (best <= 2) pair( b );
					else return stepToward( b.pos );
				}
			} else if (b.HP < b.HT && Dungeon.level.distance( pos, b.pos ) <= 6 && ++turns % 2 == 0){
				b.HP = Math.min( b.HT, b.HP + 5 );
				spend( TICK );
				return true;
			}
			if (b != null && Dungeon.hero() != null && fieldOfView[Dungeon.hero().pos]) b.aggro( Dungeon.hero() );
			if (Dungeon.hero() != null && Dungeon.level.distance( pos, Dungeon.hero().pos ) <= 6){
				int p = retreatCell();
				if (p != pos) return fleeTo( p, TICK );
			}
			if (b != null && Dungeon.level.distance( pos, b.pos ) > 5) return stepToward( b.pos );
			spend( TICK );
			return true;
		}

		private static boolean claimed( int id, Tamer self ){
			for (Mob m : Dungeon.level.mobs){
				if (m instanceof Tamer && m != self && ((Tamer) m).batId == id && m.isAlive()) return true;
			}
			return false;
		}

		@Override
		protected boolean canAttack( Char enemy ){
			return false;
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "bat", batId );
			b.put( "paired", paired );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			batId = b.getInt( "bat" );
			paired = b.getBoolean( "paired" );
		}
	}

	//a mirror or a prism; life above 0 counts down the turns it has left
	public static class Optic extends Mob {

		public boolean prism, ghost;
		public double normal;
		public int life;

		{
			spriteClass = GnomeSprites.Optic.class;
			HP = HT = 1;
			alignment = Alignment.NEUTRAL;
			state = PASSIVE;
			EXP = 0;
			properties.add( Property.IMMOVABLE );
			properties.add( Property.INORGANIC );
		}

		@Override
		protected boolean act(){
			if (life > 0 && --life == 0){
				destroy();
				if (sprite != null) sprite.killAndErase();
				return true;
			}
			spend( TICK );
			return true;
		}

		@Override
		public boolean isInvulnerable( Class effect ){
			return true;
		}

		@Override
		public void damage( int n, Object src ){
		}

		@Override
		public boolean reset(){
			return true;
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "prism", prism );
			b.put( "ghost", ghost );
			b.put( "normal", (float) normal );
			b.put( "life", life );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			prism = b.getBoolean( "prism" );
			ghost = b.getBoolean( "ghost" );
			normal = b.getFloat( "normal" );
			life = b.getInt( "life" );
		}
	}

	public static class Wizard extends Gnome {

		public static final int HEALTH = 525, LIGHT = 20, DISINTEGRATION = 34, TELEPORT_EVERY = 28, OPTIC_EVERY = 7;

		private boolean started, pending, disintegrate, defeated;
		private float shotAngle;
		private int cooldown;

		{
			spriteClass = GnomeSprites.Wizard.class;
			HP = HT = HEALTH;
			low = 14;
			high = 22;
			EXP = 25;
			maxLvl = 30;
			defenseSkill = 26;
			accuracy = 26;
			properties.add( Property.BOSS );
		}

		@Override
		public int drRoll(){
			return Random.NormalIntRange( 6, 13 );
		}

		public boolean started(){
			return started;
		}

		public boolean pending(){
			return pending;
		}

		public boolean disintegrating(){
			return disintegrate;
		}

		public float shotAngle(){
			return shotAngle;
		}

		public int turns(){
			return turns;
		}

		//the fight starts in his arena: the boss bar shows and the floor seals
		private void start(){
			if (!started && Dungeon.level instanceof GnomeBossLevel){
				started = true;
				BossHealthBar.assignBoss( this );
				Dungeon.level.seal();
			}
		}

		@Override
		public void notice(){
			super.notice();
			start();
		}

		@Override
		public void damage( int n, Object src ){
			if (defeated) return;
			if (n > 0) start();
			super.damage( n, src );
		}

		@Override
		protected boolean act(){
			if (!started) start();
			lookForHero();
			if (paralysed > 0){
				if (pending) warn();
				return super.act();
			}
			if (pending){
				pending = false;
				GnomeOptics.fire( pos, shotAngle, disintegrate, disintegrate ? DISINTEGRATION : LIGHT, this );
				spend( TICK );
				cooldown = 1;
				return true;
			}
			if (Dungeon.hero() == null) return super.act();
			boolean phase = GnomeOpticsRules.phaseTwo( HP, HT );
			turns++;
			if (turns % TELEPORT_EVERY == 0 && teleportAway()){
				spend( TICK );
				return true;
			}
			if (phase && turns % OPTIC_EVERY == 0){
				ArrayList<Integer> cells = new ArrayList<>();
				Level l = Dungeon.level;
				for (int p = 0; p < l.length(); p++){
					if (l.insideMap( p ) && l.distance( p, Dungeon.hero().pos ) > 1 && l.distance( p, pos ) <= 8 && l.passable[p]) cells.add( p );
				}
				Random.shuffle( cells );
				for (int p : cells){
					if (GnomeOptics.place( l, p, Random.Int( 2 ) == 0, GnomeOpticsRules.aimNormal( GnomeOpticsRules.angle( pos, p, l.width() ),
							GnomeOpticsRules.angle( p, Dungeon.hero().pos, l.width() ) ), 0, true, Dungeon.hero().pos, pos )){
						spend( TICK );
						return true;
					}
				}
			}
			if (cooldown > 0) cooldown--;
			if (cooldown == 0 && Dungeon.hero().isAlive()){
				boolean dis = phase && Random.Int( 2 ) == 0;
				double a = choose( dis );
				if (Double.isNaN( a ) || !indirect( pos, a, dis )){
					//a nearby cell with a bounced shot: he goes there instead of firing straight
					int opticalPosition = opticalStep( dis );
					if (opticalPosition != pos) return fleeTo( opticalPosition, TICK );
				}
				if (!Double.isNaN( a )){
					shotAngle = (float) a;
					disintegrate = dis;
					pending = true;
					warn();
					spend( TICK );
					return true;
				}
			}
			int p = retreatCell();
			if (p != pos) return fleeTo( p, TICK );
			if (cooldown == 0){
				for (int off : PathFinder.NEIGHBOURS8){
					int n = pos + off;
					if (!rooted && Dungeon.level.insideMap( n ) && Dungeon.level.passable[n] && !Dungeon.level.pit[n] && Actor.findChar( n ) == null){
						return fleeTo( n, TICK );
					}
				}
			}
			spend( TICK );
			return true;
		}

		private boolean teleportAway(){
			Level l = Dungeon.level;
			ArrayList<Integer> cells = new ArrayList<>();
			for (int p = 0; p < l.length(); p++){
				if (l.insideMap( p ) && l.passable[p] && !l.pit[p] && l.findMob( p ) == null && Actor.findChar( p ) == null
						&& l.distance( p, Dungeon.hero().pos ) >= 8 && l.distance( p, pos ) >= 5) cells.add( p );
			}
			Random.shuffle( cells );
			for (int p : cells) if (ScrollOfTeleportation.teleportToLocation( this, p )) return true;
			return false;
		}

		private boolean indirect( int origin, double a, boolean dis ){
			return GnomeOptics.trace( origin, a, dis, true, pos ).indirectHits.contains( Dungeon.hero().pos );
		}

		private double choose( boolean dis ){
			return chooseFrom( pos, dis, false );
		}

		//the best angle from origin that hits the hero: a bounced hit first, one that doesn't come back to origin next
		private double chooseFrom( int origin, boolean dis, boolean indirectOnly ){
			Level l = Dungeon.level;
			ArrayList<Double> angles = new ArrayList<>();
			if (!indirectOnly) angles.add( GnomeOpticsRules.angle( origin, Dungeon.hero().pos, l.width() ) );
			for (Mob m : l.mobs){
				if (m instanceof Optic){
					double a = GnomeOpticsRules.angle( origin, m.pos, l.width() );
					angles.add( a );
					for (int d = 1; d <= 2; d++){
						angles.add( a + d * .5 );
						angles.add( a - d * .5 );
					}
				}
			}
			if (!indirectOnly) for (int a = 0; a < 360; a += 10) angles.add( (double) a );
			double best = Double.NaN;
			int score = Integer.MIN_VALUE;
			for (double a : angles){
				GnomeOpticsRules.Trace t = GnomeOptics.trace( origin, a, dis, true, pos );
				if (!t.hits.contains( Dungeon.hero().pos ) || indirectOnly && !t.indirectHits.contains( Dungeon.hero().pos )) continue;
				int s = (t.indirectHits.contains( Dungeon.hero().pos ) ? 1000 : 0) - (t.hits.contains( origin ) ? 100 : 0);
				if (s > score){
					score = s;
					best = a;
				}
			}
			return best;
		}

		private int opticalStep( boolean dis ){
			if (rooted) return pos;
			Level l = Dungeon.level;
			int best = pos, score = -1;
			for (int off : PathFinder.NEIGHBOURS8){
				int p = pos + off;
				if (!l.insideMap( p ) || !l.passable[p] || l.pit[p] || Actor.findChar( p ) != null) continue;
				double angle = chooseFrom( p, dis, true );
				int distance = l.distance( p, Dungeon.hero().pos );
				if (!Double.isNaN( angle ) && distance > score && distance >= 2){
					best = p;
					score = distance;
				}
			}
			return best;
		}

		//the cells the coming beam crosses, up to the first mirror or prism
		private void warn(){
			GnomeOpticsRules.Trace t = GnomeOptics.trace( pos, shotAngle, disintegrate, false );
			for (int p : t.cells) GameScene.targetedCell( p, 1f );
		}

		@Override
		public void updateSpriteState(){
			super.updateSpriteState();
			if (started && !defeated) BossHealthBar.assignBoss( this );
			if (pending) warn();
		}

		@Override
		public void die( Object cause ){
			if (defeated) return;
			defeated = true;
			super.die( cause );
			if (!(Dungeon.level instanceof GnomeBossLevel)) return;
			((GnomeBossLevel) Dungeon.level).bossDefeated();
			GameScene.bossSlain();
			Dungeon.level.drop( new PrismShard(), pos ).sprite.drop();
		}

		@Override
		public void storeInBundle( Bundle b ){
			super.storeInBundle( b );
			b.put( "started", started );
			b.put( "pending", pending );
			b.put( "dis", disintegrate );
			b.put( "angle", shotAngle );
			b.put( "ray_cd", cooldown );
		}

		@Override
		public void restoreFromBundle( Bundle b ){
			super.restoreFromBundle( b );
			started = b.getBoolean( "started" );
			pending = b.getBoolean( "pending" );
			disintegrate = b.getBoolean( "dis" );
			shotAngle = b.getFloat( "angle" );
			cooldown = b.getInt( "ray_cd" );
		}
	}
}
