// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;

import static com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.ForestPoisonBossLevel.ForestBoss2_LasherPos;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal.ClearElemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PhantomPiranha;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShaftParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items.CrivusFruitsFood;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a.LifeTreeSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.FishingSpear;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Qliphoth extends Boss {

	public int state_boss;

	public int state_two_phase;

	public int boss_teleport;

	public int amount = 0;

	{
		initProperty();
		initBaseStatus(8, 13, 33, 8, 150, 0, 3);
		EXP = 20;
		defenseSkill = 8;

		spriteClass = QliphothSprite.class;

		properties.add(Property.BOSS);
		properties.add(Property.ACIDIC);

		SLEEPING = new Sleeping();
		WANDERING = new Wandering();
		HUNTING = new Hunting();

		state = WANDERING;
		state_boss = 2;
	}

	boolean arena;

	void startFight(){
		arena = true;
		state_boss = 0;
		alignment = Alignment.NEUTRAL;
	}

	@Override
	public void damage(int dmg, Object src) {
		LockedFloor lock = Dungeon.hero().buff(LockedFloor.class);
		if (arena && lock != null) LockedFloor.addTimeToAll(dmg * 2);

		if(arena && state_boss>=2){
			float scaleFactor = AscensionChallenge.statModifier(this);
			int scaledDmg = Math.round(dmg/scaleFactor);
			if (scaledDmg >= 5){
				//takes 5/6/7/8/9/10 dmg at 5/7/10/14/19/25 incoming dmg
				scaledDmg = 4 + (int)(Math.sqrt(8*(scaledDmg - 4) + 1) - 1)/2;
			}
			dmg = (int)(scaledDmg*AscensionChallenge.statModifier(this));
		}

		super.damage(dmg, src);
	}

	public static int[] SuperAttack_Pos = new int[]{
			772,650,283,438
	};

	public static int[] Ling_Pos = new int[]{
			650,438
	};

	@Override
	public boolean isAlive() {
		return super.isAlive() || state_boss<2;
	}

	private boolean onlyFish(){
		if (arena) for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof PhantomPiranha && mob.alignment == Alignment.ENEMY && mob.isAlive()) return true;
		}
		return false;
	}

	@Override
	protected boolean act() {
		if (!arena) return super.act();

		boolean hard = Dungeon.isChallenged(Challenges.STRONGER_BOSSES);
		GameScene.add(Blob.seed(pos, state_boss >= 2 ? 100 : 120, DiedBlobs.class));
		for (int i : SuperAttack_Pos) GameScene.add(Blob.seed(i, 10, Invisibility_Fogs.class));

		if (state_boss == 0 && amount >= 4){
			HP = 100;
			state_boss++;
			for (int i : ForestBoss2_LasherPos){
				QliphothLasher vine = new QliphothLasher();
				vine.HT = vine.HP = 20;
				vine.state_lasher_boss = 1;
				Buff.affect(vine, Lasher_Damage.class);
				summon(vine, i);
			}
			if (hard) for (int i : new int[]{541,547}){
				ClearElemental elemental = new ClearElemental();
				elemental.HT = elemental.HP = 30;
				Buff.affect(elemental, Barrier.class).setShield(30);
				elemental.state = elemental.WANDERING;
				summon(elemental, i);
			}
			warn(0x808c8c8c, "summon");
			for (int i : SuperAttack_Pos){
				bolt(MagicMissile.SHAMAN_PURPLE, i);
				if (!hard) Dungeon.level.drop(new FishingSpear(), i);
				Dungeon.level.drop(new FishingSpear(), i);
			}
		} else if (state_boss == 1 && amount >= 8){
			state_boss++;
			HP = 60;
			alignment = Alignment.ENEMY;
			warn(0x80cc0000, "an_argy");
			for (int i : Ling_Pos){
				bolt(MagicMissile.SHAMAN_BLUE, i);
				Dungeon.level.drop(new Purity(), hard ? (Random.Float() > 0.5f ? 650 : 438) : i);
			}
			if (hard) for (int i : new int[]{408,680}){
				PhantomPiranha fish = new PhantomPiranha();
				fish.HT = fish.HP = 30;
				fish.state = fish.WANDERING;
				summon(fish, i);
			}
		}
		return super.act();
	}

	private void warn(int color, String key){
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		sprite.showStatus(CharSprite.NEGATIVE, "!!!");
		GameScene.flash(color);
		GLog.n(Messages.get(this, key));
	}

	// Commit the wave before the next save, even if a projectile is still in flight.
	private void bolt(int type, int cell){
		MagicMissile.boltFromChar(sprite.parent, type, sprite, cell, () -> {});
	}

	private void summon(Mob mob, int cell){
		bolt(MagicMissile.FIRE, cell);
		mob.pos = cell;
		GameScene.add(mob);
	}

	@Override
	public boolean isInvulnerable(Class effect){
		return state_boss < 2 || onlyFish();
	}

	@Override
	public boolean reset() {
		return true;
	}

	public static class Lasher_Damage extends Buff {

		@Override
		public boolean act() {
			if (target.alignment != Alignment.ENEMY){
				detach();
			}
			spend( TICK );
			return true;
		}

		@Override
		public void detach() {
			super.detach();
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m instanceof Qliphoth && ((Qliphoth)m).arena && ((Qliphoth)m).state_boss < 2){
					m.damage(10, this);
				}
			}
		}
	}

	@Override
	protected boolean getCloser( int target ) {

		if (!arena) return super.getCloser(target);
		if (rooted) {
			return false;
		}

		int step = Dungeon.findStep( this, target, Dungeon.level.water, fieldOfView, true );
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}

	@Override
	protected boolean getFurther( int target ) {
		int step = Dungeon.flee( this, target, Dungeon.level.water, fieldOfView, true );
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}

	{
		for (Class c : new BlobImmunity().immunities()){
			if (c != Electricity.class && c != Freezing.class){
				immunities.add(c);
			}
		}
		immunities.add( Burning.class );
		immunities.add(DiedBlobs.class);
	}

	//if there is not a path to the enemy, piranhas act as if they can't see them
	private class Sleeping extends Mob.Sleeping{
		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV) {
				PathFinder.buildDistanceMap(enemy.pos, Dungeon.level.water, viewDistance);
				enemyInFOV = PathFinder.distance[pos] != Integer.MAX_VALUE;
			}

			return super.act(enemyInFOV, justAlerted);
		}
	}

	private class Wandering extends Mob.Wandering{
		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV) {
				PathFinder.buildDistanceMap(enemy.pos, Dungeon.level.water, viewDistance);
				enemyInFOV = PathFinder.distance[pos] != Integer.MAX_VALUE;
			}

			return super.act(enemyInFOV, justAlerted);
		}
	}

	private class Hunting extends Mob.Hunting{

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV && !(Dungeon.isChallenged(Challenges.STRONGER_BOSSES))) {
				PathFinder.buildDistanceMap(enemy.pos, Dungeon.level.water, viewDistance);
				enemyInFOV = PathFinder.distance[pos] != Integer.MAX_VALUE;
			} else {

			}
			return super.act(enemyInFOV,justAlerted);
		}
	}

	@Override
	public void notice() {
		super.notice();
		if (arena && !BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);

			GLog.n(Messages.get(this, "notice"));
			GameScene.flash(0x8000cc00);
			Camera.main.shake(1f,3f);
			this.sprite.showStatus(CharSprite.NEGATIVE, "!!!");

			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		if (!arena) return;
		boolean heroKilled = false;
		for (Char ch : Actor.chars()){
			if (Dungeon.level.distance(pos, ch.pos) > 3) continue;
			if (ch.isAlive()) {
				int damage = Math.round(Random.NormalIntRange(8, 14));
				damage = Math.round( damage * AscensionChallenge.statModifier(this));
				damage = Math.max( 0,  damage - (ch.drRoll() + ch.drRoll()) );
				ch.damage( damage, this );
				if (Party.isHero(ch) && !ch.isAlive()) {
					heroKilled = true;
				}
			}
		}

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob instanceof PhantomPiranha) {
				mob.die( cause );
			}
		}

		if (heroKilled) {
			Dungeon.fail( this );
			GLog.n( Messages.get(this, "explo_kill") );
		}

		if (Dungeon.level.heroFOV[pos]) {
			Sample.INSTANCE.play( Assets.Sounds.BONES );
		}

		for (Hero h : Party.heroes) {
			Purity potionOfPurityLing = h.belongings.getItem(Purity.class);
			if (potionOfPurityLing != null) potionOfPurityLing.detachAll( h.belongings.backpack );
		}

		Dungeon.level.unseal();
		GameScene.bossSlain();
		GLog.w(Messages.get(this,"dead"));

		int pos = 610;

		Dungeon.level.drop( new CrystalKey( Dungeon.depth ), pos ).sprite.drop();
		Badges.validateBossSlain();
		com.shatteredpixel.shatteredpixeldungeon.coop.CoopLevels.moveAll(676);
		Dungeon.level.drop(Random.Float() < 0.65f ? new LifeTreeSword() : new Food(), pos).sprite.drop();

		Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.FOOD),pos);
		Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.FOOD),pos);

		int blobs = Random.chances(new float[]{0, 0, 6, 3, 1});
		for (int i = 0; i < blobs; i++){
			int ofs;
			do {
				ofs = PathFinder.NEIGHBOURS8[Random.Int(6)];
			} while (!Dungeon.level.passable[pos + ofs]);
			Dungeon.level.drop( new CrivusFruitsFood(), pos + ofs ).sprite.drop( pos );
		}

		int flakes = Random.chances(new float[]{0, 0, 6, 3, 1});
		for (int i = 0; i < flakes; i++){
			int ofs;
			do {
				ofs = PathFinder.NEIGHBOURS8[Random.Int(6)];
			} while (!Dungeon.level.passable[pos + ofs]);
			Dungeon.level.drop( new CrivusFruitsFlake(), pos + ofs ).sprite.drop( pos );
		}

	}

	private static final String STATE_BOSS     = "state_lasher_boss";
	private static final String TELEPORT_BOSS  = "teleport_boss";
	private static final String STATE_TWO_BOSS = "state_two_phase";
	private static final String AMOUNT = "amount";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("arena", arena);
		bundle.put(STATE_TWO_BOSS, state_two_phase);
		bundle.put(STATE_BOSS, state_boss);
		bundle.put(TELEPORT_BOSS,boss_teleport);
		bundle.put(AMOUNT,amount);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		arena = bundle.getBoolean("arena");
		if (!arena) return;
		state_two_phase = bundle.getInt(STATE_TWO_BOSS);
		state_boss = bundle.getInt(STATE_BOSS);
		boss_teleport = bundle.getInt(TELEPORT_BOSS);
		if (state != SLEEPING) BossHealthBar.assignBoss(this);
		if ((HP*2 <= HT)) BossHealthBar.bleed(true);
		if(state_boss == 2){
			alignment = Alignment.ENEMY;
		} else {
			alignment = Alignment.NEUTRAL;
		}
		amount = bundle.getInt(AMOUNT);
	}

	@Override
	public String description() {
		String desc = super.description();
		if (onlyFish()) {
			desc += "\n\n" + Messages.get(this, "onlyFish");
		}
		return desc;
	}

	public static class Invisibility_Fogs extends Blob implements Hero.Doom {

		@Override
		public String tileDesc() {
			return Messages.get(this, Dungeon.level.locked? "desc" : "csed" );
		}
		@Override
		protected void evolve() {
			super.evolve();

			int[] map = Dungeon.level.map;

			boolean seen = false;

			int cell;

			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					cell = i + j*Dungeon.level.width();
					if (cur[cell] > 0) {

						off[cell] = cur[cell];
						volume += off[cell];

						if (map[cell] == Terrain.EMBERS) {
							map[cell] = Terrain.GRASS;
							GameScene.updateMap(cell);
						}

						seen = seen || Dungeon.level.visited[cell];

					} else {
						off[cell] = 0;
					}
				}
			}

			for (Hero hero : Party.heroes) {
				if (hero.isAlive() && cur[hero.pos] > 0 && hero.invisible != 1) {
					Buff.prolong(hero, Invisibility.class, 2f);
				}
			}
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			emitter.start( ShaftParticle.FACTORY, 0.9f, 0 );
		}

		@Override
		public void onDeath() {}
	}

	public static class DiedBlobs extends Blob implements Hero.Doom {

		@Override
		public String tileDesc() {
			return Messages.get(this, Dungeon.level.locked? "desc" : "csed" );
		}
		@Override
		protected void evolve() {
			super.evolve();

			int damage = 6;

			Char ch;
			int cell;

			for (int i = area.left; i < area.right; i++){
				for (int j = area.top; j < area.bottom; j++){
					cell = i + j*Dungeon.level.width();
					if (cur[cell] > 0 && (ch = Actor.findChar( cell )) != null) {
						if (!ch.isImmune(this.getClass()) && ch.buff(BlobImmunity.class) == null) {
							if( Dungeon.level.locked ) {
								ch.damage(damage, this);

							}
						}
					}
				}
			}
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );

			emitter.pour( Speck.factory( Speck.TOXIC ), 0.4f );
		}

		@Override
		public void onDeath() {
			Dungeon.fail( getClass() );
		}
	}

}
