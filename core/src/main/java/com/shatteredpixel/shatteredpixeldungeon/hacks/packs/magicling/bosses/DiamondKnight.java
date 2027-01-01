// From Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bosses;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.mobs_normal.ColdMagicRat;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a.SDBSword;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import static com.shatteredpixel.shatteredpixeldungeon.Challenges.STRONGER_BOSSES;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Level.set;

public class DiamondKnight extends Boss implements Hero.Doom {
	public int armTier;
	private static final float TIME_TO_ZAP = 3f;
	{
		initProperty();
		initBaseStatus(14, 23, 33, 22, 420, 5, 12);

		EXP = 10;
		defenseSkill = 8;

		baseSpeed = 0.85f;

		if (Dungeon.isChallenged(STRONGER_BOSSES)) {
			viewDistance = 24;
		}

		flying = true;

		spriteClass = DimandKingSprite.class;

		properties.add(Property.BOSS);
		properties.add(Property.DEMONIC);
		properties.add(Property.ACIDIC);
	}

	@Override
	public boolean act() {
		if (!(Dungeon.level instanceof ColdChestBossLevel)) {
			return super.act();
		}

		if (phase == 1) {
			((ColdChestBossLevel) level).resumeFight();
			spend(TICK);
			return true;
		}
		if (level.map[pos] == Terrain.CHASM) {
			ScrollOfTeleportation.appear(this, 682);
		}

		return super.act();
	}

