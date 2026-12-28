/*
 * Shattered Lab, content pack "Warped: weapons II".
 * PotOThunder: from Warped Pixel Dungeon (GabriWar, GPLv3), where it came from Re-ARranged Pixel Dungeon.
 * Tier 5 thrown pot: each hit paralyses the target and strikes it with lightning for magic damage.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.watabou.utils.PointF;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class PotOThunder extends MissileWeapon {

	{
		image = MeleeBSheet.THUNDERBOLT;
		hitSound = Assets.Sounds.LIGHTNING;
		hitSoundPitch = 1.2f;

		tier = 5;
		sticky = true;
		baseUses = 10;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Buff.affect(defender, Paralysis.class, Random.NormalIntRange(3, 5));
		defender.damage(magicDamage(this.buffedLvl()), new Electricity());
		CharSprite s = defender.sprite;
		if (s != null && s.parent != null) {
			s.flash();
			s.parent.add(new Lightning(new PointF(s.x, s.y + s.height / 2), new PointF(s.x + s.width, s.y + s.height / 2), null));
			s.parent.add(new Lightning(new PointF(s.x + s.width / 2, s.y), new PointF(s.x + s.width / 2, s.y + s.height), null));
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String info() {
		String info = super.info();
		info += "\n\n" + Messages.get(this, "magic_damage", magicMin(buffedLvl()), magicMax(buffedLvl()));
		return info;
	}

	@Override
	public int min(int lvl) {
		return 10;
	}

	@Override
	public int max(int lvl) {
		return 10;
	}

	public int magicMin(int lvl) {
		if (Dungeon.hero() != null){
			return tier+lvl+RingOfSharpshooting.levelDamageBonus(Dungeon.hero());
		} else {
			return tier+lvl;
		}
	}

	public int magicMax(int lvl) {
		if (Dungeon.hero() != null){
			return (5+lvl+RingOfSharpshooting.levelDamageBonus(Dungeon.hero()))*tier;
		} else {
			return (5+lvl)*tier;
		}
	}

	public int magicDamage(int lvl) {
		return Random.NormalIntRange(magicMin(lvl), magicMax(lvl));
	}
}

