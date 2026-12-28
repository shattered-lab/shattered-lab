/*
 * Shattered Lab, content pack "Sprouted: pets".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c:
 * actors/mobs/pets/PET.java, the base of the 12 pets.
 *
 * A pet hatches at level 1 and fights the enemies it sees. Each enemy it was fighting that dies gives it
 * kills and that enemy's experience; it gains a level at 2 x level^2 experience, up to level 20, and the
 * extra experience is lost. Its special (a breath, a bite, a sting) starts 1000 turns away and comes
 * level^2 turns closer every turn. Hit it three times and it leaves you.
 *
 * In the fork the pet was destroyed and rebuilt from Hero fields on every staircase. Here it is a
 * DirectableAlly, which the game carries to every floor by itself; it still copies its numbers into
 * SproutedState each turn, so the whistle can bring it back if it is lost. The "Stay" of the fork's pet tab
 * is DirectableAlly.defendPos, and "Call" its followHero plus the fork's callback flag.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.pets;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.SproutedState;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public abstract class PET extends DirectableAlly {

	{
		HP = HT = 1;
		EXP = 0;
		state = WANDERING;
	}

	public static final int MAX_LEVEL = 20;
	public static final int COOLDOWN = 1000;

	public int level = 1;
	public int kills;
	public int experience;
	public int cooldown = COOLDOWN;
	public int goaways;
	//called back: walks to the hero and fights nothing until it gets there
	public boolean callback;
	//which hatching this pet is, against SproutedState.petId: a copy left behind by a lost save is stale
	public int serial = -1;

	// ------------------------------------------------------------------ per-pet numbers

	public abstract void adjustStats(int level);

	protected float regenChance(){
		return 0.1f;
	}

	protected int regen(){
		return 1;
	}

	//the damage reduction is up to this much, as the fork's dr()
	protected int drMax(){
		return 0;
	}

	//called the turn the special becomes ready
	protected void onReady(){
	}

	//whether it has a special: the pet window shows its cooldown (keys stat_name, stat_ready)
	public boolean hasSpecial(){
		return true;
	}

	//what it eats (fork WndHero.checkFood)
	public abstract boolean eats(Object food);

	// ------------------------------------------------------------------ life

	public void spawn(int level){
		this.level = level;
		adjustStats(level);
	}

	@Override
	public int attackSkill(Char target) {
		return defenseSkill;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, drMax());
	}

	public int expToLevel(){
		return 2 * level * level;
	}

	@Override
	protected boolean act() {
		SproutedState s = SproutedState.peek();
		if (s == null || !s.hasPet || s.petId != serial){
			//a pet the hero no longer has: an old copy
			vanish();
			return true;
		}

		if (cooldown > 0){
			cooldown = Math.max(cooldown - level * level, 0);
			if (cooldown == 0) onReady();
		}
		eachTurn();
		if (Random.Float() < regenChance() && HP < HT){
			HP = Math.min(HT, HP + regen());
		}
		remember();
		return super.act();
	}

	//once a turn, after the cooldown and before regeneration
	protected void eachTurn(){
	}

	//copy the numbers into the hero's state (fork: PET.assignPet)
	public void remember(){
		SproutedState s = SproutedState.get();
		s.petClass = getClass().getName();
		s.petLevel = level;
		s.petKills = kills;
		s.petHP = HP;
		s.petExp = experience;
		s.petCooldown = cooldown;
	}

	@Override
	protected Char chooseEnemy() {
		//the fork credits the pet with every enemy it was fighting that died, whoever killed it
		if (enemy instanceof Mob && !enemy.isAlive()){
			kills++;
			experience += ((Mob) enemy).EXP;
			enemy = null;
		}
		if (experience >= expToLevel() && level < MAX_LEVEL){
			level++;
			GLog.p(Messages.get(PET.class, "level_up", name()));
			adjustStats(level);
			experience = 0;
		}

		if (buff(Terror.class) != null || buff(Dread.class) != null
				|| buff(Amok.class) != null || buff(Charm.class) != null){
			return super.chooseEnemy();
		}

		if (callback){
			if (Dungeon.level.adjacent(pos, summoner().pos)) callback = false;
			else return null;
		}

		if (enemy != null && enemy.isAlive() && Actor.chars().contains(enemy)
				&& enemy.alignment == Alignment.ENEMY && !enemy.isInvulnerable(getClass())){
			return enemy;
		}

		//a random enemy in sight, asleep or not (the fork hunts every hostile mob it sees)
		ArrayList<Mob> enemies = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs){
			if (mob.alignment == Alignment.ENEMY && fieldOfView != null && fieldOfView[mob.pos]
					&& mob.invisible <= 0 && mob.state != mob.PASSIVE && !mob.isInvulnerable(getClass())){
				enemies.add(mob);
			}
		}
		enemy = enemies.isEmpty() ? null : Random.element(enemies);
		return enemy;
	}

	//the fork's pets ignore alarms and other calls
	@Override
	public void beckon(int cell) {
	}

	@Override
	public float speed() {
		float speed = super.speed();
		//the fork's WndPetHaste: the hero's ring of haste speeds the pet up too
		int haste = Math.min(Ring.getBuffedBonus(summoner(), RingOfHaste.Haste.class), 10);
		if (haste != 0) speed *= (float) Math.pow(1.2, haste);
		return speed;
	}

	@Override
	public void damage(int dmg, Object src) {
		if (src instanceof Hero){
			goaways++;
			GLog.n(Messages.get(PET.class, "goaway", name()));
			if (goaways > 2){
				flee();
				return;
			}
		}
		super.damage(dmg, src);
	}

	@Override
	public void die(Object cause) {
		SproutedState s = SproutedState.get();
		if (s.petId == serial){
			s.hasPet = false;
			s.petsLost++;
		}
		GLog.n(Messages.get(PET.class, "dies", name()));
		super.die(cause);
	}

	//hit by the hero too often: it leaves for good
	public void flee(){
		SproutedState s = SproutedState.get();
		if (s.petId == serial) s.hasPet = false;
		GLog.n(Messages.get(PET.class, "flee", name()));
		CellEmitter.get(pos).burst(ElmoParticle.FACTORY, 6);
		vanish();
	}

	private void vanish(){
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	@Override
	public boolean interact(Char c) {
		if (Party.isHero(c)){
			Buff.detach(this, MagicalSleep.class);
			if (state == SLEEPING) state = WANDERING;
			if (buff(Paralysis.class) != null){
				Buff.detach(this, Paralysis.class);
				GLog.i(Messages.get(PET.class, "unparalyze", name()));
			}
		}
		return super.interact(c);
	}

	// ------------------------------------------------------------------ orders (the pet window)

	public void call(){
		callback = true;
		followHero();
	}

	public void stay(){
		defendPos(pos);
	}

	public boolean staying(){
		return defendingPos != -1;
	}

	// ------------------------------------------------------------------ ranged specials

	//a bolt from range: the dragons when their breath is ready, the fairies always; the others bite
	protected boolean zapsAtRange(){
		return false;
	}

	protected float timeToZap(){
		return 1f;
	}

	@Override
	protected boolean canAttack(Char enemy) {
		if (zapsAtRange()){
			return Dungeon.level.adjacent(pos, enemy.pos)
					|| new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
		}
		return super.canAttack(enemy);
	}

	@Override
	protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos) || !zapsAtRange()){
			return super.doAttack(enemy);
		}
		boolean visible = sprite != null && (sprite.visible || enemy.sprite.visible);
		if (zapsAtOnce()){
			//lightning: the damage now, the bolt is only drawn (DM-100's order)
			spend(timeToZap());
			zap();
			if (visible){
				sprite.zap(enemy.pos);
				return false;
			}
			return true;
		}
		if (visible){
			sprite.zap(enemy.pos);
			return false;
		}
		spend(timeToZap());
		zap();
		return true;
	}

	//the lightning pets hit before the bolt is drawn; the others when their missile lands
	protected boolean zapsAtOnce(){
		return false;
	}

	//the ranged special itself
	protected void zap(){
	}

	public void onZapComplete(){
		spend(timeToZap());
		zap();
		next();
	}

	// ------------------------------------------------------------------ the hero's pet

	//the hero's pet on this floor, or null
	public static PET current(){
		SproutedState s = SproutedState.peek();
		if (s == null || !s.hasPet || Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof PET && ((PET) m).serial == s.petId) return (PET) m;
		}
		return null;
	}

	//a new pet becomes the hero's (fork: haspet = true and assignPet)
	public void adopt(){
		SproutedState s = SproutedState.get();
		s.petId++;
		serial = s.petId;
		s.hasPet = true;
		remember();
	}

	//the lost pet, rebuilt from the hero's state; null if there is none to rebuild
	public static PET rebuild(){
		SproutedState s = SproutedState.peek();
		if (s == null || !s.hasPet || s.petClass == null) return null;
		Class<?> cls = Reflection.forName(s.petClass);
		if (cls == null || !PET.class.isAssignableFrom(cls)) return null;
		PET pet = (PET) Reflection.newInstance(cls);
		if (pet == null) return null;
		pet.spawn(Math.max(1, s.petLevel));
		pet.kills = s.petKills;
		pet.experience = s.petExp;
		pet.cooldown = s.petCooldown;
		pet.HP = s.petHP > 0 ? Math.min(s.petHP, pet.HT) : pet.HT;
		pet.serial = s.petId;
		return pet;
	}

	@Override
	public String description() {
		String d = super.description();
		d += "\n\n" + Messages.get(PET.class, "stats", level, HP, HT, kills);
		return d;
	}

	private static final String LEVEL = "level", KILLS = "kills", EXPERIENCE = "experience",
			COOLDOWN_KEY = "cooldown", GOAWAYS = "goaways", CALLBACK = "callback", SERIAL = "serial";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(LEVEL, level);
		bundle.put(KILLS, kills);
		bundle.put(EXPERIENCE, experience);
		bundle.put(COOLDOWN_KEY, cooldown);
		bundle.put(GOAWAYS, goaways);
		bundle.put(CALLBACK, callback);
		bundle.put(SERIAL, serial);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		level = Math.max(1, bundle.getInt(LEVEL));
		kills = bundle.getInt(KILLS);
		experience = bundle.getInt(EXPERIENCE);
		cooldown = bundle.getInt(COOLDOWN_KEY);
		goaways = bundle.getInt(GOAWAYS);
		callback = bundle.getBoolean(CALLBACK);
		serial = bundle.getInt(SERIAL);
		//HT is not saved by Mob: set it from the level again (HP is)
		int hp = HP;
		adjustStats(level);
		HP = Math.min(hp, HT);
	}
}
