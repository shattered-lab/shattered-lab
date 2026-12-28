/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * VoidSword: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Tier 4. Every blow also drags another enemy in sight next to the hero. The fork's Duelist ability (a black-hole summon with its
 * own NPC) is replaced by the mace's heavy blow.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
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
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public class VoidSword extends MLWeapon {

	{
		image = MLSheet.VOID;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;
		tier = 4;
	}

	@Override
	public int STRReq(int lvl) {
		int req = STRReq( tier, lvl ) - 1;
		if (masteryPotionBonus){
			req -= 2;
		}
		return req;
	}

	@Override
	public int min(int lvl) {
		return 6 + lvl * 2;
	}

	@Override
	public int max(int lvl) {
		return 30 + lvl * 6;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (Party.isHero(attacker)){
			pull( attacker, defender );
		}
		return super.proc( attacker, defender, damage );
	}

	//one random enemy in sight is dragged to the first free cell on the line towards the hero
	private void pull( Char attacker, Char defender ){
		ArrayList<Char> options = new ArrayList<>();
		for (Char ch : Actor.chars()){
			if (ch != attacker && ch != defender && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY
					&& !ch.properties().contains( Char.Property.IMMOVABLE )
					&& Dungeon.level.heroFOV[ch.pos] && Dungeon.level.distance( ch.pos, attacker.pos ) > 2){
				options.add( ch );
			}
		}
		if (options.isEmpty()) return;
		final Char enemy = Random.element( options );
		Ballistica line = new Ballistica( attacker.pos, enemy.pos, Ballistica.STOP_TARGET );
		int dest = -1;
		for (int i : line.subPath( 1, line.dist )){
			if (i == enemy.pos) continue;
			if (!Dungeon.level.solid[i] && Actor.findChar( i ) == null
					&& (!Char.hasProp( enemy, Char.Property.LARGE ) || Dungeon.level.openSpace[i])){
				dest = i;
				break;
			}
		}
		if (dest == -1) return;
		final int pulledPos = dest;
		Sample.INSTANCE.play( Assets.Sounds.CHAINS );
		Actor.add( new Pushing( enemy, enemy.pos, pulledPos, new Callback() {
			@Override
			public void call() {
				enemy.pos = pulledPos;
				Dungeon.level.occupyCell( enemy );
				Dungeon.observe();
				GameScene.updateFog();
			}
		} ) );
	}

	@Override
	protected int baseChargeUse( Hero hero, Char target ){
		return 2;
	}

	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		Mace.heavyBlowAbility( hero, target, 1, augment.damageFactor( 10 + buffedLvl() * 2 ), this );
	}

	@Override
	public String abilityInfo() {
		return boostInfo( levelKnown ? 10 + buffedLvl() * 2 : 10 );
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat( level, 10 + level * 2 );
	}
}
