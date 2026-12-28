/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Chains;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.Boss;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a.DragonShield;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import java.util.Collections;
import java.util.List;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.ArrayList;

public class FireDragon extends Boss implements Callback {

	private int lastEnemyPos = -1;
	private int fireAttackCooldown;

	private int eatCooldown;

	public int summonedElementals = 0;
	private int targetingPos = -1;

	private int attackCount = 0;

	private boolean noAlive = false;

	//Boss rush abilities (fork FireDragon: MysteryRituals, DragonCurseLock)
	private int mysteryRitualsCooldown;
	private int dragonCurseLockCooldown;

	{
		initProperty();
		if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor()) {
			initBaseStatus(12, 16, 30, 12, 260, 4, 5);
			immunities.add(Terror.class);
		} else {
			initBaseStatus(9, 12, 14, 10, 240, 3, 5);
		}
		EXP = 40;
		properties.add(Property.LARGE);
		spriteClass = FireDragonSprite.class;
		immunities.add(Burning.class);
		immunities.add(HalomethaneBurning.class);
		immunities.add(Frost.class);
		immunities.add(Chill.class);
		immunities.add(Vertigo.class);
		immunities.add(ToxicGas.class);

		HUNTING = new Hunting();
	}

	@Override
	public void damage(int dmg, Object src) {

		LockedFloor lock = Dungeon.hero().buff(LockedFloor.class);
		if (lock != null){
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   LockedFloor.addTimeToAll(dmg);
			else													LockedFloor.addTimeToAll(dmg*1.5f);
		}

		super.damage(dmg, src);

		if (HP<=0 && !noAlive){
			if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor()) dragonMajesty();
			noAlive = true;
			HP = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor()
					? 160 : (Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 80 : HT/2);
			Buff.prolong(this,Invulnerability.class,Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 20f : 12f);
			BossHealthBar.bleed(true);
		}
	}

	@Override
	public float speed() {
		return super.speed() * (buff(HasteEffect.class) != null ? 2f : 1f);
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		return !Dungeon.level.locked || super.isInvulnerable(effect);
	}

	@Override
	public int drRoll() {
		int result = 2;
		if ( buff(VertigoEffect.class) != null){
			result = (int) (result * 1.2f);
		}
		return result;
	}

	@Override
	public int damageRoll() {
		int damage = super.damageRoll();
		if (buff(DamageUpEffect.class) != null){
			damage = (int) (damage * 1.4f);
		}
		return damage;
	}

	@Override
	public float attackDelay() {
		float speed = super.attackDelay();
		if (buff(DamageUpEffect.class) != null){
			speed = speed * 1.5f;
		}
		return speed;
	}

	private void pullEnemy( Char enemy, int pullPos ){
		if (enemy == null || !enemy.isAlive()) {
			return;
		}
		enemy.pos = pullPos;
		enemy.sprite.place(pullPos);
		if(enemy instanceof DiedClearElemet.ClearElemetalGreen){
			Buff.prolong(this, ToxicGasEffect.class, ToxicGasEffect.DURATION);
		} else if(enemy instanceof DiedClearElemet.ClearElemetalGold){
			Buff.prolong(this, HasteEffect.class, HasteEffect.DURATION);
		} else if(enemy instanceof DiedClearElemet.ClearElemetalPure){
			Buff.prolong(this, VertigoEffect.class, VertigoEffect.DURATION);
		} else if(enemy instanceof DiedClearElemet.ClearElemetalDark){
			Buff.prolong(this, DamageUpEffect.class, DamageUpEffect.DURATION);
		} else {
			Buff.prolong(this,BleedingEffect.class, BleedingEffect.DURATION);
		}

		enemy.die(this);
		unwall();
	}

	private void eat(Mob food){
		if (!food.isAlive() || !Dungeon.level.mobs.contains(food)) return;
		if (!isAlive()){
			//Leaving the arena can save it before the animation completes.
			sprite.parent.add(new Chains(sprite.center(),food.sprite.destinationCenter(),Effects.Type.CHAIN,() -> {}));
			food.die(this);
			return;
		}
		sprite.parent.add(new Chains(sprite.center(),food.sprite.destinationCenter(),Effects.Type.CHAIN,() -> {
			if (isAlive() && food.isAlive() && Dungeon.level.mobs.contains(food)){
				Actor.add(new Pushing(food,food.pos,pos,() -> {
					if (isAlive() && food.isAlive() && Dungeon.level.mobs.contains(food)) pullEnemy(food,pos);
				}));
			}
		}));
	}

	private int vacant(int origin){
		if (Actor.findChar(origin)==null) return origin;
		for (int i : PathFinder.NEIGHBOURS8){
			if (Dungeon.level.passable[origin+i] && Actor.findChar(origin+i)==null) return origin+i;
		}
		return -1;
	}

	private void spawn(int origin){
		int cell = vacant(origin);
		if (cell<0) return;
		Mob m = Reflection.newInstance(Random.element(DiedClearElemet.COLORS));
		m.state = m.HUNTING;
		m.pos = cell;
		GameScene.add(m);
		ScrollOfTeleportation.appear(m,cell);
		summonedElementals++;
	}

	//Fork DragonMajesty: on the first fall to 0 HP in Boss rush the dragon summons all five elementals
	//and devours them at once
	private void dragonMajesty(){
		List<Class<? extends DiedClearElemet>> types = new ArrayList<>();
		Collections.addAll(types, DiedClearElemet.COLORS);
		Random.shuffle(types);
		for (Class<? extends DiedClearElemet> type : types){
			Mob element = Reflection.newInstance(type);
			int cell = Dungeon.level.randomRespawnCell(element);
			if (cell == -1) continue;
			element.state = element.HUNTING;
			element.pos = cell;
			GameScene.add(element);
			ScrollOfTeleportation.appear(element, cell);
		}
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof DiedClearElemet) eat(m);
		}
		yell(Messages.get(FireDragon.class, "dragon_majesty"));
	}

	//Fork MysteryRituals: when the dragon loses its target in Boss rush it returns to the centre and devours
	//up to two elementals, every 20 turns
	public void mysteryRituals(){
		if (!com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor()) return;
		if (mysteryRitualsCooldown <= 0){
			int cell = vacant(334);
			if (cell >= 0 && cell != pos) ScrollOfTeleportation.appear(this, cell);
			ArrayList<Mob> elements = new ArrayList<>();
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m instanceof DiedClearElemet) elements.add(m);
			}
			if (elements.size() <= 2){
				for (Mob m : elements) eat(m);
			} else {
				Random.shuffle(elements);
				for (int i = 0; i < 2; i++) eat(elements.get(i));
			}
			mysteryRitualsCooldown = 20;
		}
		yell(Messages.get(this, "dragon_rituals"));
	}

	//Fork DragonCurseLock: in Boss rush the dragon pulls a target from up to 4 cells away with a chain, every
	//35 turns. Returns false if there is no free cell on the chain's path.
	public boolean dragonCurseLock(int target){
		if (dragonCurseLockCooldown > 0) return false;
		Ballistica chain = new Ballistica(pos, target, Ballistica.PROJECTILE);
		int newPos = -1;
		for (int i : chain.subPath(1, chain.dist)){
			if (Actor.findChar(i) == null){
				newPos = i;
				break;
			}
		}
		if (newPos == -1) return false;
		dragonCurseLockCooldown = 35;

		final int newPosFinal = newPos;
		final Char victim = enemy;
		this.target = newPos;
		if (sprite.visible || victim.sprite.visible){
			yell(Messages.get(this, "scorpion_enemy"));
			new Item().throwSound();
			Sample.INSTANCE.play(Assets.Sounds.CHAINS);
			sprite.parent.add(new Chains(sprite.center(), victim.sprite.destinationCenter(), Effects.Type.CHAIN, () -> {
				Actor.add(new Pushing(victim, victim.pos, newPosFinal, () -> pullTarget(victim, newPosFinal)));
				next();
			}));
		} else {
			pullTarget(victim, newPos);
		}
		return true;
	}

	//the fork pulls the target with pullEnemy(), which grants the dragon its bleeding blessing; unlike an elemental
	//the target is not devoured
	private void pullTarget(Char victim, int pullPos){
		if (victim == null || !victim.isAlive()) return;
		victim.pos = pullPos;
		if (victim.sprite != null) victim.sprite.place(pullPos);
		Dungeon.level.occupyCell(victim);
		Buff.prolong(this, BleedingEffect.class, BleedingEffect.DURATION);
		unwall();
		if (Party.isHero(victim)){
			Party.interruptAll();
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	private static void unwall(){
		for (Hero h : Party.heroes) Buff.detach(h, DragonWall.class);
	}

	private void retreat(){
		int cell = vacant(334);
		if (cell>=0 && cell!=pos) ScrollOfTeleportation.appear(this,cell);
	}

	@Override
	public boolean act(){
		if (state!=SLEEPING && !Dungeon.level.locked) notice();
		if (fireAttackCooldown<21) fireAttackCooldown++;
		if (state==WANDERING) leapPos = -1;
		if (paralysed<=0) leapCooldown--;
		lastEnemyPos = enemy!=null ? enemy.pos : Dungeon.hero().pos;
		if (buff(SummonColdDown.class)==null && state!=SLEEPING && summonedElementals<=5){
			spawn(334);

			Buff.affect(this, SummonColdDown.class, HP < 151 ? 15f : 20f);

			yell(Messages.get(this, "elemental"));
			if(Random.Float()<=0.4f && HP<141){
				Buff.affect(this, Healing.class).setHeal(20, 0f, 16);
				yell(Messages.get(this, "healing"));
			}
		}

		if (buff(ToxicGasEffect.class) != null){
			GameScene.add(Blob.seed(pos, 120, ToxicGas.class));
		}

		if(fireAttackCooldown == 20 && state!=SLEEPING && target>=0 && Dungeon.level.distance(pos,target)<2){
			retreat();
			GLog.n(Messages.get(this,"toy"));
		}

		if(summonedElementals>=3 && eatCooldown<30){
			eatCooldown++;
		}

		if (mysteryRitualsCooldown >= 0) mysteryRitualsCooldown--;
		if (dragonCurseLockCooldown >= 0) dragonCurseLockCooldown--;

		if (attackCount>=4 || eatCooldown>=30 && summonedElementals>=3 && HP<151){
			ArrayList<Mob> food = new ArrayList<>();
			for (Mob m : Dungeon.level.mobs) if (m instanceof DiedClearElemet) food.add(m);
			if (attackCount>=4 || Random.Int(1,20)>15 && HP<120){
				for (Mob m : food) eat(m);
			} else if (!food.isEmpty()){
				yell(Messages.get(this,"scorpion"));
				Sample.INSTANCE.play(Assets.Sounds.CHAINS);
				eat(Random.element(food));
			}
			attackCount = eatCooldown = 0;
		}
		return super.act();
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public boolean isAlive() {
		return super.isAlive() || !noAlive;
	}

	@Override
	public int attackProc(Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Int( 2,5 ) > 3) {
			Buff.affect( enemy, Burning.class ).reignite( enemy, 4f );
			retreat();
		}

		if(Random.Int(3,10)>=7 && HP<HT/2){
			int oppositeAdjacent = enemy.pos + (enemy.pos - pos);
			Ballistica trajectory = new Ballistica(enemy.pos, oppositeAdjacent, Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(enemy, trajectory, Random.Int(2,7), false, false, this);
		}

		if (buff(BleedingEffect.class) != null){
			Buff.affect(enemy, Bleeding.class).set(Random.Int(2,5));
		}
		return damage;
	}

	protected boolean doAttack( Char enemy ) {

		if (Dungeon.level.adjacent( pos, enemy.pos )
				|| new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos != enemy.pos) {

			return super.doAttack( enemy );

		} else {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS9) {
				int target = enemy.pos + i;
				if (target != pos && new Ballistica(pos, target, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET).collisionPos == target) {
					candidates.add(target);
				}
			}
			if (candidates.isEmpty()) return super.doAttack(enemy);
			targetingPos = Random.element(candidates);

			if(fireAttackCooldown>=20){
				if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
					sprite.zap( enemy.pos );
					return false;
				} else {
					zap();
					return true;
				}
			} else {
				return super.doAttack( enemy );
			}

		}
	}

	@Override
	public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		boolean result = super.attack( enemy, dmgMulti, dmgBonus, accMulti );
		if(Dungeon.isChallenged(Challenges.STRONGER_BOSSES)){
			attackCount++;
		}

		return result;
	}

	protected void zap() {
		if (targetingPos != -1) {

			spend(1f);

			for (int i : PathFinder.NEIGHBOURS9) {
				if (Dungeon.level.insideMap(targetingPos+i) && !Dungeon.level.solid[targetingPos + i]) {
					CellEmitter.get(targetingPos + i).burst(ElmoParticle.FACTORY, 5);
					GameScene.add(Blob.seed(targetingPos + i, 15, HalomethaneFire.class));
				}
			}
			fireAttackCooldown = 0;

			Invisibility.dispel(this);
			int dmg = Random.NormalIntRange(4, 10);
			dmg = Math.round(dmg * AscensionChallenge.statModifier(this));
			enemy.damage(dmg, new Warlock.DarkBolt());

			if (Party.isHero(enemy) && !enemy.isAlive()) {
				Badges.validateDeathFromEnemyMagic();
				Dungeon.fail(this);
				GLog.n(Messages.get(this, "fire_kill"));
			}

			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
	}

	public void onZapComplete() {
		zap();
		next();
	}
	private static final String TARGETING_POS = "targeting_pos";
	private static final String LAST_ENEMY_POS = "last_enemy_pos";
	private static final String LEAP_POS = "leap_pos";
	private static final String LEAP_CD = "leap_cd";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TARGETING_POS, targetingPos);
		bundle.put("count",fireAttackCooldown);
		bundle.put("se",summonedElementals);
		bundle.put("attack_count",attackCount);
		bundle.put("eat",eatCooldown);

		bundle.put("nolive",noAlive);
		bundle.put("MysteryRituals", mysteryRitualsCooldown);
		bundle.put("DragonCurseLockCooldown", dragonCurseLockCooldown);
		bundle.put(LAST_ENEMY_POS, lastEnemyPos);
		bundle.put(LEAP_POS, leapPos);
		bundle.put(LEAP_CD, leapCooldown);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		targetingPos = bundle.getInt(TARGETING_POS);
		fireAttackCooldown = bundle.getInt("count");
		summonedElementals = bundle.getInt("se");
		eatCooldown = bundle.getInt("eat");
		attackCount = bundle.getInt("attack_count");

		if (state != SLEEPING) BossHealthBar.assignBoss(this);
		lastEnemyPos = bundle.getInt(LAST_ENEMY_POS);
		leapPos = bundle.getInt(LEAP_POS);
		leapCooldown = bundle.getFloat(LEAP_CD);
		noAlive = bundle.getBoolean("nolive");
		mysteryRitualsCooldown = bundle.getInt("MysteryRituals");
		dragonCurseLockCooldown = bundle.getInt("DragonCurseLockCooldown");

	}

	@Override
	public void call() {
		next();
	}

	@Override
	public void die( Object cause ) {

		super.die( cause );

		Dungeon.level.unseal();
		GameScene.bossSlain();
		unwall();

		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof DiedClearElemet) eat(m);
		}
		if(!DragonBranch.slain()){
			Dungeon.level.drop( new DragonHeart(),  pos ).sprite.drop();
		}

		Dungeon.level.drop( new DragonShield().upgrade(), pos ).sprite.drop();

		//fork FireDragon.die: the boss loot flakes of Mob.GetBossLoot, then the treasure that Boss rush skips
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.bossLoot(pos);

		if (!com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor()) {
			Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.ARTIFACT),pos);
			Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.WAND),pos);
			Dungeon.level.drop(Generator.randomUsingDefaults(Generator.Category.POTION),pos);

			Ankh item = new Ankh();
			item.bless();
			Dungeon.level.drop(item,pos);

			DragonWater dewdrop = new DragonWater();
			Dungeon.level.drop(dewdrop,334);
		}
		boolean lingjing = false;
		for (Hero h : Party.heroes){
			for (ClearCryStal w : h.belongings.getAllItems(ClearCryStal.class).toArray(new ClearCryStal[0])){
				w.detachAll(h.belongings.backpack);
				new ClearHStal().quantity(w.quantity()).identify().collect(h.belongings.backpack);
			}
			for (LingJing w : h.belongings.getAllItems(LingJing.class).toArray(new LingJing[0])){
				w.detachAll(h.belongings.backpack);
				lingjing = true;
			}
		}

		SPDSettings.put("shd_dragon_slain",true);
		if (lingjing) GLog.n(Messages.get(this, "lingjing"));
		Statistics.bossScores[0] += 2400;
		yell( Messages.get(this, "defeated") );
		GLog.w(Messages.get(this, "clear"));
		if(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor()
				|| Dungeon.isChallenged(Challenges.STRONGER_BOSSES)){
			Dungeon.level.drop(new CrystalKey(Dungeon.depth), pos).sprite.drop();
		}
	}

	@Override
	public void notice(){
		super.notice();
		if (Dungeon.level.locked) return;
		state = HUNTING;
		Dungeon.level.seal();
		BossHealthBar.assignBoss(this);
		com.shatteredpixel.shatteredpixeldungeon.coop.CoopLevels.moveAll(845);
		spawn(334);
		spawn(332);
		for (Hero h : Party.heroes) Buff.affect(h,DragonWall.class).lock(this);

			GameScene.flash(0xFF0000);
			Camera.main.shake(1f,3f);
			this.sprite.showStatus(CharSprite.NEGATIVE, "!!!");

			GLog.n(Messages.get(this, "notice"));
	}
	public static class BleedingEffect extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		public static final float DURATION	= 30f;
		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0xE44D3C);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}

	public static class ToxicGasEffect extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		public static final float DURATION	= 70f;
		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0x00FF00);
		}
		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}

	public static class DamageUpEffect extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		public static final float DURATION	= 50f;
		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0x808080);
		}
		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}

	public static class VertigoEffect extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		public static final float DURATION	= 80f;
		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0x792F9E);
		}
		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}

	public static class HasteEffect extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}

		public static final float DURATION	= 20f;
		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}
		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0xFFFF00);
		}
		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}
	}

	public static class SummonColdDown extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public static final float DURATION	= 10f;

		@Override
		public float iconFadePercent() {
			return Math.max(0, (DURATION - visualcooldown()) / DURATION);
		}

	}

	private int leapPos = -1;
	private float leapCooldown = 0;

	public class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {

			if (leapPos != -1){

				leapCooldown = Random.NormalIntRange(12, 23);

				if (rooted){
					leapPos = -1;
					return true;
				}

				Ballistica b = new Ballistica(pos, leapPos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
				leapPos = b.collisionPos;

				final Char leapVictim = Actor.findChar(leapPos);
				final int endPos;

				if (leapVictim != null){
					int bouncepos = -1;
					for (int i : PathFinder.NEIGHBOURS8){
						if ((bouncepos == -1 || Dungeon.level.trueDistance(pos, leapPos+i) < Dungeon.level.trueDistance(pos, bouncepos))
								&& Actor.findChar(leapPos+i) == null && Dungeon.level.passable[leapPos+i]){
							bouncepos = leapPos+i;
						}
					}
					if (bouncepos == -1) {
						leapPos = -1;
						return true;
					} else {
						endPos = bouncepos;
					}
				} else {
					endPos = leapPos;
				}

				sprite.visible = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[leapPos] || Dungeon.level.heroFOV[endPos];
				sprite.jump(pos, leapPos, new Callback() {
					@Override
					public void call() {

						if (leapVictim != null && alignment != leapVictim.alignment){
							if (hit(FireDragon.this, leapVictim, Char.INFINITE_ACCURACY, false)) {
								GameScene.add(Blob.seed(leapPos, 12,HalomethaneFire.class));
								leapVictim.sprite.flash();
								Sample.INSTANCE.play(Assets.Sounds.HIT);
							} else {
								leapVictim.sprite.showStatus( CharSprite.NEUTRAL, leapVictim.defenseVerb() );
								Sample.INSTANCE.play(Assets.Sounds.MISS);
							}
						}

						if (endPos != leapPos){
							Actor.add(new Pushing(FireDragon.this, leapPos, endPos));
						}

						pos = endPos;
						leapPos = -1;
						sprite.idle();
						Dungeon.level.occupyCell(FireDragon.this);
						next();
					}
				});
				return false;
			}

			enemySeen = enemyInFOV;

			if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses.BossRush.rushFloor()
					&& dragonCurseLockCooldown <= 0
					&& enemyInFOV
					&& !isCharmedBy( enemy )
					&& !canAttack( enemy )
					&& Dungeon.level.distance( pos, enemy.pos ) < 5
					&& dragonCurseLock(enemy.pos)){
				return !(sprite.visible || enemy.sprite.visible);
			}

			if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )) {

				return doAttack( enemy );

			} else {

				if (enemyInFOV) {
					target = enemy.pos;
				} else if (enemy == null || !enemy.isAlive()) {

					state = WANDERING;
					target = Dungeon.level.randomDestination( FireDragon.this );
					return true;
				}

				if (leapCooldown <= 0 && enemyInFOV && !rooted
						&& Dungeon.level.distance(pos, enemy.pos) >= 3) {

					int targetPos = enemy.pos;
					if (lastEnemyPos != enemy.pos){
						int closestIdx = 0;
						for (int i = 1; i < PathFinder.CIRCLE8.length; i++){
							if (Dungeon.level.trueDistance(lastEnemyPos, enemy.pos+PathFinder.CIRCLE8[i])
									< Dungeon.level.trueDistance(lastEnemyPos, enemy.pos+PathFinder.CIRCLE8[closestIdx])){
								closestIdx = i;
							}
						}
						targetPos = enemy.pos + PathFinder.CIRCLE8[(closestIdx+4)%8];
					}

					Ballistica b = new Ballistica(pos, targetPos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);

					if (b.collisionPos != targetPos && targetPos != enemy.pos){
						targetPos = enemy.pos;
						b = new Ballistica(pos, targetPos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
					}
					if (b.collisionPos == targetPos && Dungeon.level.passable[targetPos]){

						leapPos = targetPos;

						spend(GameMath.gate(attackDelay(), (int)Math.ceil(enemy.cooldown()), 3*attackDelay()));
						if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[leapPos]){
							GLog.w(Messages.get(FireDragon.class,"car"));
							GameScene.targetedCell(leapPos, cooldown());
							((FireDragonSprite)sprite).leapPrep( leapPos );
							Party.interruptAll();
						}
						return true;
					}
				}

				int oldPos = pos;
				if (target != -1 && getCloser( target )) {

					spend( 1 / speed() );
					return moveSprite( oldPos,  pos );

				} else {
					spend( TICK );
					if (!enemyInFOV) {
						mysteryRituals();
						sprite.showLost();
						state = WANDERING;
						target = Dungeon.level.randomDestination( FireDragon.this );
					}
					return true;
				}
			}
		}

	}
}
