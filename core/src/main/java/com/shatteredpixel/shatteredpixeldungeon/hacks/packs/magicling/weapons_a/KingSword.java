/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * KingSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 4, slow. Hits demonic and champion enemies harder and leaves enemies vulnerable. The Duelist ability calls allies
 * (the fork's pool of undead is cut down to the monsters our game has; its life-link is dropped).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class KingSword extends MLWeapon {

	{
		image = MLSheet.KING;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1f;
		DLY = 1.5f;
		tier = 4;
	}

	@Override
	public int min(int lvl) {
		return 10 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 35 + lvl * 7;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (defender.properties().contains( Char.Property.DEMONIC ) || !defender.buffs( ChampionEnemy.class ).isEmpty()){
			damage = Math.round( damage * 1.5f );
		}
		if (Random.Float() < 0.4f + buffedLvl() * 0.05f){
			Buff.affect( defender, Vulnerable.class, 5 + buffedLvl() / 2f );
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	protected int baseChargeUse( Hero hero, Char target ){
		return 2;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		strike( hero, target, (h, enemy) -> {
			if (h.attack( enemy, 1.5f, 0, Char.INFINITE_ACCURACY )){
				Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
				if (!enemy.isAlive()) onAbilityKill( h, enemy );
				summonAlly( h, Random.Float() > 0.5f ? Monk.class : Warlock.class );
				if (Random.Float() < Math.min( 1f, 0.25f + buffedLvl() * 0.05f )){
					summonAlly( h, Random.element( UNDEAD_POOL ) );
				}
			}
		} );
	}

	private static final Class<?>[] UNDEAD_POOL = {
			Skeleton.class, Thief.class, Bandit.class, Necromancer.class, Guard.class, Monk.class, Warlock.class, Wraith.class
	};

	private void summonAlly( Hero hero, Class<?> clazz ) {
		try {
			Mob mob = (Mob) clazz.newInstance();
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8) {
				int cell = hero.pos + n;
				if (Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell] && Actor.findChar( cell ) == null) candidates.add( cell );
			}
			if (candidates.isEmpty()) return;
			mob.pos = Random.element( candidates );
			GameScene.add( mob );
			mob.HT = mob.HP = Math.max( 2, Math.min( Dungeon.depth * 2, mob.HT ) );
			mob.state = mob.WANDERING;
			Buff.affect( mob, ScrollOfSirensSong.Enthralled.class );
			Dungeon.level.occupyCell( mob );
			mob.sprite.jump( mob.pos, mob.pos, null );
		} catch (Exception ignored) {}
	}

	@Override
	public String abilityInfo() {
		return Messages.get( this, "ability_desc", Math.min( 100, 25 + (levelKnown ? buffedLvl() * 5 : 0) ) );
	}
}