	public String info() {
		StringBuilder desc = new StringBuilder(super.info());

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob instanceof TPDoor) {
				desc.append("\n\n").append(Messages.get(this, "TPDoor"));
			}
		}

		return desc.toString();
	}

	private int pumpedUp = 0;

	public int phase;
	private int healInc = 1;

	@Override
	public int damageRoll() {
		if (!(Dungeon.level instanceof ColdChestBossLevel)) {
			return super.damageRoll();
		}
		int min = 6;
		int max = (HP * 2 <= HT) ? 10 : 9;

		if (Dungeon.isChallenged(STRONGER_BOSSES)) {
			min = 10 + 2 * MazeTreasure.finds();
			max = (HP * 2 <= HT) ? 10 : 12 + 3 * MazeTreasure.finds();
		}

		ColdChestBossLevel.State level = ((ColdChestBossLevel) Dungeon.level).pro();
		if (level == ColdChestBossLevel.State.VSYOU_START) {
			return (int) (Dungeon.hero().damageRoll() * 0.75f);
		} else {
			return Random.NormalIntRange(min, max);
		}
	}

	@Override
	public int attackSkill(Char target) {
		int attack = 20;
		if (HP * 2 <= HT)
			attack = 25;
		if (pumpedUp > 0)
			attack *= 2;
		return attack;
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		if (!(Dungeon.level instanceof ColdChestBossLevel)) {
			return super.isInvulnerable(effect);
		}
		return (this.HP >= 301 && this.HP <= 360) && effect != DiamondKnight.DiedDamager.class && phase == 1
		    || super.isInvulnerable(effect);
	}

	public static class DiedDamager extends Buff {
		@Override
		public boolean act() {
			detach();
			spend(TICK);
			return true;
		}

		@Override
		public void detach() {
			super.detach();
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m instanceof DiamondKnight) {
					m.damage(12, this);
				}
			}
		}
	}

	@Override
	public int defenseSkill(Char enemy) {
		return (int) (super.defenseSkill(enemy) * ((HP * 2 <= HT) ? 1.5 : 1));
	}

	@Override
	public int drRoll() {
		if (!(Dungeon.level instanceof ColdChestBossLevel)) {
			return super.drRoll();
		}
		int dr = Dungeon.hero().drRoll() == 0 ? 7 : Dungeon.hero().drRoll();

		ColdChestBossLevel.State level = ((ColdChestBossLevel) Dungeon.level).pro();
		if (level == ColdChestBossLevel.State.VSYOU_START && Dungeon.isChallenged(STRONGER_BOSSES)) {
			if (Dungeon.hero().belongings.armor() != null) {
				dr = Random.NormalIntRange(Dungeon.hero().belongings.armor().DRMin(), Dungeon.hero().belongings.armor().DRMax());
			}
			return dr / 3;
		} else {
			return Random.NormalIntRange(4, 8);
		}
	}

	@Override
	protected boolean canAttack(Char enemy) {
		if (Dungeon.level.distance(enemy.pos, pos) >= 2) {
			//we check both from and to in this case as projectile logic isn't always symmetrical.
			//this helps trim out BS edge-cases
			return Dungeon.level.distance(enemy.pos, pos) <= 2
			    && new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos
			    == enemy.pos&& new Ballistica(enemy.pos, pos, Ballistica.PROJECTILE).collisionPos == pos;
		} else {
			return super.canAttack(enemy);
		}
	}

	private int combo = 0;
	@Override
	public int attackProc(Char enemy, int damage) {
		damage = super.attackProc(enemy, damage);

		combo++;
		int effect = Random.Int(5) + combo;

		if (Dungeon.level instanceof ColdChestBossLevel && Dungeon.isChallenged(STRONGER_BOSSES)
		    && MazeTreasure.extraKills()) {
			int oppositeAdjacent = enemy.pos + (enemy.pos - pos);
			Ballistica trajectory = new Ballistica(enemy.pos, oppositeAdjacent, Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(enemy, trajectory, Random.Int(1, 3), false, false, this);
		}
		if (effect > 2) {
			if (effect >= 6 && enemy.buff(Burning.class) == null) {
				if (Dungeon.level.flamable[enemy.pos])
					GameScene.add(Blob.seed(enemy.pos, 4, Fire.class));
				Buff.affect(enemy, Burning.class).reignite(enemy);

			} else
				Buff.affect(enemy, Poison.class).set((effect - 2));
		}
		return damage;
	}

	@Override
	public void damage(int dmg, Object src) {
		if (!(Dungeon.level instanceof ColdChestBossLevel)) {
			super.damage(dmg, src);
			return;
		}
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			if (Dungeon.level instanceof ColdChestBossLevel)
				Dungeon.level.seal();
		}

		int hpBracket = HT / 6;

		dmg = Math.min(hpBracket, dmg);
		//no blow goes past the end of a phase
		int stop = phase == 0 ? 360 : phase == 2 ? 200 : phase == 3 ? 100 : 0;
		if (stop > 0) dmg = Math.max(0, Math.min(dmg, HP - stop));

		super.damage(dmg, src);
		LockedFloor lock = Dungeon.hero().buff(LockedFloor.class);
		if (lock != null)
			LockedFloor.addTimeToAll(dmg * 2);

		ColdChestBossLevel arena = (ColdChestBossLevel) Dungeon.level;
		if (phase == 0 && HP <= 360) {
			HP = 360;
			phase = 1;
			arena.openMaze(this);
			yell(Messages.get(this, "now_go"));
		} else if (phase == 2 && HP <= 200) {
			HP = 240;
			phase = 3;
			arena.pro = ColdChestBossLevel.State.VSLINK_START;
			GLog.n(Messages.get(this, "iswar_go"));
			com.shatteredpixel.shatteredpixeldungeon.coop.CoopLevels.moveAll(962);
			ScrollOfTeleportation.appear(this, 647);
			changeSprite();
		} else if (phase == 3 && HP <= 100) {
			HP = 100;
			phase = 4;
			arena.pro = ColdChestBossLevel.State.VSYOU_START;
			baseSpeed = 1.7f;
			GLog.n(Messages.get(this, "ok_go"));
			changeSprite();
		}
	}

	private void changeSprite() {
		spriteClass = phase == 3 ? DimandKingSprite.PrismaticSprite.class : DimandKingSprite.class;
		sprite.killAndErase();
		GameScene.addSprite(this);
		GameScene.flash(0x808080);
	}

	@Override
	public void onDeath() {
		Dungeon.fail(getClass());
		yell(Messages.get(this, "ondeath"));
	}

	@Override
	public void die(Object cause) {
		if (!(Dungeon.level instanceof ColdChestBossLevel)) {
			super.die(cause);
			return;
		}

		super.die(cause);

		for (Mob boss : level.mobs.toArray(new Mob[0])) {
			if (boss instanceof CrystalMimic) {
				boss.die(true);
			}
		}

		if (MazeTreasure.swordReward("shd_mimic_king"))
			Dungeon.level.drop(new SDBSword(), pos);
		((ColdChestBossLevel) Dungeon.level).pro = ColdChestBossLevel.State.WIN;
		Dungeon.level.unseal();
		Statistics.bossScores[1] += 2500;
		if (MazeTreasure.finds() >= 3)
			Statistics.bossScores[1] += 1000;
		Buff.detach(Party.keeper(), MazeTreasure.Score.class);

		int dropPos = this.pos;
		for (Mob boss : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (boss instanceof DCrystal) {
				boss.die(true);
			}
		}

		for (int i = Party.copies(h -> h.subClass == HeroSubClass.NONE); i > 0; i--)
			Dungeon.level.drop(new com.shatteredpixel.shatteredpixeldungeon.items.TengusMask(), pos);
		Dungeon.level.drop(new ScrollOfRecharging().quantity(2), dropPos).sprite.drop(pos);

		Dungeon.level.drop(new Ankh(), dropPos).sprite.drop(pos);

		Dungeon.level.drop(new Gold().quantity(Random.Int(300, 700)), pos).sprite.drop();

		Badges.validateBossSlain();
		phase++;

		Dungeon.level.drop(new PotionOfExperience(), pos).sprite.drop();

		GameScene.bossSlain();

		set(647, Terrain.EXIT);
		GameScene.updateMap(647);

		set(52, Terrain.ENTRANCE);
		GameScene.updateMap(52);

		if (Dungeon.isChallenged(STRONGER_BOSSES)) {
			yell(Messages.get(this, "defeated_2"));
		} else {
			yell(Messages.get(this, "defeated"));
		}
	}

	@Override
	public void notice() {
		if (!(Dungeon.level instanceof ColdChestBossLevel)) {
			super.notice();
			return;
		}
		super.notice();

		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			if (Dungeon.level instanceof ColdChestBossLevel)
				Dungeon.level.seal();

			if (Dungeon.isChallenged(STRONGER_BOSSES)) {
				yell(Messages.get(this, "notice_2"));
			} else {
				yell(Messages.get(this, "notice", Dungeon.hero().name()));
			}

			for (Char ch : Actor.chars()) {
				if (ch instanceof DriedRose.GhostHero) {
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
	}

	private final String PUMPEDUP = "pumpedup";
	private final String HEALINC = "healinc";
	private static final String PHASE = "dimandphase";

	private static final String COMBO = "combo";
	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PHASE, phase);

		bundle.put(PUMPEDUP, pumpedUp);
		bundle.put(HEALINC, healInc);
		bundle.put(COMBO, combo);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		phase = bundle.getInt(PHASE);
		pumpedUp = bundle.getInt(PUMPEDUP);
		if (state != SLEEPING)
			BossHealthBar.assignBoss(this);
		if ((HP * 2 <= HT))
			BossHealthBar.bleed(true);

		if (HP == 0) {
			phase = 6;
			HP = 50;
		}

		//if check is for pre-0.9.3 saves
		healInc = bundle.getInt(HEALINC);

		if (phase == 4)
			baseSpeed = 1.7f;
		if (phase == 3) {
			spriteClass = DimandKingSprite.PrismaticSprite.class;
		} else {
			spriteClass = DimandKingSprite.class;
		}

		combo = bundle.getInt(COMBO);
	}

	private void zap() {
		spend(TIME_TO_ZAP);

		if (hit(this, enemy, true)) {
			int dmg = Random.NormalIntRange(20, 30);
			enemy.damage(dmg, new ColdMagicRat.DarkBolt());
			if (Random.Float() < 0.45f) {
				Buff.affect(enemy, Bleeding.class)
				    .set(9 + (Dungeon.isChallenged(STRONGER_BOSSES) ? MazeTreasure.finds() * 1.4f : 0));
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				Statistics.bossScores[1] -= 300;
			}
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		} else {
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}

		if (Party.isHero(enemy) && !enemy.isAlive()) {
			Dungeon.fail(getClass());
			GLog.n(Messages.capitalize(Messages.get(Char.class, "kill", name())));
		}
	}

	@Override
	public boolean isAlive() {
		if (!(Dungeon.level instanceof ColdChestBossLevel)) {
			return super.isAlive();
		}
		return phase < 4 || HP > 0;
	}

	public void onZapComplete() {
		zap();
		next();
	}
}
